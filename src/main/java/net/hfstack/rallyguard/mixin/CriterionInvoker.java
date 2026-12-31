package net.hfstack.rallyguard.mixin;

import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.function.Predicate;

@Mixin(SimpleCriterionTrigger.class)
public interface CriterionInvoker {
    @Invoker("trigger")
    void rallyguard$trigger(ServerPlayer player, Predicate<?> test);
}
