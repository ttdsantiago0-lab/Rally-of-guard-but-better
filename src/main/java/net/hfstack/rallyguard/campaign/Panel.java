package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.friends.WarRegistry;
import net.hfstack.rallyguard.network.payload.CampaignS2CPayload;
import net.hfstack.rallyguard.order.CommanderSelection;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.*;

/**
 * 2026-12-31: the campaign panel. Every button is one of the mod's commands, so the panel adds no rule of its own and a
 * server without it loses nothing; the server writes the rows and the client only draws them. A button whose command ends
 * in a space needs one more word: it opens the chat with the command begun.
 */
public final class Panel {
    private final ServerPlayer p;
    private final ServerLevel level;
    private final ListTag tabs = new ListTag();
    private ListTag rows;

    private Panel(ServerPlayer p) {
        this.p = p;
        this.level = p.serverLevel();
    }

    public static void open(ServerPlayer p) {
        PacketDistributor.sendToPlayer(p, new CampaignS2CPayload(write(p)));
    }

    static CompoundTag write(ServerPlayer p) {
        Panel x = new Panel(p);
        x.missions();
        x.works();
        x.trade();
        x.roles();
        x.bands();
        x.war();
        x.news();
        CompoundTag out = new CompoundTag();
        out.put("Tabs", x.tabs);
        return out;
    }

    // ==== Writing ====

    private void tab(String id) {
        rows = new ListTag();
        CompoundTag t = new CompoundTag();
        t.putString("Name", json(Kit.text("panel.tab." + id)));
        t.put("Rows", rows);
        tabs.add(t);
    }

    private String json(Component c) {
        return Component.Serializer.toJson(c, level.registryAccess());
    }

    /** {@code buttons}: label key, command, label key, command... */
    private void row(Component text, String... buttons) {
        CompoundTag t = new CompoundTag();
        t.putString("Text", json(text));
        ListTag b = new ListTag();
        for (int i = 0; i + 1 < buttons.length; i += 2) {
            CompoundTag x = new CompoundTag();
            String[] label = buttons[i].split(":"); // "truce:7" - what it costs goes on the button
            MutableComponent l = Kit.text("panel.b." + label[0]);
            x.putString("Label", json(label.length > 1 ? l.append(" (" + label[1] + ")") : l));
            x.putString("Run", buttons[i + 1]);
            b.add(x);
        }
        t.put("Buttons", b);
        rows.add(t);
    }

    private static MutableComponent dim(MutableComponent c) {
        return c.withStyle(ChatFormatting.GRAY);
    }

    // ==== The tabs ====

    private void missions() {
        tab("missions");
        Set<UUID> chosen = CommanderSelection.of(p.getUUID());
        List<Guard> group = Kit.chosen(p, 48.0D, 6);
        row(chosen.isEmpty() ? Kit.text("panel.group_near", group.size()) : Kit.text("panel.group", group.size()));
        row(Kit.text("panel.scout"), "go", "/mision explorar ");
        HitResult hit = p.pick(64.0D, 1.0F, false);
        Component block = hit instanceof BlockHitResult b && hit.getType() == HitResult.Type.BLOCK ? level.getBlockState(b.getBlockPos()).getBlock().getName() : null;
        boolean chest = block != null && level.getBlockEntity(((BlockHitResult) hit).getBlockPos()) instanceof net.minecraft.world.Container;
        row(block == null ? dim(Kit.text("panel.burn_none")) : Kit.text("panel.burn", block), block == null ? new String[0] : new String[]{"go", "/mision quemar"});
        row(chest ? Kit.text("panel.loot", block) : dim(Kit.text("panel.loot_none")), chest ? new String[]{"go", "/mision saquear"} : new String[0]);
        Vec3 eye = p.getEyePosition();
        var who = ProjectileUtil.getEntityHitResult(level, p, eye, eye.add(p.getViewVector(1.0F).scale(64.0D)), p.getBoundingBox().inflate(64.0D),
                e -> e instanceof AbstractVillager && e.isAlive() && !net.hfstack.rallyguard.compat.McaMobCompat.standIn(e));
        row(who == null ? dim(Kit.text("panel.kidnap_none")) : Kit.text("panel.kidnap", who.getEntity().getDisplayName()), who == null ? new String[0] : new String[]{"go", "/mision secuestrar"});
        LivingEntity captive = Captives.near(level, p.position(), 64.0D, p.getUUID());
        row(captive == null ? dim(Kit.text("panel.rescue_none")) : Kit.text("panel.rescue", captive.getDisplayName(), Math.round(captive.distanceTo(p))), captive == null ? new String[0] : new String[]{"go", "/mision rescatar"});
        row(Kit.text("panel.battle"), "open", "/batalla");
        row(Kit.text("panel.board"), "board", "/abordar");
        row(Kit.text("panel.ambush"), "hide", "/emboscada");
        row(Kit.text("panel.spy"), "look", "/espia ver ", "bribe", "/espia sobornar ");
        row(Kit.text("panel.messenger"), "go", "/mensajero ");
        row(Kit.text("panel.rounds"), "start", "/ronda", "cancel", "/ronda parar");
        row(Kit.text("panel.mule"), "go", "/acemila");
        if (Seats.ready()) row(Kit.text("panel.seats"), "sit", "/abordo", "off", "/abordo bajar");
        if (Pilots.ready()) {
            row(Kit.text("panel.pilot"), "helm", "/piloto aqui", "go", "/piloto ir", "follow", "/piloto seguir", "still", "/piloto quieto");
            row(Kit.text("panel.pilot_more"), "to_hq", "/piloto cuartel", "let_go", "/piloto dejar");
        }
        if (net.neoforged.fml.ModList.get().isLoaded("smallships")) row(Kit.text("panel.helm"), "follow", "/timonel seguir", "hunt", "/timonel ir", "still", "/timonel quieto");
        row(Kit.text("panel.knife", Missions.CONTRACT), "go", "/mision asesinar ");
        row(Kit.text("panel.cancel"), "cancel", "/mision cancelar");
    }

