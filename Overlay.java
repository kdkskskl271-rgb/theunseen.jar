package com.unseen.client;

import com.unseen.TheUnseen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import java.util.Random;

public class Overlay {
    private static final Random RND = new Random();

    public static void draw(GuiGraphics g, int w, int h) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        float v = TheUnseen.VISUAL.get().floatValue();
        if (Haunting.glitch > 0 && v > 0) {
            for (int i = 0; i < 6 * v; i++) {
                int gy = RND.nextInt(h);
                g.fill(0, gy, w, gy + 1 + RND.nextInt(4), 0x40FFFFFF);
            }
        }
        if (!Camera.on) return;
        float s = TheUnseen.VHS_STRENGTH.get().floatValue();
        g.fill(0, 0, w, h, (int) (28 * s) << 24 | 0x304020);
        for (int y = 0; y < h; y += 3) g.fill(0, y, w, y + 1, (int) (45 * s) << 24);
        for (int i = 0; i < 180 * s; i++) {
            int x = RND.nextInt(w), y = RND.nextInt(h);
            g.fill(x, y, x + 1 + RND.nextInt(3), y + 1, 0x50FFFFFF);
        }
        int band = (int) (System.currentTimeMillis() / 25 % (h + 40)) - 20;
        g.fill(0, band, w, band + 6, (int) (30 * s) << 24 | 0xFFFFFF);
        g.fill(0, band + 7, w, band + 8, (int) (60 * s) << 24 | 0xFF0040);
        g.fill(0, band + 9, w, band + 10, (int) (60 * s) << 24 | 0x00E0FF);

        if (Camera.recording) {
            int sec = Camera.recordTicks / 20;
            g.drawString(mc.font, String.format("● REC %02d:%02d", sec / 60, sec % 60), 12, 12, 0xFF3030);
        } else {
            g.drawString(mc.font, "STBY  [R] [P]", 12, 12, 0xFFFFFF);
        }
        long t = mc.level.getDayTime();
        long min = (t % 24000 + 6000) % 24000 * 60 / 1000;
        g.drawString(mc.font, String.format("GÜN %d  %02d:%02d", t / 24000 + 1, min / 60, min % 60),
                12, h - 20, 0xFFFFFF);
        var cam = Camera.held();
        int left = 100 - cam.getDamageValue() * 100 / Math.max(1, cam.getMaxDamage());
        g.drawString(mc.font, "BAT " + left + "%", w - 60, 12, left < 20 ? 0xFF3030 : 0xFFFFFF);
    }
}
