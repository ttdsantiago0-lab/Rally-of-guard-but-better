package net.hfstack.rallyguard.mixin;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.ServerRecipeBook;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;

/**
 * 2026-12-31: Quark hands a new player every recipe of the pack at once, and the game goes through every recipe advancement
 * for each of them: thousands times thousands. Measured: the whole server stood still for 8 s each time somebody joined for
 * the first time. A flood is now matched against the advancements once, all together; a normal unlock is untouched.
 */
@Mixin(ServerRecipeBook.class)
public abstract class RecipeFloodMixin {
    private static final int FLOOD = 64;

    @Redirect(method = "addRecipes", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/advancements/critereon/RecipeUnlockedTrigger;trigger(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/item/crafting/RecipeHolder;)V"))
    private void rallyguard$oneByOne(RecipeUnlockedTrigger trigger, ServerPlayer player, RecipeHolder<?> recipe, Collection<RecipeHolder<?>> recipes, ServerPlayer p) {
        if (recipes.size() < FLOOD) trigger.trigger(player, recipe);
    }

    @Inject(method = "addRecipes", at = @At("RETURN"), require = 0)
    private void rallyguard$together(Collection<RecipeHolder<?>> recipes, ServerPlayer player, CallbackInfoReturnable<Integer> cir) {
        if (recipes.size() < FLOOD || cir.getReturnValueI() == 0) return;
        Set<ResourceLocation> ids = new HashSet<>();
        for (RecipeHolder<?> r : recipes) ids.add(r.id());
        Predicate<RecipeUnlockedTrigger.TriggerInstance> any = t -> ids.contains(t.recipe());
        ((CriterionInvoker) CriteriaTriggers.RECIPE_UNLOCKED).rallyguard$trigger(player, any);
    }
}
