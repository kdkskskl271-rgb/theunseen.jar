package com.unseen.client;

import com.unseen.Net;
import com.unseen.TheUnseen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;

public class Camera {
    public static boolean on, recording;
    public static int recordTicks, onTicks;

    public static ItemStack held() {
        var p = Minecraft.getInstance().player;
        if (p == null) return ItemStack.EMPTY;
        if (p.getMainHandItem().is(TheUnseen.CAMERA.get())) return p.getMainHandItem();
        if (p.getOffhandItem().is(TheUnseen.CAMERA.get())) return p.getOffhandItem();
        return ItemStack.EMPTY;
    }

    public static boolean empty() {
        ItemStack s = held();
        return s.getDamageValue() >= s.getMaxDamage() - 1;
    }

    public static void toggle() {
        if (!on && empty()) { say("msg.unseen.battery"); return; }
        if (on) stop();
        on = !on;
        click(on ? TheUnseen.CAM_START.get() : TheUnseen.CAM_STOP.get());
    }

    public static void toggleRecording() {
        if (!on) return;
        if (recording) { stop(); return; }
        var p = Minecraft.getInstance().player;
        if (!p.getAbilities().instabuild && !p.getInventory().contains(new ItemStack(TheUnseen.BLANK.get()))) {
            say("msg.unseen.tape");
            return;
        }
        Net.CHANNEL.sendToServer(new Net.Msg(1, ""));
        recording = true;
        recordTicks = 0;
        Tapes.start();
        click(TheUnseen.CAM_START.get());
    }

    public static void stop() {
        if (!recording) return;
        recording = false;
        Net.CHANNEL.sendToServer(new Net.Msg(2, Tapes.id()));
        click(TheUnseen.CAM_STOP.get());
    }

    public static void tick() {
        if (!on) return;
        if (held().isEmpty() || empty()) {
            stop();
            on = false;
            return;
        }
        if (++onTicks % 40 == 0) Net.CHANNEL.sendToServer(new Net.Msg(0, ""));
        if (recording && ++recordTicks >= 20 * 120) stop();
    }

    private static void say(String key) {
        Minecraft.getInstance().player.displayClientMessage(Component.translatable(key), true);
    }

    private static void click(SoundEvent s) {
        Minecraft.getInstance().getSoundManager()
                .play(SimpleSoundInstance.forUI(s, 1f, TheUnseen.VOLUME.get().floatValue()));
    }
}
