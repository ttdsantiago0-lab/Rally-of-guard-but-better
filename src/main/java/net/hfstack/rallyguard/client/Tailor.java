package net.hfstack.rallyguard.client;

/**
 * 2027-01-01 (David: "uniformes más profesionales"): draws a uniform, pixel by pixel, from the two or three colours of the
 * owner's banner. Two sheets of 64 x 64 units at {@link #S} dots a unit: the clothes, on the layout of a player's skin, and the
 * hat and gear. Plain Java, no game classes, so that it can be looked at without the game ({@code main}).
 */
public final class Tailor {
    /** Dots per unit: twice as fine as it needs for cloth, for the sake of medals and stripes. */
    public static final int S = 4, SIZE = 64 * S;
    public static final int DRESS = 1, FIELD = 2, LINE = 3, TACTICAL = 4;
    public static final int SNIPER = 1, ENGINEER = 2, NECROMANCER = 3, MAGE = 4, MEDIC = 5, BOMBER = 6, GUNNER = 7, RIDER = 8, SHIELD = 9, ARCHER = 10, SWORD = 11, INSTRUCTOR = 12;
    private static final int GOLD = 0xFFE3B23C, GOLD_DARK = 0xFF9C7420, SILVER = 0xFFC9CED6, LEATHER = 0xFF4A3221, BLACK = 0xFF1B1B1F, WHITE = 0xFFE9E6DC;

    /** @param over what shows above a suit of armour, instead of the whole dress */
    public record Order(int cut, int coat, int trim, int extra, int rank, int trade, int medals, boolean captain, boolean over) {
    }

    private final int[] px = new int[SIZE * SIZE];
    private final Order o;
    private final int coat, trim, legs;

    private Tailor(Order o) {
        this.o = o;
        coat = tame(o.coat, o.cut == LINE ? 0.92F : 0.78F);
        trim = tame(o.trim, 0.95F);
        legs = o.cut == LINE ? tame(o.trim, 0.85F) : o.cut == DRESS ? shade(coat, 0.82F) : o.cut == TACTICAL ? mix(shade(coat, 0.6F), 0xFF3A3C38, 0.5F) : coat;
    }

    /** ARGB, {@link #SIZE} squared. */
    public static int[] clothes(Order o) {
        Tailor t = new Tailor(o);
        t.torso();
        t.arm(40, 16, true);
        t.arm(32, 48, false);
        t.leg(0, 16, true);
        t.leg(16, 48, false);
        t.skirt(0, 32, true);
        t.skirt(16, 32, false);
        return t.px;
    }

    public static int[] gear(Order o) {
        Tailor t = new Tailor(o);
        t.hat();
        t.kit();
        return t.px;
    }

    // ==== Colours ====

    /** A dye as a good tailor would have it: less loud. */
    private static int tame(int c, float light) {
        int r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255, grey = (r * 3 + g * 6 + b) / 10;
        return 0xFF000000 | clamp((r * 0.78F + grey * 0.22F) * light) << 16 | clamp((g * 0.78F + grey * 0.22F) * light) << 8 | clamp((b * 0.78F + grey * 0.22F) * light);
    }

    private static int clamp(float f) {
        return Math.max(0, Math.min(255, Math.round(f)));
    }

    static int shade(int c, float f) {
        return c & 0xFF000000 | clamp((c >> 16 & 255) * f) << 16 | clamp((c >> 8 & 255) * f) << 8 | clamp((c & 255) * f);
    }

    static int mix(int a, int b, float f) {
        return 0xFF000000 | clamp((a >> 16 & 255) * (1 - f) + (b >> 16 & 255) * f) << 16 | clamp((a >> 8 & 255) * (1 - f) + (b >> 8 & 255) * f) << 8 | clamp((a & 255) * (1 - f) + (b & 255) * f);
    }

    private static int hash(int x, int y, int seed) {
        int h = x * 374761393 + y * 668265263 + seed * 1274126177;
        h = (h ^ h >>> 13) * 1274126177;
        return (h ^ h >>> 16) & 0x7FFFFFFF;
    }

    private static float smooth(float x, float y, int seed) {
        int ix = (int) Math.floor(x), iy = (int) Math.floor(y);
        float fx = x - ix, fy = y - iy;
        float a = hash(ix, iy, seed) % 1000 / 1000.0F, b = hash(ix + 1, iy, seed) % 1000 / 1000.0F, c = hash(ix, iy + 1, seed) % 1000 / 1000.0F, d = hash(ix + 1, iy + 1, seed) % 1000 / 1000.0F;
        return (a * (1 - fx) + b * fx) * (1 - fy) + (c * (1 - fx) + d * fx) * fy;
    }

    // ==== Cloth ====

