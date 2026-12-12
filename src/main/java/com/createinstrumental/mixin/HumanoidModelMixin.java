package com.createinstrumental.mixin;

import com.createinstrumental.client.TromboneArmPose;
import com.createinstrumental.client.TrumpetArmPose;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla adds idle arm sway, walking swing and the attack swing after arm poses are
 * applied, which knocks the trumpet out of the player's hands. Re-applying the pose at
 * the very end keeps it steady.
 */
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void create_instrumental$holdTrumpetStill(LivingEntity entity, float limbSwing, float limbSwingAmount,
                                                      float ageInTicks, float netHeadYaw, float headPitch,
                                                      CallbackInfo ci) {
        HumanoidModel<?> model = (HumanoidModel<?>) (Object) this;
        HumanoidModel.ArmPose trumpet = TrumpetArmPose.get();
        if (model.rightArmPose == trumpet) {
            TrumpetArmPose.apply(model, entity, HumanoidArm.RIGHT);
        } else if (model.leftArmPose == trumpet) {
            TrumpetArmPose.apply(model, entity, HumanoidArm.LEFT);
        }
        HumanoidModel.ArmPose trombone = TromboneArmPose.get();
        if (model.rightArmPose == trombone) {
            TromboneArmPose.apply(model, entity, HumanoidArm.RIGHT);
        } else if (model.leftArmPose == trombone) {
            TromboneArmPose.apply(model, entity, HumanoidArm.LEFT);
        }
    }
}
