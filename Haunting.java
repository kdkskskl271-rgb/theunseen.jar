package com.unseen.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.unseen.TheUnseen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import java.io.File;
import java.nio.file.Files;
import java.util.Random;

/** Client-only illusions: sounds and silhouettes that leave no trace. */
public class Haunting {
    private static final Random RND = new Random();
    private static int wait = 6000, life, seen, steps, lastSound = -1;
    public static int glitch;
    private static int history = -1, fakeTicks;
    private static BlockPos fakePos;
    private static BlockState real, fake;
    private static Vec3 drift = Vec3.ZERO;
    private static float scale = 1;
    private static Vec3 figure, stepPos;
    private static boolean cameraOnly;

    public static void reset() {
        wait = 6000; life = steps = glitch = fakeTicks = 0; figure = null; history = -1;
    }

    public static void tick(LocalPlayer p) {
        if (steps > 0 && p.tickCount % 9 == 0) {
            steps--;
            play(p, stepPos, TheUnseen.STEP.get(), 0.8f);
            stepPos = stepPos.add(p.position().subtract(stepPos).normalize().scale(0.7));
        }
        if (glitch > 0) glitch--;
        if (fakeTicks > 0 && --fakeTicks == 0 && p.level().getBlockState(fakePos) == fake)
            p.level().setBlock(fakePos, real, 3);
        if (Camera.on && RND.nextInt(1800) == 0) {
            glitch = 6 + RND.nextInt(10);
            play(p, p.position(), TheUnseen.STATIC.get(), 1f);
        }
        if (figure != null) {
            figure = figure.add(drift);
            Vec3 to = figure.add(0, 1, 0).subtract(p.getEyePosition());
            boolean looking = to.normalize().dot(p.getLookAngle()) > 0.9;
            if (looking) seen++;
            if (--life <= 0 || to.length() < 18 || seen > 50 || (seen > 8 && !looking)) figure = null;
        }
        if (--wait > 0) return;
        long t = p.level().getDayTime();
        long day = t / 24000;
        if (history < 0) history = loadHistory();
        double seconds = 420 - Math.min(day, 20) * 10 - Math.min(history, 100);
        if (t % 24000 > 13000) seconds *= 0.7;
        var biome = p.level().getBiome(p.blockPosition());
        if (biome.is(BiomeTags.IS_FOREST) || biome.is(BiomeTags.IS_TAIGA) || biome.is(Biomes.SWAMP)) seconds *= 0.8;
        if (p.blockPosition().distSqr(p.level().getSharedSpawnPos()) > 1000 * 1000) seconds *= 0.85;
        wait = (int) (seconds * 20 * (0.6 + RND.nextDouble() * 0.8) / TheUnseen.FREQUENCY.get());
        trigger(p, day);
        saveHistory(++history);
    }

    private static File historyFile() {
        return new File(Tapes.root(), "history.txt");
    }

    private static int loadHistory() {
        try { return Integer.parseInt(Files.readString(historyFile().toPath()).trim()); }
        catch (Exception e) { return 0; }
    }

