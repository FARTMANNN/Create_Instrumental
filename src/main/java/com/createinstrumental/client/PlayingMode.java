package com.createinstrumental.client;

import com.createinstrumental.CreateInstrumental;
import com.createinstrumental.client.sound.TrumpetVoice;
import com.createinstrumental.item.InstrumentItem;
import com.createinstrumental.music.Instrument;
import com.createinstrumental.music.TrombonePitch;
import com.createinstrumental.music.TrumpetPitch;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import java.util.Set;
import net.minecraft.client.KeyMapping;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * Client-side Playing Mode, shared by every instrument.
 *
 * <p>While active: the camera looks at the player from a 3/4 front angle, walking and jumping
 * are locked, the mouse no longer turns you (up/down moves the meter, left/right moves a
 * trombone's slide), the scroll
 * wheel sets the dynamics, the hotbar and crosshair are hidden, and vertical mouse
 * movement drives {@link #meter()} instead of the camera. Holding left click blows.
 *
 * <p>Leaves on sneak + right-click, any screen opening (Esc, inventory, chat),
 * switching away from the instrument, taking damage, dying, or mounting something.
 */
@EventBusSubscriber(modid = CreateInstrumental.MOD_ID, value = Dist.CLIENT)
public final class PlayingMode {
    /** Camera placement while playing: degrees round from straight-on, look-down angle, distance. */
    public static final float CAMERA_YAW_OFFSET = 40F;
    public static final float CAMERA_PITCH = 12F;
    public static final float CAMERA_DISTANCE = 2.8F;

    /** The trombone is longer: the camera stands further back. */
    public static final float TROMBONE_CAMERA_DISTANCE = 3.6F;

    /** Mouse travel, in screen pixels, that sweeps the whole meter. */
    private static final double PIXELS_PER_FULL_METER = 600.0;
    /** Mouse travel, in screen pixels, that runs the trombone slide from 1st to 7th position. */
    private static final double PIXELS_PER_FULL_SLIDE = 500.0;

    private static boolean active;
    private static ItemStack instrument = ItemStack.EMPTY;
    private static CameraType previousCamera = CameraType.FIRST_PERSON;
    private static double meter = 0.5;
    private static double lastMouseY = Double.NaN;
    private static double lastMouseX = Double.NaN;
    private static Instrument kind = Instrument.TRUMPET;
    /** Trombone slide, 0 = closed (1st position) .. 1 = all the way out (7th). */
    private static double slide;
    private static double slidePosition = 1;
    /** The right-click that entered must be let go before another one can leave. */
    private static boolean useReleasedSinceEnter;
    /** After leaving with right-click, a held right-click must not re-enter. */
    private static boolean useReleasedSinceExit = true;
    private static TrumpetVoice voice;
    private static boolean blowing;
    private static double writtenPitch = 72;
    private static boolean bending;
    private static float previousPitch;
    /** Dynamics, 0 = pp .. 5 = ff, changed with the scroll wheel. */
    private static int dynamic = 3;
    public static final String[] DYNAMIC_NAMES = {"pp", "p", "mp", "mf", "f", "ff"};
    private static final float[] DYNAMIC_VOLUMES = {0.25F, 0.4F, 0.55F, 0.7F, 0.85F, 1.0F};

    public static void init() {
        InstrumentItem.enterPlayingMode = PlayingMode::enter;
    }

    public static boolean isActive() {
        return active;
    }

    public static boolean isBlowing() {
        return blowing;
    }

    public static int dynamic() {
        return dynamic;
    }

    public static float volume() {
        return DYNAMIC_VOLUMES[dynamic];
    }

    /** True while sneak is held, so the pitch follows the mouse instead of snapping. */
    public static boolean isBending() {
        return bending;
    }

    /** Written pitch (MIDI, fractional) the trumpet is set to right now. */
    public static double writtenPitch() {
        return writtenPitch;
    }

    public static Instrument instrument() {
        return kind;
    }

    /** Trombone slide position, 1..7 (fractional while gliding with Sneak). */
    public static double slidePosition() {
        return slidePosition;
    }

    /** How far the slide is out, in model pixels, for the arm pose and the renderer. */
    public static float slideOffsetPixels() {
        return active && kind == Instrument.TROMBONE ? (float) (slidePosition - 1) : 0F;
    }

    public static float cameraDistance() {
        return kind == Instrument.TROMBONE ? TROMBONE_CAMERA_DISTANCE : CAMERA_DISTANCE;
    }

    /** 0 = bottom of the meter, 1 = top. */
    public static double meter() {
        return meter;
    }

    private static void enter(Player player) {
        Minecraft mc = Minecraft.getInstance();
        if (active || player != mc.player || !useReleasedSinceExit) {
            return;
        }
        active = true;
        instrument = player.getMainHandItem().getItem() instanceof InstrumentItem
                ? player.getMainHandItem() : player.getOffhandItem();
        kind = ((InstrumentItem) instrument.getItem()).instrument();
        slide = 0;
        slidePosition = 1;
        lastMouseX = Double.NaN;
        previousCamera = mc.options.getCameraType();
        mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        lastMouseY = Double.NaN;
        useReleasedSinceEnter = false;
        voice = new TrumpetVoice(player);
        // Level the head out so the trumpet points forward; it's put back on exit.
        previousPitch = player.getXRot();
        player.setXRot(0F);
        player.xRotO = 0F;
        mc.player.displayClientMessage(Component.translatable(kind == Instrument.TROMBONE
                ? "message.create_instrumental.playing_mode.enter.trombone"
                : "message.create_instrumental.playing_mode.enter"), true);
    }

    public static void exit() {
        if (!active) {
            return;
        }
        active = false;
        instrument = ItemStack.EMPTY;
        if (voice != null) {
            voice.release();
            voice = null;
        }
        blowing = false;
        bending = false;
        Minecraft mc = Minecraft.getInstance();
        mc.options.setCameraType(previousCamera);
        if (mc.player != null) {
            mc.player.setXRot(previousPitch);
            mc.player.xRotO = previousPitch;
        }
        for (int i = 0; i < 3; i++) {
            TrumpetValves.setPressed(i, false);
        }
    }

    // ----- staying in or leaving the mode -----

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (active && (player == null || !player.isAlive() || player.isPassenger() || player.hurtTime > 0
                || !holdingInstrument(player))) {
            exit();
        }
        if (!mc.options.keyUse.isDown()) {
            useReleasedSinceExit = true;
            if (active) {
                useReleasedSinceEnter = true;
            }
        }
        for (int i = 0; i < 3; i++) {
            TrumpetValves.setPressed(i, active && ClientSetup.VALVE_KEYS[i].isDown());
        }
        TrumpetValves.tick();

        if (active && voice != null) {
            bending = mc.options.keyShift.isDown();
            double concert;
            if (kind == Instrument.TROMBONE) {
                // The lips always lock onto a partial; Sneak frees the slide for a glissando.
                slidePosition = TrombonePitch.position(slide, !bending);
                writtenPitch = TrombonePitch.pitch(meter, slidePosition);
                concert = writtenPitch;
            } else {
                int lowering = TrumpetPitch.valveLowering(
                        TrumpetValves.isPressed(0), TrumpetValves.isPressed(1), TrumpetValves.isPressed(2));
                // Snaps to the harmonic by default; holding sneak lets the pitch bend freely.
                writtenPitch = bending
                        ? TrumpetPitch.writtenPitch(meter, lowering)
                        : TrumpetPitch.snappedPitch(meter, lowering);
                concert = TrumpetPitch.toConcert(writtenPitch);
            }
            blowing = mc.screen == null && mc.options.keyAttack.isDown();
            voice.setVolume(volume());
            voice.tick(blowing, concert);
            if (blowing) {
                SoundParticles.tick(player, writtenPitch, kind);
            }
        }
    }

    private static boolean holdingInstrument(LocalPlayer player) {
        return player.getMainHandItem().is(instrument.getItem()) || player.getOffhandItem().is(instrument.getItem());
    }

    @SubscribeEvent
    public static void onScreenOpening(ScreenEvent.Opening event) {
        exit();
    }

    // ----- input lock -----

    /**
     * Swallows every keybind except the ones Playing Mode needs, before vanilla or
     * any other mod reads them this tick. Esc still works because it isn't a keybind.
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void blockOtherKeybinds(ClientTickEvent.Pre event) {
        if (!active) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Set<KeyMapping> allowed = Set.of(mc.options.keyUse, mc.options.keyAttack, mc.options.keyShift,
                mc.options.keyScreenshot, ClientSetup.VALVE_KEYS[0], ClientSetup.VALVE_KEYS[1],
                ClientSetup.VALVE_KEYS[2]);
        for (KeyMapping key : mc.options.keyMappings) {
            if (!allowed.contains(key)) {
                key.setDown(false);
                while (key.consumeClick()) {
                    // drain queued presses
                }
            }
        }
    }

    @SubscribeEvent
    public static void onMovementInput(MovementInputUpdateEvent event) {
        if (!active) {
            return;
        }
        var input = event.getInput();
        input.forwardImpulse = 0;
        input.leftImpulse = 0;
        input.up = input.down = input.left = input.right = false;
        input.jumping = false;
        input.shiftKeyDown = false;
    }

    @SubscribeEvent
    public static void onFrame(RenderFrameEvent.Pre event) {
        if (!active) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        double x = mc.mouseHandler.xpos();
        if (kind == Instrument.TROMBONE && !Double.isNaN(lastMouseX) && mc.mouseHandler.isMouseGrabbed()) {
            // mouse right pushes the slide out
            slide = Mth.clamp(slide + (x - lastMouseX) / PIXELS_PER_FULL_SLIDE, 0.0, 1.0);
        }
        lastMouseX = x;
        double y = mc.mouseHandler.ypos();
        if (!Double.isNaN(lastMouseY) && mc.mouseHandler.isMouseGrabbed()) {
            double dy = y - lastMouseY;
            if (mc.options.invertYMouse().get()) {
                dy = -dy;
            }
            meter = Mth.clamp(meter - dy / PIXELS_PER_FULL_METER, 0.0, 1.0);
        }
        lastMouseY = y;
    }

    @SubscribeEvent
    public static void onInteraction(InputEvent.InteractionKeyMappingTriggered event) {
        if (!active) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (event.isUseItem() && mc.options.keyShift.isDown() && useReleasedSinceEnter) {
            exit();
            useReleasedSinceExit = false;
        }
        // Left click will blow (step 3); nothing else may attack, mine or use items while playing.
        event.setCanceled(true);
        event.setSwingHand(false);
    }

    @SubscribeEvent
    public static void onScroll(InputEvent.MouseScrollingEvent event) {
        if (active) {
            event.setCanceled(true);
            int step = event.getScrollDeltaY() > 0 ? 1 : event.getScrollDeltaY() < 0 ? -1 : 0;
            dynamic = Mth.clamp(dynamic + step, 0, DYNAMIC_NAMES.length - 1);
        }
    }

    @SubscribeEvent
    public static void onGuiLayer(RenderGuiLayerEvent.Pre event) {
        if (active && (event.getName().equals(VanillaGuiLayers.HOTBAR)
                || event.getName().equals(VanillaGuiLayers.CROSSHAIR)
                || event.getName().equals(VanillaGuiLayers.EXPERIENCE_BAR)
                || event.getName().equals(VanillaGuiLayers.SELECTED_ITEM_NAME))) {
            event.setCanceled(true);
        }
    }

    private PlayingMode() {}
}