    /** One side of a box, in dots, with the origin at its top left as seen from outside. */
    private final class Face {
        final int x0, y0, w, h;

        Face(int x0, int y0, int w, int h) {
            this.x0 = x0;
            this.y0 = y0;
            this.w = w;
            this.h = h;
        }

        void dot(int x, int y, int c) {
            if (x >= 0 && y >= 0 && x < w && y < h) px[(y0 + y) * SIZE + x0 + x] = c;
        }

        int at(int x, int y) {
            return x >= 0 && y >= 0 && x < w && y < h ? px[(y0 + y) * SIZE + x0 + x] : 0;
        }

        Face rect(int x, int y, int ww, int hh, int c) {
            for (int j = y; j < y + hh; j++) for (int i = x; i < x + ww; i++) dot(i, j, c);
            return this;
        }

        /** Woven cloth: a little lighter above and at the middle, a little noise by pixels of two dots. */
        Face cloth(int x, int y, int ww, int hh, int c) {
            for (int j = y; j < y + hh; j++) for (int i = x; i < x + ww; i++) {
                float f = 1.05F - 0.14F * j / Math.max(1, h) - (i < 2 || i >= w - 2 ? 0.07F : 0.0F) + (hash((x0 + i) / 2, (y0 + j) / 2, 7) % 100 - 50) / 1100.0F;
                dot(i, j, shade(o.cut == FIELD || o.cut == TACTICAL && c == coat ? camo((x0 + i) / 2, (y0 + j) / 2, c) : c, f));
            }
            return this;
        }

        Face plain(int x, int y, int ww, int hh, int c) {
            for (int j = y; j < y + hh; j++) for (int i = x; i < x + ww; i++) dot(i, j, shade(c, 1.0F + (hash((x0 + i) / 2, (y0 + j) / 2, 3) % 100 - 50) / 900.0F));
            return this;
        }

        Face line(int xa, int ya, int xb, int yb, int thick, int c) {
            int n = Math.max(Math.abs(xb - xa), Math.abs(yb - ya));
            for (int k = 0; k <= n; k++) rect(Math.round(xa + (xb - xa) * (float) k / Math.max(1, n)), Math.round(ya + (yb - ya) * (float) k / Math.max(1, n)), thick, 1, c);
            return this;
        }

        /** A pocket with its flap and button. */
        void pocket(int x, int y, int ww, int hh) {
            int dark = shade(coat, 0.66F);
            rect(x, y, ww, 1, dark).rect(x, y + hh - 1, ww, 1, dark).rect(x, y, 1, hh, dark).rect(x + ww - 1, y, 1, hh, dark).rect(x, y + 3, ww, 1, dark);
            rect(x + 1, y + 1, ww - 2, 1, shade(coat, 1.18F));
            dot(x + ww / 2, y + 2, GOLD);
        }

        void button(int x, int y) {
            rect(x, y, 2, 2, GOLD).dot(x + 1, y + 1, GOLD_DARK);
        }
    }

    private static int camo(int x, int y, int c) {
        float n = smooth(x / 3.6F, y / 2.3F, 11) * 0.6F + smooth(x / 1.9F, y / 1.5F, 5) * 0.4F;
        int brown = 0xFF5B4630, sand = 0xFFB7A57C;
        return n < 0.36F ? mix(shade(c, 0.48F), 0xFF2B2A22, 0.45F) : n < 0.50F ? mix(shade(c, 0.72F), brown, 0.45F) : n < 0.66F ? mix(shade(c, 0.9F), 0xFF6E6F55, 0.3F) : mix(shade(c, 1.1F), sand, 0.45F);
    }

    private Face front(int u, int v, int w, int h, int d) {
        return new Face((u + d) * S, (v + d) * S, w * S, h * S);
    }

    private Face back(int u, int v, int w, int h, int d) {
        return new Face((u + 2 * d + w) * S, (v + d) * S, w * S, h * S);
    }

    /** The side at the wearer's right. */
    private Face right(int u, int v, int w, int h, int d) {
        return new Face(u * S, (v + d) * S, d * S, h * S);
    }

    private Face left(int u, int v, int w, int h, int d) {
        return new Face((u + d + w) * S, (v + d) * S, d * S, h * S);
    }

    private Face top(int u, int v, int w, int d) {
        return new Face((u + d) * S, v * S, w * S, d * S);
    }

    private Face bottom(int u, int v, int w, int d) {
        return new Face((u + d + w) * S, v * S, w * S, d * S);
    }

    private Face[] around(int u, int v, int w, int h, int d) {
        return new Face[]{right(u, v, w, h, d), front(u, v, w, h, d), left(u, v, w, h, d), back(u, v, w, h, d)};
    }