    private static void saveHistory(int n) {
        try {
            Tapes.root().mkdirs();
            Files.writeString(historyFile().toPath(), String.valueOf(n));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void trigger(LocalPlayer p, long day) {
        double heavy = TheUnseen.INTENSITY.get();
        if (day >= 2 && RND.nextDouble() < 0.4 * heavy && spawnFigure(p)) return;
        if (day >= 3 && RND.nextDouble() < 0.25 * heavy && fakeBlock(p)) return;
        SoundEvent[] pool = {TheUnseen.STEP.get(), SoundEvents.WOODEN_DOOR_CLOSE, TheUnseen.DRONE.get(),
                TheUnseen.WHISPER.get(), TheUnseen.CALL.get(), TheUnseen.RADIO.get()};
        int kind;
        do kind = RND.nextInt(day < 1 ? 3 : pool.length); while (kind == lastSound);
        lastSound = kind;
        Vec3 back = p.position().subtract(Vec3.directionFromRotation(0, p.getYRot()).scale(8))
                .add(RND.nextInt(9) - 4, 0, RND.nextInt(9) - 4);
        if (kind == 0) { stepPos = back; steps = 3 + RND.nextInt(3); }
        else play(p, back, pool[kind], 0.9f + RND.nextFloat() * 0.2f);
        if (day >= 4 && RND.nextInt(5) == 0) glitch = 8;
    }

    /** A light goes out or a stone looks different: only on screen, restored after a few seconds. */
    private static boolean fakeBlock(LocalPlayer p) {
        if (fakeTicks > 0) return false;
        for (int i = 0; i < 400; i++) {
            BlockPos at = p.blockPosition().offset(RND.nextInt(17) - 8, RND.nextInt(5) - 1, RND.nextInt(17) - 8);
            BlockState s = p.level().getBlockState(at);
            BlockState other = s.is(Blocks.TORCH) || s.is(Blocks.WALL_TORCH) || s.is(Blocks.LANTERN)
                    ? Blocks.AIR.defaultBlockState()
                    : s.is(Blocks.STONE) || s.is(Blocks.COBBLESTONE) ? Blocks.MOSSY_COBBLESTONE.defaultBlockState() : null;
            if (other == null) continue;
            fakePos = at;
            real = s;
            fake = other;
            fakeTicks = 60 + RND.nextInt(100);
            p.level().setBlock(at, other, 3);
            return true;
        }
        return false;
    }

    public static boolean spawnFigure(LocalPlayer p) {
        float yaw = p.getYRot() + (RND.nextBoolean() ? 1 : -1) * (20 + RND.nextInt(25));
        Vec3 at = p.position().add(Vec3.directionFromRotation(0, yaw).scale(32 + RND.nextInt(18)));
        BlockPos top = p.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, BlockPos.containing(at));
        if (!p.level().canSeeSky(p.blockPosition().above()) || Math.abs(top.getY() - p.getY()) > 14) return false;
        figure = new Vec3(top.getX() + 0.5, top.getY(), top.getZ() + 0.5);
        cameraOnly = RND.nextInt(3) == 0;
        life = 600;
        drift = Vec3.ZERO;
        scale = 0.85f + RND.nextFloat() * 0.4f;
        if (RND.nextInt(4) == 0) { // something passing by
            drift = Vec3.directionFromRotation(0, yaw + 90).scale(0.18);
            life = 60;
        }
        seen = 0;
        return true;
    }

    private static void play(LocalPlayer p, Vec3 at, SoundEvent sound, float pitch) {
        float v = TheUnseen.VOLUME.get().floatValue();
        p.level().playLocalSound(at.x, at.y, at.z, sound, SoundSource.AMBIENT, v, pitch, false);
    }

    public static void render(PoseStack pose) {
        if (figure == null || (cameraOnly && !Camera.on)) return;
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        pose.pushPose();
        pose.translate(figure.x - cam.x, figure.y - cam.y, figure.z - cam.z);
        pose.mulPose(com.mojang.math.Axis.YP.rotation((float) Math.atan2(cam.x - figure.x, cam.z - figure.z)));
        pose.scale(scale, scale, scale);
        Matrix4f m = pose.last().pose();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.disableCull();
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        quad(b, m, -0.25f, 0f, -0.02f, 0.8f);
        quad(b, m, 0.02f, 0f, 0.25f, 0.8f);
        quad(b, m, -0.25f, 0.8f, 0.25f, 1.6f);
        quad(b, m, -0.46f, 0.75f, -0.27f, 1.58f);
        quad(b, m, 0.27f, 0.75f, 0.46f, 1.58f);
        quad(b, m, -0.23f, 1.62f, 0.23f, 2.08f);
        Tesselator.getInstance().end();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        pose.popPose();
    }

    private static void quad(BufferBuilder b, Matrix4f m, float x1, float y1, float x2, float y2) {
        int a = (int) Math.min(255, 215 * TheUnseen.VISUAL.get());
        b.vertex(m, x1, y1, 0).color(8, 8, 10, a).endVertex();
        b.vertex(m, x2, y1, 0).color(8, 8, 10, a).endVertex();
        b.vertex(m, x2, y2, 0).color(8, 8, 10, a).endVertex();
        b.vertex(m, x1, y2, 0).color(8, 8, 10, a).endVertex();
    }
}
