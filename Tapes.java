package com.unseen.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.unseen.TheUnseen;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import java.io.File;
import java.io.IOException;
import java.util.Random;

/** Each tape is a folder of small PNG frames (5 per second), stored per world. */
public class Tapes {
    private static File current;
    private static int frame;
    private static final int[][] SIZES = {{320, 180}, {426, 240}, {640, 360}};

    public static File root() {
        var server = Minecraft.getInstance().getSingleplayerServer();
        String world = server == null ? "other" : server.getWorldData().getLevelName();
        return new File(Minecraft.getInstance().gameDirectory,
                "unseen_tapes/" + world.replaceAll("[\\\\/:*?\"<>|.]", "_"));
    }

    public static String id() { return current.getName(); }

    public static void start() {
        current = new File(root(), String.valueOf(System.currentTimeMillis()));
        current.mkdirs();
        frame = 0;
    }

    public static void capture() {
        NativeImage full = Screenshot.takeScreenshot(Minecraft.getInstance().getMainRenderTarget());
        File out = new File(current, String.format("%05d.png", frame++));
        int[] size = SIZES[TheUnseen.QUALITY.get()];
        Util.ioPool().execute(() -> {
            try (full; NativeImage small = new NativeImage(size[0], size[1], false)) {
                full.resizeSubRectTo(0, 0, full.getWidth(), full.getHeight(), small);
                degrade(small);
                small.writeToFile(out);
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        });
    }

    /** Chromatic aberration (red channel shifted) plus analog grain. Pixels are ABGR. */
    private static void degrade(NativeImage img) {
        Random r = new Random();
        for (int y = 0; y < img.getHeight(); y++)
            for (int x = 0; x < img.getWidth(); x++) {
                int c = img.getPixelRGBA(x, y);
                int red = img.getPixelRGBA(Math.min(x + 3, img.getWidth() - 1), y) & 0xFF;
                int n = r.nextInt(17) - 8;
                int g = clamp(((c >> 8) & 0xFF) + n), b = clamp(((c >> 16) & 0xFF) + n);
                img.setPixelRGBA(x, y, 0xFF000000 | b << 16 | g << 8 | clamp(red + n));
            }
    }

    private static int clamp(int v) { return Math.max(0, Math.min(255, v)); }
}