    // ==== Torso ====

    private void torso() {
        Face f = front(16, 16, 8, 12, 4), b = back(16, 16, 8, 12, 4), r = right(16, 16, 8, 12, 4), l = left(16, 16, 8, 12, 4);
        int belt = o.cut == FIELD ? LEATHER : BLACK;
        if (o.over) { // a surcoat: straps over the shoulders, the breastplate to the air, cloth from the chest down
            for (Face s : new Face[]{f, b}) {
                s.cloth(3, 0, 6, 20, coat).cloth(23, 0, 6, 20, coat).cloth(0, 18, 32, 30, coat).rect(0, 18, 32, 1, trim);
                s.rect(3, 0, 1, 18, trim).rect(28, 0, 1, 18, trim);
            }
            for (Face s : new Face[]{r, l}) s.cloth(0, 24, 16, 24, coat).rect(0, 24, 16, 1, trim);
            top(16, 16, 8, 4).cloth(3, 0, 6, 16, coat).cloth(23, 0, 6, 16, coat);
            f.rect(15, 19, 2, 29, shade(coat, 0.7F));
            for (int y = 22; y < 37; y += 5) f.button(15, y);
        } else {
            for (Face s : new Face[]{f, b, r, l}) s.cloth(0, 0, s.w, s.h, coat);
            Face t = top(16, 16, 8, 4);
            t.cloth(0, 0, 32, 16, coat);
            b.rect(15, 2, 1, 35, shade(coat, 0.72F));
            switch (o.cut) {
                case DRESS -> dress(f);
                case FIELD -> {
                    f.rect(15, 6, 2, 32, shade(coat, 0.5F)).pocket(5, 15, 9, 10);
                    f.pocket(18, 15, 9, 10);
                    f.rect(11, 0, 10, 3, 0xFF59614A).rect(12, 3, 8, 2, 0xFF59614A).rect(14, 5, 4, 1, 0xFF59614A);
                }
                case LINE -> {
                    f.rect(8, 2, 16, 34, mix(coat, trim, 0.9F)).rect(8, 2, 1, 34, GOLD).rect(23, 2, 1, 34, GOLD);
                    for (int y = 5; y < 36; y += 6) {
                        f.button(10, y);
                        f.button(20, y);
                        f.rect(12, y + 1, 8, 1, GOLD_DARK);
                    }
                    f.rect(8, 0, 16, 3, trim).rect(13, 0, 6, 2, WHITE);
                    f.line(2, 0, 27, 37, 3, WHITE).line(27, 0, 2, 37, 3, WHITE);
                    b.line(2, 0, 27, 37, 3, WHITE).line(27, 0, 2, 37, 3, WHITE);
                    f.rect(13, 16, 6, 5, GOLD).rect(14, 17, 4, 3, GOLD_DARK);
                }
                default -> { // a vest with pockets over the cloth
                    int vest = mix(shade(coat, 0.45F), 0xFF2E302B, 0.55F);
                    for (Face s : new Face[]{f, b}) {
                        s.plain(3, 4, 26, 32, vest).plain(5, 0, 6, 4, vest).plain(21, 0, 6, 4, vest);
                        for (int y = 9; y < 34; y += 5) for (int x = 5; x < 27; x += 4) s.rect(x, y, 3, 1, shade(vest, 1.45F));
                    }
                    for (Face s : new Face[]{r, l}) s.plain(0, 14, 16, 18, vest).rect(0, 18, 16, 2, shade(vest, 0.7F)).rect(0, 26, 16, 2, shade(vest, 0.7F));
                    f.plain(4, 6, 10, 6, shade(vest, 1.25F));
                }
            }
        }
        for (Face s : new Face[]{f, b, r, l}) s.plain(0, 37, s.w, 5, belt).rect(0, 37, s.w, 1, shade(belt, 1.5F));
        f.rect(12, 36, 8, 7, GOLD).rect(14, 38, 4, 3, belt).rect(16, 38, 1, 3, GOLD);
        if (!o.over && o.cut != LINE) f.rect(4, 44, 8, 1, shade(coat, 0.65F)).rect(20, 44, 8, 1, shade(coat, 0.65F));
        if (o.captain) { // the cord of whoever commands
            f.line(3, 1, 9, 12, 1, GOLD).line(9, 12, 14, 5, 1, GOLD).line(3, 3, 8, 16, 1, GOLD_DARK).line(8, 16, 15, 6, 1, GOLD_DARK);
            f.rect(0, 42, 32, 1, GOLD);
        }
        decorations(f);
    }

