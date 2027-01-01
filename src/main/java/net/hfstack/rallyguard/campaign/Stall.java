package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.faction.Culture;
import net.hfstack.rallyguard.friends.Gladiators;
import net.hfstack.rallyguard.item.ModItems;
import net.hfstack.rallyguard.item.WorkPlanItem;
import net.hfstack.rallyguard.network.payload.CampaignS2CPayload;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/** 2026-12-31: what a market shows ({@code screen/MarketScreen}): cards with their goods, by tab, and what each button runs. */
final class Stall {
    /** Something the factions' world makes, on sale for a few days. */
    record Rare(ItemStack what, int price) {
    }

    static final int DAYS = 3, SHOWN = 8;

    private final ServerLevel level;
    private final ServerPlayer p;
    private final Markets.Market m;
    private final ListTag tabs = new ListTag();
    private ListTag cards;

    private Stall(ServerPlayer p, Markets.Market m) {
        this.level = p.serverLevel();
        this.p = p;
        this.m = m;
    }

    /** The same for everybody at this market until it changes. */
    static List<Rare> rare(ServerLevel level, Markets.Market m) {
        long turn = level.getServer().overworld().getDayTime() / 24000L / DAYS;
        List<Rare> all = new ArrayList<>();
        for (Culture c : Culture.values()) all.add(new Rare(new ItemStack(ModItems.outfit(c, false)), 4));
        for (Culture c : Culture.values()) all.add(new Rare(new ItemStack(ModItems.seal(c, false)), 21));
        for (String w : WorkPlanItem.WORKS) all.add(new Rare(new ItemStack(ModItems.plan(w)), w.equals("amphitheatre") ? 14 : 9));
        all.add(new Rare(new ItemStack(ModItems.GLADIUS.get()), 6));
        all.add(new Rare(new ItemStack(ModItems.FUSCINA.get()), 6));
        all.add(new Rare(new ItemStack(ModItems.NET.get()), 4));
        all.add(new Rare(new ItemStack(ModItems.SCEPTRE.get()), 6));
        all.add(new Rare(new ItemStack(ModItems.RAMROD.get()), 3));
        all.add(new Rare(new ItemStack(ModItems.PARACHUTE.get()), 4));
        all.add(new Rare(new ItemStack(ModItems.MINE.get(), 4), 3));
        all.add(new Rare(new ItemStack(ModItems.barding(Gladiators.Mail.IRON)), 4));
        all.add(new Rare(new ItemStack(ModItems.barding(Gladiators.Mail.DIAMOND)), 12));
        if (ModList.get().isLoaded("iceandfire")) all.add(new Rare(new ItemStack(ModItems.TANDEM_SADDLE.get()), 9));
        Collections.shuffle(all, new Random(turn * 7919L + m.id.getMostSignificantBits()));
        return all.subList(0, SHOWN);
    }

    static void open(ServerPlayer p, BlockPos pos) {
        ServerLevel level = p.serverLevel();
        Markets.Market m = Markets.Book.get(level).at(Kit.dimension(level), pos);
        if (m == null) m = Markets.open(level, pos, p);
        PacketDistributor.sendToPlayer(p, new CampaignS2CPayload(new Stall(p, m).write()));
    }

    static CompoundTag write(ServerPlayer p, Markets.Market m) {
        return new Stall(p, m).write();
    }

    private String json(Component c) {
        return Component.Serializer.toJson(c, level.registryAccess());
    }

    private void tab(String id, ItemStack icon) {
        cards = new ListTag();
        CompoundTag t = new CompoundTag();
        t.putString("Name", json(Kit.text("stall.tab." + id)));
        t.put("Icon", icon.save(level.registryAccess()));
        t.put("Cards", cards);
        tabs.add(t);
    }

