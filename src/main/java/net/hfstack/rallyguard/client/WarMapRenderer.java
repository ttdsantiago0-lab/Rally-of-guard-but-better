package net.hfstack.rallyguard.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.hfstack.rallyguard.RallyOfTheGuard;
import net.hfstack.rallyguard.block.ModBlocks;
import net.hfstack.rallyguard.campaign.WarMapBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;

/**
 * 2026-12-31: draws a {@link WarMapBlock}. The ground is the client's own, a few rows at a time and over again, so it costs nothing to the
 * server and what has been seen stays on the sheet; what moves comes from the server once a second. All the sheets of a map share one picture.
 */
public final class WarMapRenderer implements BlockEntityRenderer<WarMapBlock.Sheet> {
    private static final int P = WarMapBlock.PIXELS, COLUMNS = 900;
    private static final Map<BlockPos, Picture> ALL = new HashMap<>();
    private static ClientLevel world;

    private static final class Picture {
        final int w, h, scale, k;
        final double x0, z0;
        final int[] ground;
        final short[] last;
        final NativeImage image;
        final DynamicTexture texture;
        final ResourceLocation id;
        int cursor;
        int[] marks = new int[0];
        long drawn, used, frame;

        Picture(BlockPos lead, WarMapBlock.Group g, int scale) {
            this.scale = scale;
            w = g.w * P;
            h = g.h * P;
            k = Math.min(g.w, g.h) >= 2 ? 2 : 1; // a big map is looked at from further away
            Vec3 c = g.centre();
            x0 = c.x - w * scale / 2.0D;
            z0 = c.z - h * scale / 2.0D;
            ground = new int[w * h];
            last = new short[w];
            for (int i = 0; i < ground.length; i++) ground[i] = paper(i % w, i / w);
            image = new NativeImage(w, h, false);
            texture = new DynamicTexture(image);
            id = ResourceLocation.fromNamespaceAndPath(RallyOfTheGuard.MOD_ID, "war_map/" + Long.toHexString(lead.asLong()).toLowerCase(java.util.Locale.ROOT));
            Minecraft.getInstance().getTextureManager().register(id, texture);
        }

        void close() {
            Minecraft.getInstance().getTextureManager().release(id);
        }

        /** Bare parchment, with a faint grid, where nobody has been. */
        private static int paper(int x, int y) {
            int n = (x * 7 + y * 13 + (x * y) % 5) % 9;
            int k = (x % 32 == 0 || y % 32 == 0) ? 0xC0 : 0xD6 + n;
            return 0xFF000000 | (int) (k * 0.74D) << 16 | (int) (k * 0.9D) << 8 | Math.min(255, (int) (k * 1.06D));
        }

        void survey(ClientLevel level) {
            for (int n = 0; n < COLUMNS; n++) {
                int px = cursor % w, pz = cursor / w, wx = (int) Math.floor(x0) + px * scale, wz = (int) Math.floor(z0) + pz * scale;
                if (level.getChunkSource().getChunk(wx >> 4, wz >> 4, net.minecraft.world.level.chunk.status.ChunkStatus.FULL, false) != null) {
                    int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, wx, wz);
                    BlockPos q = new BlockPos(wx, y - 1, wz);
                    BlockState s = level.getBlockState(q);
                    MapColor mc = s.getMapColor(level, q);
                    int rgb = mc == MapColor.NONE ? 0x707070 : mc.col, north = pz == 0 ? y : last[px];
                    double shade = y > north ? 1.12D : y < north ? 0.8D : 1.0D;
                    if ((px % 64 == 0 || pz % 64 == 0) && mc != MapColor.WATER) shade *= 0.93D;
                    int r = Math.min(255, (int) ((rgb >> 16 & 255) * shade * 0.78D + 0xE6 * 0.22D)), g = Math.min(255, (int) ((rgb >> 8 & 255) * shade * 0.78D + 0xD3 * 0.22D)), b = Math.min(255, (int) ((rgb & 255) * shade * 0.78D + 0xA3 * 0.22D));
                    ground[cursor] = 0xFF000000 | b << 16 | g << 8 | r;
                    last[px] = (short) y;
                }
                if (++cursor >= ground.length) cursor = 0;
            }
        }