    private void dress(Face f) {
        int lapel = shade(coat, 1.12F), edge = shade(coat, 0.6F);
        for (int y = 0; y < 13; y++) { // the shirt and the tie between the lapels
            int half = Math.max(0, 6 - y / 2);
            f.rect(16 - half, y, half * 2, 1, WHITE);
            f.rect(16 - half - 3, y, 3, 1, lapel).rect(16 + half, y, 3, 1, lapel).dot(16 - half - 4, y, edge);
            f.dot(16 + half + 3, y, edge);
        }
        f.rect(15, 1, 2, 11, shade(trim, 0.8F)).rect(14, 1, 4, 2, shade(trim, 0.7F));
        f.rect(9, 2, 2, 2, GOLD).rect(21, 2, 2, 2, GOLD);
        f.rect(16, 13, 1, 24, edge).rect(14, 13, 1, 24, shade(coat, 1.12F));
        for (int y = 15; y < 36; y += 6) f.button(15, y);
        f.pocket(4, 17, 9, 10);
        f.pocket(19, 17, 9, 10);
    }

    /** What the wearer has earned: a bar of ribbons and a medal over the heart, and the sign of the trade at the other side. */
    private void decorations(Face f) {
        int[] ribbons = {0xFFB3261E, 0xFF2F5FB3, 0xFF2FA34A, 0xFFE3B23C, 0xFF7A3FA0, 0xFFE9E6DC};
        int y = o.over ? 20 : o.cut == TACTICAL ? 7 : 13, x = 20;
        for (int i = 0; i < o.medals; i++) {
            int rx = x + i % 3 * 3, ry = y - i / 3 * 3;
            f.rect(rx, ry, 3, 2, ribbons[i]).rect(rx + 1, ry, 1, 2, ribbons[(i + 5) % 6]);
        }
        if (o.medals >= 3) f.rect(22, y + 3, 2, 2, ribbons[0]).rect(21, y + 5, 4, 4, GOLD).rect(22, y + 6, 2, 2, GOLD_DARK);
        if (o.medals >= 5) f.rect(26, y + 3, 2, 2, ribbons[1]).rect(25, y + 5, 4, 4, SILVER).rect(26, y + 6, 2, 2, 0xFF7B8290);
        if (o.trade != 0) emblem(f, o.cut == TACTICAL && !o.over ? 6 : 5, o.over ? 21 : o.cut == TACTICAL ? 5 : 10, o.rank >= 3 ? GOLD : SILVER);
    }

    private static final String[][] SIGNS = {{},
            {"...#...", "..###..", ".#.#.#.", "#######", ".#.#.#.", "..###..", "...#..."}, // sniper: the sights
            {"..#.#..", ".#####.", "##...##", ".#...#.", "##...##", ".#####.", "..#.#.."}, // engineer: a cog
            {".#####.", "#######", "#..#..#", "#######", ".##.##.", ".#####.", ".#.#.#."}, // necromancer: a skull
            {"...#...", "...#...", ".#####.", "..###..", ".#####.", ".#...#.", "......."}, // mage: a star
            {"..###..", "..###..", "#######", "#######", "#######", "..###..", "..###.."}, // medic: a cross
            {"....#..", "...#...", "..###..", ".#####.", ".#####.", ".#####.", "..###.."}, // bomber: a grenade
            {"...#...", "..###..", "..###..", "..###..", ".#####.", "#.....#", ".#...#."}, // gunner: a shell
            {".##.##.", "##...##", "#.....#", "#.....#", "#.....#", "##...##", ".#...#."}, // rider: a horseshoe
            {"#######", "#..#..#", "#..#..#", "#######", ".#.#.#.", ".#####.", "...#..."}, // shield
            {"#..#..#", ".#.#.#.", "..###..", "...#...", "...#...", "..###..", ".#...#."}, // archer: arrows
            {"#.....#", ".#...#.", "..#.#..", "...#...", "..#.#..", "##...##", "##...##"}, // swords
            {"...#...", "..###..", "#######", ".#####.", "..###..", ".##.##.", ".#...#."}}; // instructor: a big star

    private void emblem(Face f, int x, int y, int c) {
        String[] s = SIGNS[o.trade];
        int dark = shade(coat, 0.45F);
        for (int j = 0; j < 7; j++) for (int i = 0; i < 7; i++) if (s[j].charAt(i) == '#') f.dot(x + i + 1, y + j + 1, dark);
        for (int j = 0; j < 7; j++) for (int i = 0; i < 7; i++) if (s[j].charAt(i) == '#') f.dot(x + i, y + j, o.trade == MEDIC ? 0xFF2FA34A : j < 3 ? shade(c, 1.12F) : c);
    }

    // ==== Sleeves ====

