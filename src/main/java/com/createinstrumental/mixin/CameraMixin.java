package com.createinstrumental.mixin;

import com.createinstrumental.client.PlayingMode;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * In Playing Mode, places the camera at a 3/4 angle in front of the player, off to
 * the side of the hand holding the instrument, instead of straight in front.
 */
@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow protected abstract void setRotation(float yRot, float xRot);
    @Shadow protected abstract void setPosition(double x, double y, double z);
    @Shadow protected abstract void move(float zoom, float dy, float dx);
    @Shadow
    private float getMaxZoom(float maxZoom) {
        throw new AssertionError();
    }

    @Inject(method = "setup", at = @At("TAIL"))
    private void create_instrumental$playingModeCamera(BlockGetter level, Entity entity, boolean detached,
                                                       boolean thirdPersonReverse, float partialTick,
                                                       CallbackInfo ci) {
        if (!detached || !PlayingMode.isActive()) {
            return;
        }
        float bodyYaw = entity.getViewYRot(partialTick);
        // 180 = straight in front, facing the player; the offset swings it round to their right.
        setRotation(bodyYaw + 180F + PlayingMode.CAMERA_YAW_OFFSET, PlayingMode.CAMERA_PITCH);
        setPosition(
                net.minecraft.util.Mth.lerp(partialTick, entity.xo, entity.getX()),
                net.minecraft.util.Mth.lerp(partialTick, entity.yo, entity.getY()) + entity.getEyeHeight() - 0.15,
                net.minecraft.util.Mth.lerp(partialTick, entity.zo, entity.getZ()));
        move(-getMaxZoom(PlayingMode.cameraDistance()), 0F, 0F);
    }
}
