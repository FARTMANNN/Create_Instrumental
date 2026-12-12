package com.createinstrumental.client.ponder;

import com.createinstrumental.CreateInstrumental;
import com.createinstrumental.client.TrumpetArmPose;
import com.createinstrumental.client.TrumpetRenderer;
import com.createinstrumental.registry.ModItems;
import com.createinstrumental.registry.ModParticles;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.element.AnimatedSceneElementBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.resources.model.BakedModel;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * A player figure, wearing the viewer's own skin, holding the trumpet in Jack's pose.
 * Valves move and sound rings leave the bell following the scripted {@link TrumpetPerformance}.
 */
public class TrumpeterElement extends AnimatedSceneElementBase {
    private final Vec3 feet;
    private final float yaw;
    private final TrumpetPerformance performance;
    private final ItemStack trumpet = new ItemStack(ModItems.TRUMPET.get());
    private PlayerModel<LivingEntity> model;
    private PlayerSkin skin;

    public TrumpeterElement(Vec3 feet, float yaw, TrumpetPerformance performance) {
        this.feet = feet;
        this.yaw = yaw;
        this.performance = performance;
    }

    @Override
    public void tick(PonderScene scene) {
        performance.tick();
        if (!performance.blowing) {
            return;
        }
        PonderLevel level = scene.getWorld();
        Vec3 forward = forward();
        Vec3 bell = feet.add(0, 1.62 - 0.15, 0).add(forward.scale(1.3));
        float loud = 0.6F + performance.dynamic * 0.12F;
        if (performance.ticks % 3 == 0) {
            level.addParticle(ModParticles.SOUND_RING.get(), bell.x, bell.y, bell.z,
                    forward.x * 0.18 * loud, 0, forward.z * 0.18 * loud);
        }
        if (performance.ticks % 10 == 0) {
            double colour = Math.floorMod(Math.round(performance.writtenPitch()), 12) / 12.0;
            level.addParticle(ParticleTypes.NOTE, bell.x, bell.y + 0.15, bell.z, colour, 0, 0);
        }
    }

    private Vec3 forward() {
        float r = yaw * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(r), 0, Mth.cos(r));
    }

    private static boolean loggedMouthpiece;

    /**
     * Debug aid: logs where the mouthpiece ends up, in player-model pixels (y down, -z forward,
     * head pivot at 0,0,0; the lips are near 0,-2,-4). Expected about -0.7, -0.9, -4.7.
     */
    private static void logMouthpieceOnce(Matrix4f entityFrame, Matrix4f itemFrame) {
        if (loggedMouthpiece) {
            return;
        }
        loggedMouthpiece = true;
        Vector3f p = new Matrix4f(entityFrame).invert().mul(itemFrame)
                .transformPosition(new Vector3f(8F / 16F, 10F / 16F, 13.5F / 16F)).mul(16F);
        CreateInstrumental.LOGGER.info("[Ponder] trumpet mouthpiece in player-model px: {}, {}, {} (expect ~-0.7, -0.9, -4.7)",
                p.x, p.y, p.z);
    }

    private void ensureModel() {
        if (model != null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        skin = mc.player != null ? mc.player.getSkin() : DefaultPlayerSkin.get(net.minecraft.Util.NIL_UUID);
        boolean slim = skin.model() == PlayerSkin.Model.SLIM;
        model = new PlayerModel<>(mc.getEntityModels().bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), slim);
    }

    @Override
    protected void renderLast(PonderLevel level, MultiBufferSource buffer, GuiGraphics graphics, float fade,
                              float partialTicks) {
        ensureModel();
        Minecraft mc = Minecraft.getInstance();
        PoseStack ps = graphics.pose();
        int light = lightCoordsFromFade(fade);
        // Draw the player and the trumpet into the GUI's own buffer and flush it at the end,
        // so both are drawn together under the same render state. Ponder's scene buffer is
        // drawn later, and the trumpet and the body ended up apart when they went through it.
        graphics.flush();
        MultiBufferSource.BufferSource own = graphics.bufferSource();

        ps.pushPose();
        ps.translate(feet.x, feet.y, feet.z);
        ps.mulPose(Axis.YP.rotationDegrees(180F - yaw));
        ps.scale(-1F, -1F, 1F);
        ps.scale(0.9375F, 0.9375F, 0.9375F); // PlayerRenderer's own scale
        ps.translate(0F, -1.501F, 0F);

        // reset to standing, then apply the trumpet pose
        model.head.xRot = 0F;
        model.head.yRot = 0F;
        model.body.xRot = 0F;
        model.rightLeg.xRot = 0F;
        model.leftLeg.xRot = 0F;
        model.rightArm.x = -5F;
        model.rightArm.y = 2F;
        model.rightArm.z = 0F;
        model.leftArm.x = 5F;
        model.leftArm.y = 2F;
        model.leftArm.z = 0F;
        TrumpetArmPose.apply(model, null, HumanoidArm.RIGHT);
        model.hat.copyFrom(model.head);
        model.jacket.copyFrom(model.body);
        model.rightSleeve.copyFrom(model.rightArm);
        model.leftSleeve.copyFrom(model.leftArm);
        model.rightPants.copyFrom(model.rightLeg);
        model.leftPants.copyFrom(model.leftLeg);

        int alpha = Math.round(Mth.clamp(fade, 0F, 1F) * 255F);
        model.renderToBuffer(ps, own.getBuffer(model.renderType(skin.texture())), light,
                OverlayTexture.NO_OVERLAY, (alpha << 24) | 0xFFFFFF);

        // The trumpet in the right hand: the held-item layer's transform, then the item's
        // thirdperson_righthand display transform, then the BEWLR, all applied here directly
        // (no ItemRenderer) so nothing in between can move it.
        Matrix4f entityFrame = new Matrix4f(ps.last().pose());
        ps.pushPose();
        model.translateToHand(HumanoidArm.RIGHT, ps); // includes the slim-arm offset
        ps.mulPose(Axis.XP.rotationDegrees(-90F));
        ps.mulPose(Axis.YP.rotationDegrees(180F));
        ps.translate(1F / 16F, 0.125F, -0.625F);
        BakedModel baked = mc.getItemRenderer().getModel(trumpet, level, null, 0);
        baked.getTransforms().getTransform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND).apply(false, ps);
        ps.translate(-0.5F, -0.5F, -0.5F);
        logMouthpieceOnce(entityFrame, ps.last().pose());
        float[] valves = {performance.valve(0, partialTicks), performance.valve(1, partialTicks),
                performance.valve(2, partialTicks)};
        TrumpetRenderer.valveOverride = valves;
        try {
            IClientItemExtensions.of(trumpet).getCustomRenderer().renderByItem(trumpet,
                    ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, ps, own, light, OverlayTexture.NO_OVERLAY);
        } finally {
            TrumpetRenderer.valveOverride = null;
        }
        ps.popPose();
        ps.popPose();
        graphics.flush();
    }
}