    private void arm(int u, int v, boolean right) {
        Face[] all = around(u, v, 4, 12, 4);
        Face outer = right ? right(u, v, 4, 12, 4) : left(u, v, 4, 12, 4);
        Face t = top(u, v, 4, 4);
        boolean gloves = o.cut == TACTICAL || o.cut == DRESS && (o.captain || o.rank >= 4);
        if (o.over) {
            for (Face s : all) s.cloth(0, 8, 16, 18, coat).rect(0, 8, 16, 1, trim).rect(0, 25, 16, 1, trim);
        } else {
            for (Face s : all) s.cloth(0, 0, 16, 40, coat);
            t.cloth(0, 0, 16, 16, coat);
            for (Face s : all) switch (o.cut) {
                case DRESS -> s.rect(0, 35, 16, 1, trim).rect(0, 36, 16, 4, shade(coat, 0.75F));
                case LINE -> s.rect(0, 30, 16, 10, trim).rect(0, 30, 16, 1, GOLD).rect(0, 38, 16, 2, WHITE);
                case FIELD -> s.rect(0, 30, 16, 1, shade(coat, 0.5F)).rect(0, 37, 16, 3, shade(coat, 0.55F));
                default -> s.plain(0, 18, 16, 6, 0xFF2A2B28).plain(0, 32, 16, 8, 0xFF24252A);
            }
            if (gloves) for (Face s : all) s.plain(0, 40, 16, 8, o.cut == DRESS ? WHITE : 0xFF24252A);
            if (gloves) bottom(u, v, 4, 4).plain(0, 0, 16, 16, o.cut == DRESS ? WHITE : 0xFF24252A);
        }
        if (o.trade == MEDIC) for (Face s : all) { // a white band with a green cross
            s.rect(0, 10, 16, 9, WHITE).rect(0, 10, 16, 1, 0xFFBDB9AC);
            s.rect(7, 11, 2, 7, 0xFF2FA34A).rect(4, 13, 8, 3, 0xFF2FA34A);
        }
        stripes(outer, o.trade == MEDIC ? 20 : o.over ? 11 : 13);
        if (!right && !o.over) for (int i = 0; i < o.rank; i++) outer.line(3, 33 - i * 2 - (o.cut == LINE ? 4 : 0), 12, 31 - i * 2 - (o.cut == LINE ? 4 : 0), 1, GOLD_DARK); // years of service
    }

    /** One to three chevrons, and stars above them for the last two ranks. */
    private void stripes(Face f, int y) {
        int c = o.rank >= 3 ? GOLD : o.cut == FIELD || o.cut == TACTICAL ? 0xFFD8CFA8 : SILVER;
        int n = Math.min(3, o.rank), back = shade(coat, 0.4F);
        if (o.rank >= 4) y += 4;
        if (n > 0) f.rect(2, y - 1, 12, n * 3 + 5, back);
        for (int i = 0; i < n; i++) for (int k = 0; k < 5; k++) for (int t = 0; t < 2; t++) {
            f.dot(3 + k, y + i * 3 + 4 - k + t - 1, c);
            f.dot(12 - k, y + i * 3 + 4 - k + t - 1, c);
        }
        for (int i = 0; i < o.rank - 3; i++) {
            int x = o.rank == 4 ? 6 : 3 + i * 6;
            f.rect(x, y - 7, 5, 6, back).rect(x + 2, y - 6, 1, 4, GOLD).rect(x + 1, y - 5, 3, 2, GOLD).rect(x, y - 5, 5, 1, GOLD);
        }
    }

    // ==== Legs ====

    private void leg(int u, int v, boolean right) {
        if (o.over) return;
        Face[] all = around(u, v, 4, 12, 4);
        Face outer = right ? right(u, v, 4, 12, 4) : left(u, v, 4, 12, 4), f = front(u, v, 4, 12, 4);
        int boots = o.cut == FIELD ? 0xFF3A2A1C : o.cut == LINE ? 0xFF2A1C14 : BLACK, from = o.trade == RIDER || o.cut == DRESS ? 26 : o.cut == LINE ? 32 : 34;
        for (Face s : all) {
            s.cloth(0, 0, 16, 48, legs);
            s.plain(0, from, 16, 48 - from, boots).rect(0, from, 16, 2, shade(boots, 1.6F)).rect(0, 46, 16, 2, shade(boots, 0.5F));
        }
        f.rect(7, from + 3, 2, 40 - from, shade(boots, 2.0F));
        if (o.cut == DRESS || o.cut == LINE) outer.rect(7, 0, 2, from, o.captain || o.rank >= 4 ? GOLD : o.cut == LINE ? coat : trim);
        else outer.rect(3, 14, 10, 10, shade(legs, 0.6F)).cloth(4, 15, 8, 8, legs).rect(4, 17, 8, 1, shade(legs, 0.6F));
        if (o.cut == TACTICAL) f.plain(2, 20, 12, 9, 0xFF26272B).rect(4, 22, 8, 1, 0xFF4B4D52).rect(4, 25, 8, 1, 0xFF4B4D52);
        bottom(u, v, 4, 4).plain(0, 0, 16, 16, shade(boots, 0.6F));
    }

