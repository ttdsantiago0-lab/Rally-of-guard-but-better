package net.hfstack.rallyguard.mixin;

import net.hfstack.rallyguard.client.UniformLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tallestegg.guardvillagers.client.models.GuardModel;
import tallestegg.guardvillagers.common.entities.Guard;

/** 2027-01-01: under a whole uniform the guard leaves its leather shoulders and its headband at home. */
@Mixin(GuardModel.class)
public abstract class GuardModelMixin {
    @Inject(method = "setupAnim(Ltallestegg/guardvillagers/common/entities/Guard;FFFFF)V", at = @At("TAIL"), require = 0)
    private void rallyguard$dressed(Guard g, float a, float b, float c, float d, float f, CallbackInfo ci) {
        GuardModel m = (GuardModel) (Object) this;
        boolean dressed = UniformLayer.dressed(g);
        m.hat.visible = !dressed;
        if (!dressed) return;
        m.ArmLShoulderPad.visible = false;
        m.ArmRShoulderPad.visible = false;
    }
}