    private void works() {
        tab("works");
        List<Guard> all = level.getEntitiesOfClass(Guard.class, p.getBoundingBox().inflate(24.0D), g -> g.isAlive() && GuardOwnership.isOwnedBy(g, p.getUUID()) && Engineers.is(g));
        long posted = all.stream().filter(Duties::has).count();
        row(all.isEmpty() ? dim(Kit.text("panel.no_engineer")) : Kit.text("panel.engineers", all.size(), posted));
        all.stream().max(Comparator.comparingInt(net.hfstack.rallyguard.veterancy.Veterancy::rank)).ifPresent(g -> row(Kit.text("panel.trade", g.getDisplayName(), net.hfstack.rallyguard.veterancy.Veterancy.rank(g)).withStyle(ChatFormatting.GOLD)));
        row(Kit.text("panel.bridge"), "go", "/ingeniero puente");
        row(Kit.text("panel.trench"), "go", "/ingeniero trinchera");
        row(Kit.text("panel.parapet"), "go", "/ingeniero parapeto");
        if (Blueprints.installed()) {
            row(Kit.text("panel.plan"), "go", "/ingeniero plano");
            row(Kit.text("panel.crank"), "go", "/ingeniero manivela");
        }
        if (net.neoforged.fml.ModList.get().isLoaded("createbigcannons")) row(Kit.text("panel.cannon"), "go", "/ingeniero canon");
        row(Kit.text("panel.catapult"), "build", "/ingeniero catapulta", "fire", "/ingeniero catapulta fuego");
        row(Kit.text("panel.trebuchet"), "build", "/ingeniero trabuquete");
        if (CreateRadars.installed()) row(Kit.text("panel.operate"), "go", "/ingeniero operar");
        if (Bulwark.installed()) row(Kit.text("panel.bulwark"), "go", "/ingeniero escudo");
        row(Kit.text("panel.bomb"), "go", "/ingeniero bomba");
        row(Kit.text("panel.turret"), "build", "/ingeniero torreta", "radar", "/ingeniero radar", "take_down", "/ingeniero catapulta quitar");
        row(Kit.text("panel.ship"), "ship", "/ingeniero barco ", "dock", "/ingeniero muelle");
        if (Blueprints.installed()) row(Kit.text("panel.mill"), "build", "/ingeniero molino");
        row(Kit.text("panel.coliseum"), "build", "/obra coliseo", "small", "/obra coliseo chico");
        row(Kit.text("panel.bazaar"), "build", "/obra mercado");
        row(Kit.text("panel.wall"), "build", "/obra muralla");
        row(Kit.text("panel.hamlet"), "build", "/obra aldea", "house", "/obra casa ");
        if (posted > 0) row(Kit.text("panel.free"), "go", "/ingeniero libre");
    }