    /** The coat below the belt, a box of 4 x 5 x 4 on each leg. */
    private void skirt(int u, int v, boolean right) {
        if (o.cut == TACTICAL && !o.over) return;
        Face[] all = around(u, v, 4, 5, 4);
        int long_ = o.cut == FIELD ? 12 : 20;
        for (Face s : all) s.cloth(0, 0, 16, long_, coat).rect(0, long_ - 1, 16, 1, o.cut == FIELD ? shade(coat, 0.6F) : trim);
        Face f = front(u, v, 4, 5, 4);
        if (o.cut == DRESS && !o.over) f.pocket(3, 3, 10, 11);
        if (o.cut == LINE) f.cloth(0, 0, 16, 20, trim).rect(right ? 15 : 0, 0, 1, 20, GOLD);
        f.rect(right ? 15 : 0, 0, 1, long_, shade(coat, 0.55F));
    }

    // ==== Hat and gear. Where each box is on the sheet is in UniformLayer too ====

    private void hat() {
        boolean high = o.captain || o.rank >= 4;
        Face ct = top(0, 0, 10, 10), cf = front(0, 0, 10, 3, 10), bf = front(0, 13, 8, 3, 8);
        int cloth = o.cut == LINE ? coat : o.cut == FIELD ? mix(trim, shade(trim, 0.6F), 0.35F) : coat, band = o.cut == DRESS ? BLACK : o.cut == LINE ? trim : 0xFF22211F;
        for (Face s : around(0, 0, 10, 3, 10)) s.plain(0, 0, s.w, s.h, cloth).rect(0, s.h - 2, s.w, 2, shade(cloth, 0.7F)).rect(0, 0, s.w, 1, o.cut == DRESS ? trim : shade(cloth, 1.15F));
        ct.plain(0, 0, 40, 40, cloth);
        bottom(0, 0, 10, 10).plain(0, 0, 40, 40, shade(cloth, 0.5F));
        for (Face s : around(0, 13, 8, 3, 8)) {
            s.plain(0, 0, s.w, s.h, band);
            if (o.cut == DRESS) s.rect(0, 10, s.w, 1, high ? GOLD : SILVER).rect(0, 0, s.w, 1, trim);
            if (o.cut == LINE) s.rect(0, 0, s.w, 1, GOLD).rect(0, 11, s.w, 1, GOLD);
        }
        top(0, 13, 8, 8).plain(0, 0, 32, 32, shade(band, 0.8F));
        // the cockade: a shield with the colours of the banner, between two sprays
        int cx = o.cut == FIELD ? 24 : 16;
        Face on = o.cut == FIELD ? cf : bf;
        int y = o.cut == FIELD ? 3 : 1;
        if (o.cut == FIELD) cx = 28;
        for (int k = 0; k < 6; k++) {
            on.dot(cx - 4 - k, y + 6 - k / 2, high ? GOLD : SILVER);
            on.dot(cx + 3 + k, y + 6 - k / 2, high ? GOLD : SILVER);
            on.dot(cx - 4 - k, y + 7 - k / 2, high ? GOLD_DARK : 0xFF7B8290);
            on.dot(cx + 3 + k, y + 7 - k / 2, high ? GOLD_DARK : 0xFF7B8290);
        }
        on.rect(cx - 3, y, 6, 6, high ? GOLD : SILVER).rect(cx - 2, y + 6, 4, 2, high ? GOLD : SILVER).rect(cx - 2, y + 1, 2, 5, tame(o.coat, 1.1F)).rect(cx, y + 1, 2, 5, trim);
        Face visor = top(40, 0, 8, 3);
        visor.rect(0, 0, 32, 12, BLACK).rect(0, 8, 32, 1, 0xFF3A3A42);
        front(40, 0, 8, 1, 3).rect(0, 0, 32, 4, high ? GOLD : BLACK);
        if (high) visor.rect(2, 9, 28, 2, GOLD).rect(2, 10, 28, 1, GOLD_DARK);
        for (Face s : new Face[]{right(40, 0, 8, 1, 3), left(40, 0, 8, 1, 3), bottom(40, 0, 8, 3)}) s.rect(0, 0, s.w, s.h, BLACK);
        // plume
        for (Face s : around(54, 7, 2, 5, 2)) for (int j = 0; j < 20; j++) for (int i = 0; i < 8; i++) s.dot(i, j, shade(j > 15 ? GOLD : trim, 0.8F + hash(i, j, 9) % 40 / 100.0F));
        top(54, 7, 2, 2).plain(0, 0, 8, 8, shade(trim, 1.1F));
        helmet();
        hood();
    }

