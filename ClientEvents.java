package com.unseen.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.unseen.TheUnseen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TheUnseen.ID, value = Dist.CLIENT)
public class ClientEvents {
    static final KeyMapping RECORD = new KeyMapping("key.unseen.record", InputConstants.KEY_R, "key.categories.unseen");
    static final KeyMapping MENU = new KeyMapping("key.unseen.menu", InputConstants.KEY_O, "key.categories.unseen");
    static final KeyMapping PLAY = new KeyMapping("key.unseen.tapes", InputConstants.KEY_P, "key.categories.unseen");

    @Mod.EventBusSubscriber(modid = TheUnseen.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class Setup {
        @SubscribeEvent
        public static void keys(RegisterKeyMappingsEvent e) {
            e.register(RECORD);
            e.register(PLAY);
            e.register(MENU);
        }

        @SubscribeEvent
        public static void setup(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent e) {
            net.minecraftforge.fml.ModLoadingContext.get().registerExtensionPoint(
                    net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory.class,
                    () -> new net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory(
                            (mc, parent) -> new SettingsScreen(parent)));
        }

        @SubscribeEvent
        public static void overlay(RegisterGuiOverlaysEvent e) {
            e.registerAboveAll("vhs", (gui, g, pt, w, h) -> Overlay.draw(g, w, h));
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (e.phase != TickEvent.Phase.END) return;
        if (mc.player == null) { Camera.on = Camera.recording = false; Haunting.reset(); return; }
        if (mc.isPaused()) return;
        while (RECORD.consumeClick()) Camera.toggleRecording();
        while (PLAY.consumeClick()) TapeScreen.open("");
        while (MENU.consumeClick()) mc.setScreen(new SettingsScreen(null));
        Camera.tick();
        Haunting.tick(mc.player);
    }

    private static int lastFrame = -1;

    @SubscribeEvent
    public static void frame(TickEvent.RenderTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !Camera.recording || Minecraft.getInstance().screen != null) return;
        int n = Camera.recordTicks / 4;
        if (n != lastFrame) { lastFrame = n; Tapes.capture(); }
    }

    @SubscribeEvent
    public static void world(RenderLevelStageEvent e) {
        if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) Haunting.render(e.getPoseStack());
    }

    @SubscribeEvent
    public static void hand(RenderHandEvent e) {
        if (Camera.on) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void shake(ViewportEvent.ComputeCameraAngles e) {
        if (!Camera.on) return;
        double t = System.currentTimeMillis() / 1000.0;
        float s = TheUnseen.VHS_STRENGTH.get().floatValue();
        e.setRoll(e.getRoll() + (float) Math.sin(t * 1.7) * 0.4f * s);
        e.setPitch(e.getPitch() + (float) Math.sin(t * 2.9) * 0.15f * s);
    }

    /** /unseen_test forces an event so it can be checked without waiting. */
    @SubscribeEvent
    public static void commands(RegisterClientCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("unseen_test")
                .executes(c -> { Haunting.trigger(Minecraft.getInstance().player, 5); return 1; })
                .then(Commands.literal("world")
                        .then(Commands.argument("kind", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 3))
                                .executes(c -> {
                                    var mc = Minecraft.getInstance();
                                    var server = mc.getSingleplayerServer();
                                    int kind = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "kind");
                                    if (server != null) server.execute(() -> com.unseen.WorldEvents.force(
                                            server.getPlayerList().getPlayer(mc.player.getUUID()), kind));
                                    return 1;
                                })))
                .then(Commands.literal("figure")
                        .executes(c -> Haunting.spawnFigure(Minecraft.getInstance().player) ? 1 : 0)));
    }
}