    private void roles() {
        tab("roles");
        var have = net.hfstack.rallyguard.power.Powers.count(p);
        row(Kit.text("panel.powers"), "all", "/poder");
        for (var r : net.hfstack.rallyguard.power.Powers.Role.values()) {
            int n = have.getOrDefault(r, 0);
            String id = r.name().toLowerCase(Locale.ROOT);
            MutableComponent text = Component.empty().append(net.hfstack.rallyguard.power.Powers.name(r)).append(" ×" + n + " · ").append(net.hfstack.rallyguard.power.Powers.text("name." + id).withStyle(ChatFormatting.GOLD)).append(": ")
                    .append(net.hfstack.rallyguard.power.Powers.text("how." + id));
            row(n == 0 ? dim(text) : text, n == 0 ? new String[0] : new String[]{"use", "/poder " + id});
        }
        if (have.getOrDefault(net.hfstack.rallyguard.power.Powers.Role.MAGE, 0) > 0) {
            row(Kit.text("panel.school", net.hfstack.rallyguard.power.Schools.waiting(p), net.hfstack.rallyguard.power.Schools.CHANGE), "fire", "/mago escuela fire", "frost", "/mago escuela frost", "storm", "/mago escuela storm");
            row(Component.empty(), "earth", "/mago escuela earth", "life", "/mago escuela life");
        }
        row(Kit.text("panel.train"), "train", "/entrenar");
        row(Kit.text("panel.loyalty"), "see", "/lealtad", "reward", "/lealtad premiar");
        for (String[] l : net.hfstack.rallyguard.power.Necromancer.lines(p)) row(Kit.text("panel.fallen", l[0]).withStyle(ChatFormatting.DARK_AQUA), "revive:" + l[2], "/nigromante revivir " + l[3]);
    }

    private void trade() {
        tab("trade");
        Markets.Market m = Markets.near(p, Markets.REACH);
        row(Kit.text("panel.hand", Kit.tribute(p)));
        if (net.hfstack.rallyguard.config.RallyConfig.on(net.hfstack.rallyguard.config.RallyConfig.STOREKEEPERS)) {
            row(Kit.text("panel.stock"), "mark_from", "/intendente origen", "mark_to", "/intendente destino", "list", "/intendente", "free", "/intendente libre");
            row(Kit.text("panel.stock_platform"), "load", "/intendente anden cargar", "unload", "/intendente anden descargar");
        }
        if (m == null) row(dim(Kit.text("panel.no_market", (int) Markets.REACH)));
        else {
            row(Kit.text("panel.market", m.name, m.reserve(p.getUUID())), "open", "/mercado");
            row(Kit.text("panel.deposit"), "put", "/mercado depositar", "take", "/mercado retirar ");
            row(Kit.text("panel.seal"), "go", "/mercado sellar");
            for (Markets.Market o : Markets.Book.get(level).all()) {
                if (o == m || !o.dimension.equals(m.dimension)) continue;
                row(Kit.text("panel.caravan", o.name, Math.round(Kit.flat(o.at(), m.at()))), "send", "/caravana enviar " + Markets.quoted(o.name) + " ");
            }
            row(Kit.text("panel.round"), "start", "/caravana ruta 10 ", "cancel", "/caravana parar");
        }
        for (Caravans.Caravan v : Caravans.Book.get(level).caravans) {
            if (v.owner.equals(p.getUUID())) row(Kit.text("panel.road", v.to, v.cargo, Math.round(100.0D * v.done / v.length())).withStyle(ChatFormatting.AQUA));
        }
    }