    private void helmet() {
        for (Face s : around(0, 42, 9, 6, 9)) {
            s.cloth(0, 0, s.w, s.h, coat).rect(0, 22, s.w, 2, shade(coat, 0.45F));
            for (int x = 3; x < s.w; x += 8) s.rect(x, 9, 3, 1, shade(coat, 0.5F));
        }
        top(0, 42, 9, 9).cloth(0, 0, 36, 36, coat);
        bottom(0, 42, 9, 9).plain(0, 0, 36, 36, 0xFF202124);
        for (Face s : around(40, 4, 8, 2, 1)) s.rect(0, 0, s.w, s.h, 0xFF1D1E22);
        Face g = front(40, 4, 8, 2, 1); // goggles
        g.rect(3, 1, 12, 6, 0xFF8D969C).rect(17, 1, 12, 6, 0xFF8D969C).rect(4, 2, 5, 2, 0xFFDDE4E8).rect(18, 2, 5, 2, 0xFFDDE4E8);
        top(40, 4, 8, 1).rect(0, 0, 32, 4, 0xFF34363B);
    }

    /** The box of the whole head: a sniper's hood of rags, a mage's or a necromancer's, a scarf up to the nose, or the band of cloth around a helmet of iron. */
    private void hood() {
        Face[] all = around(0, 24, 8, 10, 8);
        Face f = front(0, 24, 8, 10, 8), t = top(0, 24, 8, 8);
        if (o.over) {
            for (Face s : all) s.cloth(0, 17, s.w, 7, coat).rect(0, 17, s.w, 1, trim).rect(0, 23, s.w, 1, trim);
            f.rect(12, 15, 8, 8, o.rank >= 3 ? GOLD : SILVER).rect(13, 16, 3, 6, tame(o.coat, 1.1F)).rect(16, 16, 3, 6, trim);
        } else if (o.trade == SNIPER || o.trade == MAGE || o.trade == NECROMANCER) {
            int c = o.trade == SNIPER ? mix(coat, 0xFF5C6B38, 0.55F) : o.trade == NECROMANCER ? 0xFF221C2B : shade(coat, 0.7F);
            for (Face s : all) rags(s, 0, 40, c);
            rags(t, 0, 32, c);
            if (o.trade != SNIPER) for (Face s : all) s.rect(0, 38, s.w, 2, trim);
            for (int y = 8; y < 40; y++) for (int x = 4; x < 28; x++) f.dot(x, y, 0);
            if (o.trade != SNIPER) f.rect(3, 7, 26, 1, trim).rect(3, 7, 1, 33, trim).rect(28, 7, 1, 33, trim);
        } else if (o.cut == TACTICAL) {
            for (Face s : all) s.plain(0, 28, s.w, 12, mix(shade(coat, 0.5F), 0xFF2E302B, 0.6F)).rect(0, 28, s.w, 1, 0xFF1D1E22);
        }
    }

    private void rags(Face f, int from, int to, int c) {
        for (int y = from; y < to; y++) for (int x = 0; x < f.w; x++) {
            int strip = hash(x / 2 + f.x0, (y + hash(x / 2, 0, 2) % 7) / 5, 21) % 100;
            f.dot(x, y, o.trade == SNIPER ? shade(strip < 30 ? mix(c, 0xFF3A2F1C, 0.5F) : strip < 60 ? c : strip < 80 ? mix(c, 0xFF9DA766, 0.4F) : shade(c, 0.6F), 0.85F + hash(x, y, 4) % 30 / 100.0F) : shade(c, 0.9F + hash(x / 2, y / 3, 4) % 20 / 100.0F));
        }
    }

