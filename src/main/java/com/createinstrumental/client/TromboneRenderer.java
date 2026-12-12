package com.createinstrumental.client;

import com.createinstrumental.CreateInstrumental;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * Draws the trombone as a body and a moving outer slide.
 *
 * <p>Held in third person, the slide hand reaches forward with the slide (see
 * {@link TromboneArmPose}), so here the body is pushed back by the same amount and the slide
 * stays in the hand. In first person the arm doesn't move, so the slide is pushed out instead.
 * (The trombone's frame in the right hand has its forward axis along -z, as for the trumpet.)
 */
public class TromboneRenderer extends BlockEntityWithoutLevelRenderer {
    public static final ModelResourceLocation BODY = part("trombone_body");
    public static final ModelResourceLocation SLIDE = part("trombone_slide");

    /** When set (Ponder scenes), the slide offset to draw, in pixels. */
    public static Float slideOverride;

    public TromboneRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    private static ModelResourceLocation part(String name) {
        return ModelResourceLocation.standalone(CreateInstrumental.id("item/" + name));
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose,
                             MultiBufferSource buffers, int light, int overlay) {
        Minecraft mc = Minecraft.getInstance();
        VertexConsumer consumer = buffers.getBuffer(Sheets.cutoutBlockSheet());
        float bodyBack = 0F;
        float slideOut = 0F;
        if (context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND) {
            bodyBack = slideOverride != null ? slideOverride : TromboneArmPose.lastSlideOffset;
        } else if (context.firstPerson()) {
            slideOut = PlayingMode.slideOffsetPixels();
        }
        pose.pushPose();
        pose.translate(0F, 0F, bodyBack / 16F);
        draw(mc, BODY, pose, consumer, light, overlay);
        pose.popPose();
        pose.pushPose();
        pose.translate(0F, 0F, -slideOut / 16F);
        draw(mc, SLIDE, pose, consumer, light, overlay);
        pose.popPose();
    }

    private static void draw(Minecraft mc, ModelResourceLocation id, PoseStack pose, VertexConsumer consumer,
                             int light, int overlay) {
        BakedModel model = mc.getModelManager().getModel(id);
        mc.getBlockRenderer().getModelRenderer().renderModel(pose.last(), consumer, null, model,
                1F, 1F, 1F, light, overlay, ModelData.EMPTY, Sheets.cutoutBlockSheet());
    }
}
