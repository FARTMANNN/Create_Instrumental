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
 * Draws the trumpet from Jack's model, split into the body and three valve caps
 * so the caps can be pushed down while playing.
 */
public class TrumpetRenderer extends BlockEntityWithoutLevelRenderer {
    public static final ModelResourceLocation BODY = part("trumpet_body");
    /** Index 0 = valve 1 (nearest the mouthpiece). */
    public static final ModelResourceLocation[] VALVES = {
            part("trumpet_valve_1"), part("trumpet_valve_2"), part("trumpet_valve_3")
    };

    /** When set (Ponder scenes), valve press amounts to draw instead of the local player's. */
    public static float[] valveOverride;

    public TrumpetRenderer() {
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
        float partialTick = mc.getTimer().getGameTimeDeltaPartialTick(false);
        boolean held = context.firstPerson()
                || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;

        draw(mc, BODY, pose, consumer, light, overlay);
        for (int i = 0; i < 3; i++) {
            float amount = valveOverride != null ? valveOverride[i]
                    : held ? valveAmount(context, i, partialTick) : 0F;
            float down = amount * TrumpetValves.TRAVEL_PIXELS / 16F;
            pose.pushPose();
            pose.translate(0F, -down, 0F);
            draw(mc, VALVES[i], pose, consumer, light, overlay);
            pose.popPose();
        }
    }

    /** Your own valves in first person or on you; another player's from what the server relayed. */
    private static float valveAmount(ItemDisplayContext context, int valve, float partialTick) {
        var entity = TrumpetArmPose.lastPosed;
        if (context.firstPerson() || entity == null || entity == Minecraft.getInstance().player) {
            return TrumpetValves.amount(valve, partialTick);
        }
        return Math.max(0F, RemotePlayers.valve(entity, valve, partialTick));
    }

    private static void draw(Minecraft mc, ModelResourceLocation id, PoseStack pose, VertexConsumer consumer,
                             int light, int overlay) {
        BakedModel model = mc.getModelManager().getModel(id);
        mc.getBlockRenderer().getModelRenderer().renderModel(pose.last(), consumer, null, model,
                1F, 1F, 1F, light, overlay, ModelData.EMPTY, Sheets.cutoutBlockSheet());
    }
}
