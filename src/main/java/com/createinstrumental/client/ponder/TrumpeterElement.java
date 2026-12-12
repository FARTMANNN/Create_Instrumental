package com.createinstrumental.client.ponder;

import com.createinstrumental.client.TromboneArmPose;
import com.createinstrumental.client.TromboneRenderer;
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

/**
 * A player figure, wearing the viewer's own skin, holding the trumpet in Jack's pose.
 * Valves move and sound rings leave the bell following the scripted {@link TrumpetPerformance}.
 */
public class TrumpeterElement extends AnimatedSceneElementBase {
    private final Vec3 feet;
    private final float yaw;
    private final TrumpetPerformance performance;
    private final ItemStack trumpet;
    private final boolean trombone;
    private PlayerModel<LivingEntity> model;
    private PlayerSkin skin;

    public TrumpeterElement(Vec3 feet, float yaw, TrumpetPerformance performance) {
        this.feet = feet;
        this.yaw = yaw;
        this.performance = performance;
        this.trombone = performance instanceof TrombonePerformance;
        this.trumpet = new ItemStack(trombone ? ModItems.TROMBONE.get() : ModItems.TRUMPET.get());
    }

    @Override
    public void tick(PonderScene scene) {
        performance.tick();
        PonderTrumpetVoice.tick(this, performance.blowing,
                performance.concertPitch(), performance.dynamic);
        if (!performance.blowing) {
            return;
        }
        PonderLevel level = scene.getWorld();
        Vec3 forward = forward();
        Vec3 bell = trombone
                ? feet.add(0, 1.62 - 0.2, 0).add(forward.scale(1.5)).add(new Vec3(forward.z, 0, -forward.x).scale(0.22))
                : feet.add(0, 1.62 - 0.15, 0).add(forward.scale(1.3));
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

        // reset to a standing adult (EntityModel.young defaults to true, which drew a baby
        // player: big head, half-size body, so the trumpet floated above it), then the pose
        model.young = false;
        model.crouching = false;
        model.riding = false;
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
        float slideOffset = trombone ? (float) (((TrombonePerformance) performance).slide(partialTicks) - 1) : 0F;
        if (trombone) {
            TromboneArmPose.apply(model, HumanoidArm.RIGHT, slideOffset);
        } else {
            TrumpetArmPose.apply(model, null, HumanoidArm.RIGHT);
        }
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
        ps.pushPose();
        model.translateToHand(HumanoidArm.RIGHT, ps); // includes the slim-arm offset
        ps.mulPose(Axis.XP.rotationDegrees(-90F));
        ps.mulPose(Axis.YP.rotationDegrees(180F));
        ps.translate(1F / 16F, 0.125F, -0.625F);
        BakedModel baked = mc.getItemRenderer().getModel(trumpet, level, null, 0);
        baked.getTransforms().getTransform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND).apply(false, ps);
        ps.translate(-0.5F, -0.5F, -0.5F);
        float[] valves = {performance.valve(0, partialTicks), performance.valve(1, partialTicks),
                performance.valve(2, partialTicks)};
        TrumpetRenderer.valveOverride = valves;
        TromboneRenderer.slideOverride = slideOffset;
        try {
            IClientItemExtensions.of(trumpet).getCustomRenderer().renderByItem(trumpet,
                    ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, ps, own, light, OverlayTexture.NO_OVERLAY);
        } finally {
            TrumpetRenderer.valveOverride = null;
            TromboneRenderer.slideOverride = null;
        }
        ps.popPose();
        ps.popPose();
        graphics.flush();
    }
}