    private void card(ItemStack icon, Component title, Component sub, int price, String... buttons) {
        CompoundTag t = new CompoundTag();
        if (!icon.isEmpty()) t.put("Item", icon.save(level.registryAccess()));
        t.putString("Title", json(title));
        t.putString("Sub", json(sub));
        t.putInt("Price", price);
        ListTag b = new ListTag();
        for (int i = 0; i + 1 < buttons.length; i += 2) {
            CompoundTag x = new CompoundTag();
            x.putString("Label", json(Kit.text("stall.b." + buttons[i])));
            x.putString("Run", buttons[i + 1]);
            b.add(x);
        }
        t.put("Buttons", b);
        cards.add(t);
    }

    private void note(MutableComponent c) {
        card(ItemStack.EMPTY, c.withStyle(ChatFormatting.GRAY), Component.empty(), 0);
    }

    private static MutableComponent dim(MutableComponent c) {
        return c.withStyle(ChatFormatting.GRAY);
    }

    private CompoundTag write() {
        UUID me = p.getUUID();
        boolean lively = Markets.lively(level, m);
        tab("goods", new ItemStack(Items.EMERALD));
        if (!lively) note(Kit.text("market.quiet", Markets.WORKERS));
        else for (Markets.Offer o : Markets.OFFERS) card(new ItemStack(o.item(), o.count()), o.item().getDescription(), dim(Kit.text("stall.count", o.count())), o.tribute(), "buy", "/mercado cambiar " + o.id());

        tab("rare", new ItemStack(ModItems.GLADIUS.get()));
        if (!lively) note(Kit.text("market.quiet", Markets.WORKERS));
        else {
            List<Rare> rare = rare(level, m);
            note(Kit.text("stall.rare_sub"));
            for (int i = 0; i < rare.size(); i++) card(rare.get(i).what, rare.get(i).what.getHoverName(), rare.get(i).what.getCount() > 1 ? dim(Kit.text("stall.count", rare.get(i).what.getCount())) : Component.empty(), rare.get(i).price, "buy", "/mercado rareza " + (i + 1));
        }

        tab("wares", new ItemStack(Items.CHEST));
        ItemStack hand = p.getMainHandItem();
        if (hand.isEmpty()) note(Kit.text("stall.sell_how"));
        else card(hand, Kit.text("stall.sell_hand"), dim(hand.getHoverName().copy()), 0, "sell", "/mercado ofrecer ");
        for (int i = 0; i < m.wares.size(); i++) {
            Markets.Ware w = m.wares.get(i);
            boolean own = w.seller().equals(me);
            card(w.what(), w.what().getHoverName(), dim(Kit.text("stall.seller", Chronicle.playerName(level.getServer(), w.seller()))), w.price(), own ? "back" : "buy", "/mercado llevar " + (i + 1));
        }

        tab("guards", new ItemStack(Items.IRON_SWORD));
        if (lively) {
            Markets.refresh(level, m);
            for (int i = 0; i < m.aspirants.size(); i++) {
                Markets.Aspirant a = m.aspirants.get(i);
                card(new ItemStack(Items.IRON_HELMET), Component.literal(a.name()), Veterancy.rankComponent(a.rank()).copy().append(a.rare().isEmpty() ? Component.empty() : Component.literal(" · ").append(Component.translatable("gui.rallyguard.rare." + a.rare()))).withStyle(ChatFormatting.AQUA),
                        a.price(), "hire", "/mercado contratar " + (i + 1));
            }
        }
        for (int i = 0; i < m.sales.size(); i++) {
            Markets.Sale s = m.sales.get(i);
            card(new ItemStack(Items.SHIELD), Component.literal(s.name()), dim(Veterancy.rankComponent(s.rank()).copy().append(" · ").append(Chronicle.playerName(level.getServer(), s.seller()))), s.price(), s.seller().equals(me) ? "back" : "buy", "/mercado comprar " + (i + 1));
        }
        card(new ItemStack(Items.PAPER), Kit.text("stall.sell_guard"), dim(Kit.text("stall.sell_guard_sub")), 0, "sell", "/mercado vender ", "value", "/mercado valorar");

        tab("wanted", new ItemStack(Items.WITHER_SKELETON_SKULL));
        List<Bands.Band> heads = Bounties.wanted(level, m.at());
        if (heads.isEmpty()) note(Kit.text("stall.no_wanted"));
        else note(Kit.text("stall.heads"));
        for (int i = 0; i < heads.size(); i++) {
            Bands.Band b = heads.get(i);
            card(new ItemStack(ModItems.relic(Chiefs.relic(b.culture))), Component.literal(b.name), dim(Component.literal(Math.round(Kit.flat(p.position(), net.minecraft.world.phys.Vec3.atCenterOf(b.pos))) + " m ").append(Kit.heading(p.position(), net.minecraft.world.phys.Vec3.atCenterOf(b.pos)))), -Bounties.worth(b), "trail", "/recompensa rastro " + (i + 1));
        }
        Bounties.players(level).forEach((who, n) -> card(new ItemStack(Items.PLAYER_HEAD), Component.literal(Chronicle.playerName(level.getServer(), who)).withStyle(ChatFormatting.RED), dim(Kit.text("stall.in_war")), -n));
        card(new ItemStack(Items.WRITABLE_BOOK), Kit.text("stall.put"), Component.empty(), 0, "put", "/recompensa poner ");

        tab("prisoners", new ItemStack(Items.IRON_BARS));
        Prisoners.Book cells = Prisoners.Book.get(level);
        List<Prisoners.Held> held = cells.of(me), lost = cells.lost(me);
        if (held.isEmpty() && lost.isEmpty()) note(Kit.text("stall.no_prisoners"));
        for (int i = 0; i < held.size(); i++) {
            Prisoners.Held h = held.get(i);
            Component sub = dim(Veterancy.rankComponent(h.rank).copy().append(" · ").append(h.side));
            if (h.ours) card(new ItemStack(Items.IRON_BARS), Component.literal(h.name), sub, h.price, "free", "/prisionero soltar " + (i + 1));
            else card(new ItemStack(Items.IRON_BARS), Component.literal(h.name), sub, h.price, "ransom", "/prisionero rescate " + (i + 1), "enlist", "/prisionero alistar " + (i + 1), "free", "/prisionero soltar " + (i + 1));
        }
        if (held.stream().anyMatch(h -> !h.ours)) card(new ItemStack(ModItems.FUSCINA.get()), Kit.text("stall.trial"), dim(Kit.text("stall.trial_sub")), 0, "arena", "/prisionero arena");
        for (int i = 0; i < lost.size(); i++) {
            Prisoners.Held h = lost.get(i);
            card(new ItemStack(Items.CHAIN), Component.literal(h.name).withStyle(ChatFormatting.RED), dim(Kit.text("stall.held_by", Chronicle.playerName(level.getServer(), h.captor))), h.price, "pay", "/prisionero pagar " + (i + 1));
        }

        tab("roads", new ItemStack(Items.LEAD));
        card(new ItemStack(ModItems.TRIBUTE.get()), Kit.text("stall.crates"), dim(Kit.text("stall.crates_sub", SealedTributeBlock.LOAD)), 0, "seal", "/mercado sellar", "register", "/mercado registrar");
        int n = 0;
        for (Markets.Market o : Markets.Book.get(level).all()) {
            if (o == m || !o.dimension.equals(m.dimension)) continue;
            n++;
            card(new ItemStack(Items.LEAD), Component.literal(o.name), dim(Kit.text("stall.blocks", Math.round(Kit.flat(o.at(), m.at())))), 0, "send", "/caravana enviar " + Markets.quoted(o.name) + " ");
        }
        if (n == 0) note(Kit.text("stall.no_roads"));

        CompoundTag out = new CompoundTag();
        out.putString("Market", m.name);
        out.putInt("Reserve", m.reserve(me));
        out.putInt("Hand", Kit.tribute(p));
        out.putBoolean("Lively", lively);
        out.put("Tabs", tabs);
        return out;
    }
}
