package com.createinstrumental.client;

import com.createinstrumental.CreateInstrumental;
import com.createinstrumental.registry.ModItems;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import com.createinstrumental.registry.ModParticles;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = CreateInstrumental.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    public static final String KEY_CATEGORY = "key.categories.create_instrumental";

    public static final KeyMapping[] VALVE_KEYS = {
            valveKey(1, GLFW.GLFW_KEY_J),
            valveKey(2, GLFW.GLFW_KEY_K),
            valveKey(3, GLFW.GLFW_KEY_L),
    };

    private static KeyMapping valveKey(int number, int defaultKey) {
        return new KeyMapping("key.create_instrumental.valve_" + number, PlayingModeContext.INSTANCE,
                InputConstants.Type.KEYSYM, defaultKey, KEY_CATEGORY);
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        PlayingMode.init();
        net.createmod.ponder.foundation.PonderIndex.addPlugin(
                new com.createinstrumental.client.ponder.InstrumentalPonderPlugin());
    }

    @SubscribeEvent
    public static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.SOUND_RING.get(), SoundRingParticle.Provider::new);
    }

    @SubscribeEvent
    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(CreateInstrumental.id("harmonic_meter"), new MeterHud());
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        for (KeyMapping key : VALVE_KEYS) {
            event.register(key);
        }
    }

    @SubscribeEvent
    public static void registerModels(ModelEvent.RegisterAdditional event) {
        event.register(TrumpetRenderer.BODY);
        event.register(TromboneRenderer.BODY);
        event.register(TromboneRenderer.SLIDE);
        for (var valve : TrumpetRenderer.VALVES) {
            event.register(valve);
        }
    }

    @SubscribeEvent
    public static void registerItemExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            private TrumpetRenderer renderer;

            @Override
            public net.minecraft.client.model.HumanoidModel.ArmPose getArmPose(
                    net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.InteractionHand hand,
                    net.minecraft.world.item.ItemStack stack) {
                return hand == net.minecraft.world.InteractionHand.MAIN_HAND ? TrumpetArmPose.get() : null;
            }

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new TrumpetRenderer();
                }
                return renderer;
            }
        }, ModItems.TRUMPET.get());
        event.registerItem(new IClientItemExtensions() {
            private TromboneRenderer renderer;

            @Override
            public net.minecraft.client.model.HumanoidModel.ArmPose getArmPose(
                    net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.InteractionHand hand,
                    net.minecraft.world.item.ItemStack stack) {
                return hand == net.minecraft.world.InteractionHand.MAIN_HAND ? TromboneArmPose.get() : null;
            }

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new TromboneRenderer();
                }
                return renderer;
            }
        }, ModItems.TROMBONE.get());
    }

    private ClientSetup() {}
}
