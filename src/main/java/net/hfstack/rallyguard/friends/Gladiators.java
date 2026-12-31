package net.hfstack.rallyguard.friends;

import net.hfstack.rallyguard.campaign.Kit;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.hfstack.rallyguard.item.ModItems;
import net.hfstack.rallyguard.power.Relics;
import net.hfstack.rallyguard.power.Sides;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * 2026-12-31 (David): what the arena is fought with - the net, which a guard throws by itself with its other hand - and mail for
 * beasts: whatever a guard can ride or an arena can hold wears it, seen on it as rings over its own hide ({@code client/BardingLayer}).
 */
public final class Gladiators {
    private static final String BARDING = "barding/";
    private static final Map<LivingEntity, Long> NEXT = new WeakHashMap<>();
    static final double REACH = 9.0D;
    static final int REST = 260, HOLDS = 70;
    public static int thrown;

    // ==== The net ====

    /** Over whoever is ahead: held where they are, and easier to hit. */
    public static boolean cast(ServerLevel level, LivingEntity by, UUID owner, LivingEntity t) {
        if (by.distanceTo(t) > REACH || !by.hasLineOfSight(t)) return false;
        t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, HOLDS, 6), by);
        t.addEffect(new MobEffectInstance(MobEffects.JUMP, HOLDS, 128, false, false), by);
        t.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, HOLDS, 2), by);
        t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, HOLDS, 0), by);
        if (t.getVehicle() != null && !(t instanceof Player)) t.stopRiding();
        float w = t.getBbWidth() + 0.5F, h = t.getBbHeight() + 0.2F;
        Entity net = Relics.block(level, t.position(), Blocks.COBWEB.defaultBlockState(), w, h, w, -w / 2, 0.0F, -w / 2);
        if (net != null) Kit.later(level.getServer(), HOLDS, net::discard);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COBWEB.defaultBlockState()), t.getX(), t.getY(0.6D), t.getZ(), 20, 0.4D, 0.5D, 0.4D, 0.05D);
        Relics.sound(level, t.position(), SoundEvents.FISHING_BOBBER_THROW, 0.6F);
        by.swing(by.getOffhandItem().is(ModItems.NET.get()) ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        thrown++;
        return true;
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % 10 != 3) return;
        for (ServerLevel level : event.getServer().getAllLevels()) for (Guard g : GuardStanceHandler.loaded(level.dimension())) {
            if (!g.getOffhandItem().is(ModItems.NET.get()) || !g.isAlive() || g.getTarget() == null || !g.getTarget().isAlive() || g.distanceTo(g.getTarget()) > 7.0F) continue;
            UUID owner = GuardOwnership.getOwner(g);
            long now = level.getGameTime();
            if (owner == null || NEXT.getOrDefault(g, 0L) > now || !cast(level, g, owner, g.getTarget())) continue;
            NEXT.put(g, now + REST);
        }
    }

    public static final class NetItem extends Item {
        public NetItem(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level world, Player p, InteractionHand hand) {
            ItemStack s = p.getItemInHand(hand);
            if (!(world instanceof ServerLevel level)) return InteractionResultHolder.success(s);
            LivingEntity best = null;
            double cos = 0.86D;
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(REACH), e -> e != p && e.isAlive() && !Sides.friend(level, p.getUUID(), e))) {
                double c = e.getBoundingBox().getCenter().subtract(p.getEyePosition()).normalize().dot(p.getViewVector(1.0F));
                if (c > cos && (!(e instanceof Player other) || WarRegistry.atWar(level, p.getUUID(), other.getUUID()) || Duels.inDuel(e))) {
                    cos = c;
                    best = e;
                }
            }
            if (best == null || !cast(level, p, p.getUUID(), best)) return InteractionResultHolder.pass(s);
            p.getCooldowns().addCooldown(this, REST);
            s.hurtAndBreak(1, p, LivingEntity.getSlotForHand(hand));
            return InteractionResultHolder.consume(s);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
            lines.add(Component.translatable("tooltip.rallyguard.arena_net").withStyle(ChatFormatting.GRAY));
        }
    }

    // ==== Mail for beasts ====

    public enum Mail {
        IRON(9.0D, 0.0D, 0xFFC9CED6), GOLD(6.0D, 0.0D, 0xFFF0C23C), DIAMOND(14.0D, 2.0D, 0xFF63E0D6);

        final double armor, tough;
        public final int color;

        Mail(double armor, double tough, int color) {
            this.armor = armor;
            this.tough = tough;
            this.color = color;
        }
    }

    private static ResourceLocation id(Mail m) {
        return ResourceLocation.fromNamespaceAndPath("rallyguard", BARDING + m.name().toLowerCase(java.util.Locale.ROOT));
    }

    /** Both sides: the game sends armour modifiers to everybody who sees the beast. */
    @Nullable
    public static Mail mail(LivingEntity e) {
        var armor = e.getAttribute(Attributes.ARMOR);
        if (armor != null) for (Mail m : Mail.values()) if (armor.hasModifier(id(m))) return m;
        return null;
    }

    public static void harness(LivingEntity e, @Nullable Mail m) {
        for (var what : List.of(Attributes.ARMOR, Attributes.ARMOR_TOUGHNESS)) {
            var a = e.getAttribute(what);
            if (a == null) continue;
            for (Mail old : Mail.values()) a.removeModifier(id(old));
            double n = m == null ? 0.0D : what == Attributes.ARMOR ? m.armor : m.tough;
            if (n > 0.0D) a.addPermanentModifier(new AttributeModifier(id(m), n, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    public static final class BardingItem extends Item {
        final Mail mail;

        public BardingItem(Mail mail, Properties properties) {
            super(properties);
            this.mail = mail;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
            lines.add(Component.translatable("tooltip.rallyguard.barding", (int) mail.armor).withStyle(ChatFormatting.GRAY));
        }
    }

    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.HIGH)
    public void onClick(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof Mob m) || event.getHand() != InteractionHand.MAIN_HAND || m instanceof Guard || m instanceof net.minecraft.world.entity.npc.Npc) return;
        Player p = event.getEntity();
        ItemStack hand = p.getMainHandItem();
        Mail old = mail(m);
        boolean cut = hand.is(Items.SHEARS) && old != null, put = hand.getItem() instanceof BardingItem b && b.mail != old;
        if (!cut && !put || m instanceof net.minecraft.world.entity.monster.Enemy && !(m instanceof OwnableEntity)) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide()));
        if (event.getLevel().isClientSide()) return;
        UUID owner = m instanceof OwnableEntity o ? o.getOwnerUUID() : m.getFirstPassenger() instanceof Guard g ? GuardOwnership.getOwner(g) : null;
        if (owner != null && !owner.equals(p.getUUID())) return; // somebody else's
        if (old != null) m.spawnAtLocation(new ItemStack(ModItems.barding(old)));
        harness(m, put ? ((BardingItem) hand.getItem()).mail : null);
        if (put && !p.hasInfiniteMaterials()) hand.shrink(1);
        event.getLevel().playSound(null, m.blockPosition(), SoundEvents.HORSE_ARMOR, net.minecraft.sounds.SoundSource.NEUTRAL, 1.0F, 0.9F);
    }

    @SubscribeEvent
    public void onDrops(LivingDropsEvent event) {
        LivingEntity e = event.getEntity();
        Mail m = e.level().isClientSide() ? null : mail(e);
        if (m == null || e.getPersistentData().getBoolean("rallyguard:bandMount") && e.getRandom().nextInt(4) != 0) return;
        event.getDrops().add(new net.minecraft.world.entity.item.ItemEntity(e.level(), e.getX(), e.getY() + 0.5D, e.getZ(), new ItemStack(ModItems.barding(m))));
    }
}