    private void kit() {
        // a mantle on the shoulders
        int c = o.trade == SNIPER ? mix(coat, 0xFF5C6B38, 0.55F) : o.trade == NECROMANCER ? 0xFF221C2B : o.trade == GUNNER ? LEATHER : shade(coat, 0.7F);
        for (Face s : around(32, 24, 10, 7, 6)) for (int x = 0; x < s.w; x++) {
            int end = o.trade == SNIPER ? 18 + hash(x / 2, 3, 8) % 10 : 24;
            for (int y = 0; y < end; y++) s.dot(x, y, o.trade == SNIPER ? shade(hash(x / 2 + s.x0, y / 4, 6) % 3 == 0 ? shade(c, 0.6F) : hash(x / 2 + s.x0, y / 4, 6) % 3 == 1 ? mix(c, 0xFF9DA766, 0.35F) : c, 0.85F + hash(x, y, 4) % 30 / 100.0F)
                    : y >= end - 2 ? trim : shade(c, 0.92F + hash(x / 2, y / 2, 4) % 16 / 100.0F - (x % 8 < 2 ? 0.1F : 0.0F)));
        }
        for (int i = 0; i < 40; i++) for (int j = 0; j < 24; j++) top(32, 24, 10, 6).dot(i, j, shade(c, 0.9F + hash(i / 2, j / 2, 5) % 20 / 100.0F));
        // pack and roll
        for (Face s : around(36, 42, 6, 7, 3)) s.plain(0, 0, s.w, s.h, o.cut == LINE ? 0xFF7A5A36 : o.cut == DRESS ? LEATHER : mix(shade(coat, 0.6F), 0xFF3B3A2E, 0.5F)).rect(0, 9, s.w, 1, 0xFF2A1C12);
        back(36, 42, 6, 7, 3).rect(5, 0, 2, 28, 0xFF2A1C12).rect(17, 0, 2, 28, 0xFF2A1C12).rect(5, 12, 2, 2, GOLD).rect(17, 12, 2, 2, GOLD);
        front(36, 42, 6, 7, 3).rect(5, 0, 2, 28, 0xFF2A1C12).rect(17, 0, 2, 28, 0xFF2A1C12);
        top(36, 42, 6, 3).plain(0, 0, 24, 12, 0xFF6A4D2E);
        for (Face s : around(36, 52, 8, 3, 3)) s.plain(0, 0, s.w, s.h, o.cut == LINE ? 0xFFA8916A : shade(coat, 0.75F)).rect(6, 0, 2, 12, 0xFF2A1C12).rect(s.w - 8, 0, 2, 12, 0xFF2A1C12);
        top(36, 52, 8, 3).plain(0, 0, 32, 12, o.cut == LINE ? 0xFFB49D75 : shade(coat, 0.85F));
        // pouch: tools for an engineer, powder for a bomber
        int p = o.cut == FIELD || o.cut == TACTICAL ? mix(shade(coat, 0.55F), 0xFF3B3A2E, 0.5F) : LEATHER;
        for (Face s : around(40, 7, 3, 3, 2)) s.plain(0, 0, s.w, s.h, p).rect(0, 4, s.w, 1, shade(p, 0.5F));
        front(40, 7, 3, 3, 2).rect(5, 4, 2, 2, GOLD);
        top(40, 7, 3, 2).plain(0, 0, 12, 8, shade(p, 1.2F));
        // shoulders
        int gold = o.captain || o.rank >= 5 ? GOLD : trim;
        top(33, 13, 5, 4).plain(0, 0, 20, 16, gold).rect(2, 2, 16, 12, shade(gold, 0.85F)).rect(4, 7, 10, 2, shade(gold, 1.2F));
        for (Face s : around(33, 13, 5, 1, 4)) for (int x = 0; x < s.w; x++) s.rect(x, 0, 1, 4, shade(gold, x % 2 == 0 ? 1.0F : 0.7F));
        // satchel
        for (Face s : around(52, 14, 4, 4, 2)) s.plain(0, 0, s.w, s.h, o.trade == MEDIC ? WHITE : LEATHER).rect(0, 6, s.w, 1, 0xFF2A1C12);
        if (o.trade == MEDIC) for (Face s : new Face[]{right(52, 14, 4, 4, 2), front(52, 14, 4, 4, 2), left(52, 14, 4, 4, 2)}) s.rect(s.w / 2 - 1, 8, 2, 6, 0xFF2FA34A).rect(s.w / 2 - 3, 10, 6, 2, 0xFF2FA34A);
        top(52, 14, 4, 2).plain(0, 0, 16, 8, o.trade == MEDIC ? WHITE : LEATHER);
    }

    /** Development: the sheets of one order as a picture. */
    public static void main(String[] a) throws Exception {
        for (int cut = 1; cut <= 4; cut++) {
            Order o = new Order(cut, Integer.parseUnsignedInt(a[0], 16), Integer.parseUnsignedInt(a[1], 16), 0xFFFFFFFF, 3, cut, 4, cut == 1, false);
            java.awt.image.BufferedImage i = new java.awt.image.BufferedImage(SIZE * 2, SIZE, java.awt.image.BufferedImage.TYPE_INT_ARGB);
            i.setRGB(0, 0, SIZE, SIZE, clothes(o), 0, SIZE);
            i.setRGB(SIZE, 0, SIZE, SIZE, gear(o), 0, SIZE);
            javax.imageio.ImageIO.write(i, "png", new java.io.File(a[2] + cut + ".png"));
        }
    }
}