    private void bands() {
        tab("bands");
        Bands.Book book = Bands.Book.get(level);
        long now = p.server.overworld().getGameTime();
        List<Bands.Band> known = book.bands.values().stream().filter(b -> b.known.contains(p.getUUID()) && b.dimension.equals(Kit.dimension(level)))
                .sorted(Comparator.comparingDouble(b -> Kit.flat(p.position(), Vec3.atCenterOf(b.pos)))).limit(24).toList();
        row(Exposure.line(p), "see", "/faccion riesgo");
        if (known.isEmpty()) row(dim(Kit.text("bands.none")));
        for (Bands.Band b : known) {
            boolean hostile = Bands.hostileTo(book, b, p.getUUID(), now);
            Vec3 at = Vec3.atCenterOf(b.pos);
            MutableComponent text = Kit.text("bands.line", b.name, Kit.text("bands.kind." + b.kind.name().toLowerCase(Locale.ROOT)), Kit.text("bands.culture." + b.culture.name().toLowerCase(Locale.ROOT)),
                    b.placed ? b.members.size() : b.power, Math.round(Kit.flat(p.position(), at)), Kit.heading(p.position(), at)).withStyle(hostile ? ChatFormatting.RED : ChatFormatting.GREEN);
            if (b.parent != null) row(text.append(" ").append(Kit.text("bands.holds_village").withStyle(ChatFormatting.GOLD)));
            else if (hostile) row(text, "truce:" + Diplomacy.price(level, p.getUUID(), b.culture, Bands.cost(b)), "/faccion tregua " + b.name);
            else if (b.kind == Bands.Kind.MILITIA) row(text, "hire:" + Bands.CONTRACT, "/faccion contratar " + b.name, "ally:" + Bands.ALLY, "/faccion aliar " + b.name);
            else row(text.append(" ").append(Kit.text("panel.at_truce").withStyle(ChatFormatting.GRAY)));
            if (b.parent == null) row(Kit.text("panel.fame", Kit.text("fame." + Diplomacy.step(Diplomacy.fame(level, p.getUUID(), b.culture))), Diplomacy.fame(level, p.getUUID(), b.culture)).withStyle(ChatFormatting.GRAY),
                    "gift", "/faccion regalo 5 " + b.name, "pact", "/faccion pacto " + b.name, "hostage", "/faccion rehen " + b.name);
        }
        row(Kit.text("panel.fames"), "see", "/faccion fama");
        row(dim(Kit.text("panel.prices")));
    }

    private void war() {
        tab("war");
        boolean alone = true;
        for (ServerPlayer o : p.server.getPlayerList().getPlayers()) {
            if (o == p) continue;
            alone = false;
            String name = o.getGameProfile().getName();
            WarRegistry.Relation r = WarRegistry.between(level, p.getUUID(), o.getUUID());
            MutableComponent text = Kit.text("panel.rel." + r.name().toLowerCase(Locale.ROOT), name).withStyle(r == WarRegistry.Relation.WAR ? ChatFormatting.RED : r == WarRegistry.Relation.ALLY ? ChatFormatting.GREEN : ChatFormatting.WHITE);
            switch (r) {
                case NEUTRAL -> row(text, "declare", "/guerra declarar " + name, "alliance", "/guerra alianza " + name);
                case WAR -> row(text, "peace", "/guerra paz " + name);
                case ALLY -> row(text, "leave", "/guerra paz " + name);
            }
            row(Kit.text("panel.duel", name), "duel", "/duelo " + name + " ", "gift", "/entregar " + name);
        }
        if (alone) row(dim(Kit.text("panel.alone")));
        List<Prisoners.Held> held = Prisoners.Book.get(level).of(p.getUUID()), lost = Prisoners.Book.get(level).lost(p.getUUID());
        for (int i = 0; i < held.size(); i++) {
            Prisoners.Held h = held.get(i);
            MutableComponent text = Kit.text("panel.held", h.name, h.side).withStyle(ChatFormatting.GOLD);
            if (h.ours) row(text, "free", "/prisionero soltar " + (i + 1));
            else row(text, "enlist:" + h.price, "/prisionero alistar " + (i + 1), "free", "/prisionero soltar " + (i + 1));
        }
        for (int i = 0; i < lost.size(); i++) row(Kit.text("panel.lost", lost.get(i).name, Chronicle.playerName(p.server, lost.get(i).captor)).withStyle(ChatFormatting.RED), "pay:" + lost.get(i).price, "/prisionero pagar " + (i + 1));
        row(Kit.text("panel.uniform"), "wear", "/uniforme", "off", "/uniforme quitar");
        row(Kit.text("panel.uniform_cut"), "dress", "/uniforme corte gala", "field", "/uniforme corte campana", "line", "/uniforme corte linea", "tactical", "/uniforme corte tactico", "banner", "/uniforme corte estandarte");
        row(Kit.text("panel.uniform_armour"), "over", "/uniforme armadura encima", "hidden", "/uniforme armadura oculta", "under", "/uniforme armadura debajo", "me", "/uniforme yo");
        row(Kit.text("panel.arena"), "state", "/arena estado", "make", "/arena crear 12");
        row(Kit.text("panel.arena_play"), "red", "/arena equipo rojo", "blue", "/arena equipo azul");
        row(Kit.text("panel.gauntlet"), "start", "/arena desafio");
        row(Kit.text("panel.arena_start"), "beast", "/arena criatura ", "start", "/arena empezar");
    }

    private void news() {
        tab("news");
        row(Kit.text("panel.guide"), "open", "/guia");
        List<Component> lines = Chronicle.last(level, 12);
        if (lines.isEmpty()) row(dim(Kit.text("chronicle.empty")));
        for (Component c : lines) row(c);
    }
}
