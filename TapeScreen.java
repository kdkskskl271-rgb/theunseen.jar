package com.unseen.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import java.io.File;
import java.io.FileInputStream;
import java.util.Arrays;

public class TapeScreen extends Screen {
    private static final ResourceLocation TEX = new ResourceLocation("unseen", "tape_frame");
    private final String wanted;
    private File[] tapes, frames = new File[0];
    private int tape, frame, ticks, iw, ih;

    public TapeScreen(String wanted) {
        super(Component.literal("VHS"));
        this.wanted = wanted;
    }

    public static void open(String id) {
        Camera.stop();
        Minecraft.getInstance().setScreen(new TapeScreen(id));
    }

    @Override
    protected void init() {
        tapes = Tapes.root().listFiles(File::isDirectory);
        if (tapes == null) tapes = new File[0];
        Arrays.sort(tapes);
        int start = tapes.length - 1;
        for (int i = 0; i < tapes.length; i++) if (tapes[i].getName().equals(wanted)) start = i;
        select(start);
    }

    private void select(int i) {
        if (tapes.length == 0) return;
        tape = Math.floorMod(i, tapes.length);
        frames = tapes[tape].listFiles((d, n) -> n.endsWith(".png"));
        if (frames == null) frames = new File[0];
        Arrays.sort(frames);
        frame = 0;
        load();
    }

    private void load() {
        iw = 0;
        if (frame >= frames.length) return;
        try (FileInputStream in = new FileInputStream(frames[frame])) {
            NativeImage img = NativeImage.read(in);
            haunt(img);
            iw = img.getWidth();
            ih = img.getHeight();
            minecraft.getTextureManager().register(TEX, new DynamicTexture(img));
        } catch (Exception ex) {
            iw = 0;
        }
    }

    /** Some tapes show, on replay only, a figure that was not there while recording. */
    private void haunt(NativeImage img) {
        int h = Math.abs(tapes[tape].getName().hashCode());
        if (h % 3 != 0 || frames.length < 20) return;
        int from = frames.length / 3 + h % 7;
        if (frame < from || frame > from + 9) return;
        int w = img.getWidth(), fh = img.getHeight() / 6, fw = fh / 4;
        int cx = w / 5 + h % (w * 3 / 5), top = img.getHeight() / 2 - fh / 2;
        for (int y = 0; y < fh; y++) {
            int half = y < fh / 5 ? fw / 2 : y < fh / 4 ? 1 : fw;
            for (int x = cx - half; x <= cx + half; x++)
                if (x >= 0 && x < w) {
                    int c = img.getPixelRGBA(x, top + y);
                    img.setPixelRGBA(x, top + y, 0xFF000000 | ((c >> 2) & 0x3F3F3F));
                }
        }
    }

    @Override
    public void tick() {
        if (++ticks % 4 == 0 && frames.length > 0) {
            frame = (frame + 1) % frames.length;
            load();
        }
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == 263) { select(tape - 1); return true; }
        if (key == 262) { select(tape + 1); return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        g.fill(0, 0, width, height, 0xFF000000);
        String label = "VHS: --";
        if (iw > 0) {
            int w = width - 60, h = w * ih / iw;
            if (h > height - 50) { h = height - 50; w = h * iw / ih; }
            g.blit(TEX, (width - w) / 2, (height - h) / 2, w, h, 0, 0, iw, ih, iw, ih);
            for (int y = (height - h) / 2; y < (height + h) / 2; y += 3)
                g.fill((width - w) / 2, y, (width + w) / 2, y + 1, 0x30000000);
            label = "VHS " + (tape + 1) + "/" + tapes.length + "   < >";
        }
        g.drawCenteredString(font, label, width / 2, height - 18, 0xFFFFFF);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