        // ---- what is on it

        void draw() {
            for (int i = 0; i < ground.length; i++) image.setPixelRGBA(i % w, i / w, ground[i]);
            for (int kind : new int[]{WarMapBlock.RADAR, WarMapBlock.ARROW, WarMapBlock.MARKET, WarMapBlock.CAMP, WarMapBlock.MACHINE, WarMapBlock.HQ, WarMapBlock.ALLY, WarMapBlock.GUARD, WarMapBlock.FOE, WarMapBlock.PLAYER, WarMapBlock.UNIT}) {
                for (int i = 0; i + 4 < marks.length; i += 5) if (marks[i] == kind) mark(kind, px(marks[i + 1]), pz(marks[i + 2]), marks[i + 3], marks[i + 4]);
            }
            // north
            stamp(w - 7 * k - 2, 7 * k, new String[]{"..#..", ".###.", "#.#.#", "..#..", "..#.."}, 0x2A1A0E, 0);
            texture.upload();
        }

        private int px(int x) {
            return (int) Math.floor((x - x0) / scale);
        }

        private int pz(int z) {
            return (int) Math.floor((z - z0) / scale);
        }

        private void mark(int kind, int x, int y, int a, int b) {
            switch (kind) {
                case WarMapBlock.GUARD -> dot(x, y, a == 1 ? 0x7A3FA0 : 0x2456B8);
                case WarMapBlock.ALLY -> dot(x, y, 0x2F8F3C);
                case WarMapBlock.FOE -> {
                    if (a == 1) stamp(x, y, new String[]{".###.", "#.#.#", "#####", ".#.#."}, 0xB01810, 0x2A0A08);
                    else dot(x, y, 0xD02418);
                }
                case WarMapBlock.HQ -> stamp(x, y, new String[]{"....#....", "...###...", "...###...", "#########", ".#######.", "..#####..", "..#####..", ".###.###.", ".#.....#."}, a == 0 ? 0xF2BE2E : 0x58B862, 0x3A2408);
                case WarMapBlock.MARKET -> stamp(x, y, new String[]{"#####", "#.#.#", "#####", ".#.#.", ".#.#."}, 0xC8862A, 0x3A2408);
                case WarMapBlock.CAMP -> {
                    stamp(x, y, new String[]{"...#...", "..###..", "..###..", ".##.##.", ".#...#.", "##...##"}, b == 1 ? 0xB8261C : 0x3C8C48, 0x200A08);
                    number(x + 5 * k, y - 3 * k, a, b == 1 ? 0x8A1810 : 0x24602C);
                }
                case WarMapBlock.MACHINE -> stamp(x, y, new String[]{"..#..", "..#..", "#####", ".###.", "#...#"}, 0x1E2F58, 0xE8D8B0);
                case WarMapBlock.RADAR -> {
                    int r = a / scale;
                    for (int i = 0; i < r * 7; i++) if (i % 6 < 4) set(x + (int) Math.round(Math.cos(i * Math.PI * 2.0D / (r * 7)) * r), y + (int) Math.round(Math.sin(i * Math.PI * 2.0D / (r * 7)) * r), b == 1 ? 0x1A8A7A : 0x287A9A);
                    stamp(x, y, new String[]{"#...#", ".#.#.", "..#..", "..#..", ".###."}, b == 1 ? 0x12685C : 0x1C5A74, 0);
                }
                case WarMapBlock.PLAYER -> stamp(x, y, new String[]{"..#..", ".###.", "#####", ".###.", "..#.."}, a == 0 ? 0xFFFFFF : a == 1 ? 0x7BE08A : 0xFF5038, 0x101010);
                case WarMapBlock.UNIT -> {
                    String n = String.valueOf(Math.min(a, 99));
                    int wide = n.length() * 4 + 5, top = y - 11 * k;
                    for (int i = -1; i <= wide; i++) for (int j = -1; j <= 7; j++) cell(x + i * k, top + j * k, i < 0 || j < 0 || i == wide || j == 7 ? 0x101828 : b == 1 ? 0x2E7D3A : b == 2 ? 0x8A5A1E : b == 3 ? 0x6A3A9A : 0x2456B8);
                    for (int j = 0; j < 4; j++) cell(x - k, top + (7 + j) * k, 0x101828);
                    cell(x + k, top + 2 * k, 0xFFFFFF);
                    cell(x + 2 * k, top + 3 * k, 0xFFFFFF);
                    cell(x + k, top + 4 * k, 0xFFFFFF);
                    number(x + 5 * k, top + k, a, 0xFFFFFF);
                }
                case WarMapBlock.ARROW -> {
                    int x2 = px(a), y2 = pz(b), steps = Math.max(1, Math.max(Math.abs(x2 - x), Math.abs(y2 - y)));
                    double dx = (x2 - x) / (double) steps, dy = (y2 - y) / (double) steps;
                    for (int i = 0; i <= steps; i++) if (i % 7 < 5) for (int t = 0; t <= k; t++) set((int) (x + dx * i) + (Math.abs(dy) > Math.abs(dx) ? t : 0), (int) (y + dy * i) + (Math.abs(dy) > Math.abs(dx) ? 0 : t), 0xB02018);
                    stamp(x2, y2, new String[]{".###.", "#...#", "#.#.#", "#...#", ".###."}, 0xB02018, 0);
                }
                default -> {
                }
            }
        }

