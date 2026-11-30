package com.nta.swordback.mixin;

import com.nta.swordback.BackSwordTracker;
import com.nta.swordback.SwordBackConfig;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hieu ung: tay cam kiem dua ra sau vai de lay / cat kiem. */
@Mixin(BipedEntityModel.class)
public abstract class BipedEntityModelMixin {
    @Shadow public ModelPart rightArm;
    @Shadow public ModelPart leftArm;

    @Inject(method = "setAngles(Lnet/minecraft/client/render/entity/state/BipedEntityRenderState;)V", at = @At("TAIL"))
    private void swordback$reachBehind(BipedEntityRenderState state, CallbackInfo ci) {
        if (!(state instanceof PlayerEntityRenderState player)) return;
        float f = BackSwordTracker.armFactor(player.id, player.age);
        if (f <= 0f) return;
        SwordBackConfig cfg = SwordBackConfig.get();
        ModelPart arm = player.mainArm == Arm.LEFT ? this.leftArm : this.rightArm;
        arm.pitch += ((float) cfg.armPitch - arm.pitch) * f;
        arm.yaw += ((float) cfg.armYaw - arm.yaw) * f;
        arm.roll += ((float) cfg.armRoll - arm.roll) * f;
    }
}
