package com.createinstrumental.mixin;

import com.createinstrumental.client.PlayingMode;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * In Playing Mode, vertical mouse movement drives the harmonic meter, so it must not
 * tilt the player's head, and the player stays facing the way they were (no turning
 * left or right either) so the camera and pose hold still while playing.
 */
@Mixin(Entity.class)
public abstract class EntityTurnMixin {
    @ModifyVariable(method = "turn", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private double create_instrumental$noPitchWhilePlaying(double xRot) {
        if (PlayingMode.isActive() && (Object) this == Minecraft.getInstance().player) {
            return 0.0;
        }
        return xRot;
    }

    @ModifyVariable(method = "turn", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private double create_instrumental$noYawWhilePlaying(double yRot) {
        if (PlayingMode.isActive() && (Object) this == Minecraft.getInstance().player) {
            return 0.0;
        }
        return yRot;
    }
}