        private void dot(int x, int y, int rgb) {
            int s = k + 1;
            for (int i = -1; i <= s; i++) for (int j = -1; j <= s; j++) if (i >= 0 && i < s && j >= 0 && j < s) set(x + i - 1, y + j - 1, rgb);
            else if (!((i == -1 || i == s) && (j == -1 || j == s))) blend(x + i - 1, y + j - 1);
        }

        private void stamp(int x, int y, String[] rows, int rgb, int edge) {
            int left = x - rows[0].length() * k / 2, top = y - rows.length * k / 2;
            if (edge != 0) for (int j = 0; j < rows.length; j++) for (int i = 0; i < rows[j].length(); i++) if (rows[j].charAt(i) == '#') for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) cell(left + i * k + d[0], top + j * k + d[1], edge);
            for (int j = 0; j < rows.length; j++) for (int i = 0; i < rows[j].length(); i++) if (rows[j].charAt(i) == '#') cell(left + i * k, top + j * k, rgb);
        }

        private void cell(int x, int y, int rgb) {
            for (int i = 0; i < k; i++) for (int j = 0; j < k; j++) set(x + i, y + j, rgb);
        }

        private static final int[][] FONT = {{7, 5, 5, 5, 7}, {2, 6, 2, 2, 7}, {7, 1, 7, 4, 7}, {7, 1, 3, 1, 7}, {5, 5, 7, 1, 1}, {7, 4, 7, 1, 7}, {7, 4, 7, 5, 7}, {7, 1, 2, 2, 2}, {7, 5, 7, 5, 7}, {7, 5, 7, 1, 7}};

        private void number(int x, int y, int n, int rgb) {
            String s = String.valueOf(Math.min(Math.max(n, 0), 99));
            for (int c = 0; c < s.length(); c++) for (int j = 0; j < 5; j++) for (int i = 0; i < 3; i++) if ((FONT[s.charAt(c) - '0'][j] >> 2 - i & 1) == 1) cell(x + (c * 4 + i) * k, y + j * k, rgb);
        }

        private void set(int x, int y, int rgb) {
            if (x >= 0 && y >= 0 && x < w && y < h) image.setPixelRGBA(x, y, 0xFF000000 | (rgb & 255) << 16 | (rgb >> 8 & 255) << 8 | rgb >> 16 & 255);
        }

        private void blend(int x, int y) {
            if (x < 0 || y < 0 || x >= w || y >= h) return;
            int c = image.getPixelRGBA(x, y);
            image.setPixelRGBA(x, y, 0xFF000000 | (c >> 16 & 255) / 2 << 16 | (c >> 8 & 255) / 2 << 8 | (c & 255) / 2);
        }
    }

    public WarMapRenderer(BlockEntityRendererProvider.Context context) {
    }

    public static void receive(BlockPos lead, int[] marks) {
        Picture p = ALL.get(lead);
        if (p != null) p.marks = marks;
    }

    @Override
    public void render(WarMapBlock.Sheet sheet, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Minecraft mc = Minecraft.getInstance();
        if (!(sheet.getLevel() instanceof ClientLevel level)) return;
        if (level != world) {
            ALL.values().forEach(Picture::close);
            ALL.clear();
            world = level;
        }
        long now = level.getGameTime();
        if (sheet.seen == null || now - sheet.seenAt > 20 || now < sheet.seenAt) {
            sheet.seen = WarMapBlock.group(level, sheet.getBlockPos(), sheet.getBlockState());
            sheet.seenAt = now;
        }
        WarMapBlock.Group g = sheet.seen;
        Picture p = ALL.get(g.lead);
        if (p == null || p.w != g.w * P || p.h != g.h * P || p.scale != sheet.scale) {
            if (p != null) p.close();
            p = new Picture(g.lead, g, sheet.scale);
            ALL.put(g.lead, p);
            ALL.entrySet().removeIf(e -> {
                boolean old = now - e.getValue().used > 1200 && e.getValue().used != 0;
                if (old) e.getValue().close();
                return old;
            });
        }
        p.used = now;
        if (p.frame != mc.getFrameTimeNs()) { // once a frame, whoever draws first
            p.frame = mc.getFrameTimeNs();
            p.survey(level);
            if (now - p.drawn >= 5 || now < p.drawn) {
                p.drawn = now;
                p.draw();
            }
        }
        Direction f = g.facing, r = WarMapBlock.right(f), u = WarMapBlock.up(f);
        int i = WarMapBlock.along(sheet.getBlockPos().subtract(g.corner), r), j = WarMapBlock.along(sheet.getBlockPos().subtract(g.corner), u);
        float edge = 1.0F / 16.0F, a0 = i == 0 ? edge : 0.0F, a1 = i == g.w - 1 ? 1.0F - edge : 1.0F, b0 = j == 0 ? edge : 0.0F, b1 = j == g.h - 1 ? 1.0F - edge : 1.0F; // a frame around the whole
        int lit = LightTexture.pack(Math.max(LightTexture.block(light), 11), LightTexture.sky(light));
        VertexConsumer v = buffers.getBuffer(RenderType.text(p.id));
        Matrix4f m = pose.last().pose();
        corner(v, m, f, r, u, a0, b0, (i + a0) / g.w, 1.0F - (j + b0) / g.h, lit);
        corner(v, m, f, r, u, a1, b0, (i + a1) / g.w, 1.0F - (j + b0) / g.h, lit);
        corner(v, m, f, r, u, a1, b1, (i + a1) / g.w, 1.0F - (j + b1) / g.h, lit);
        corner(v, m, f, r, u, a0, b1, (i + a0) / g.w, 1.0F - (j + b1) / g.h, lit);
    }

    private static void corner(VertexConsumer v, Matrix4f m, Direction f, Direction r, Direction u, float a, float b, float s, float t, int light) {
        float out = -0.5F + 1.15F / 16.0F;
        float x = 0.5F + r.getStepX() * (a - 0.5F) + u.getStepX() * (b - 0.5F) + f.getStepX() * out, y = 0.5F + r.getStepY() * (a - 0.5F) + u.getStepY() * (b - 0.5F) + f.getStepY() * out,
                z = 0.5F + r.getStepZ() * (a - 0.5F) + u.getStepZ() * (b - 0.5F) + f.getStepZ() * out;
        v.addVertex(m, x, y, z).setColor(255, 255, 255, 255).setUv(s, t).setLight(light);
    }

    @Override
    public int getViewDistance() {
        return 48;
    }

    @EventBusSubscriber(modid = RallyOfTheGuard.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static final class Setup {
        private Setup() {
        }

        @SubscribeEvent
        public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(ModBlocks.WAR_MAP_ENTITY.get(), WarMapRenderer::new);
        }
    }
}
