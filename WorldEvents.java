package com.unseen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Real, harmless traces. Nothing is destroyed and no item is ever removed. */
@Mod.EventBusSubscriber(modid = TheUnseen.ID)
public class WorldEvents {
    private static Animal starer;
    private static int stare;

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p)) return;
        if (stare > 0 && starer != null && starer.isAlive()) {
            stare--;
            starer.getNavigation().stop();
            starer.getLookControl().setLookAt(p, 30f, 30f);
        }
        if (!TheUnseen.WORLD_EVENTS.get() || p.tickCount % 1200 != 0) return;
        long day = p.level().getDayTime() / 24000L;
        double chance = 0.07 * TheUnseen.FREQUENCY.get() * TheUnseen.INTENSITY.get();
        if (day < 2 || p.getRandom().nextDouble() > chance) return;
        force(p, p.getRandom().nextInt(day < 4 ? 1 : 4));
    }

    public static void force(ServerPlayer p, int kind) {
        var level = p.level();
        var r = p.getRandom();
        BlockPos here = p.blockPosition();
        if (kind == 0) {
            var list = level.getEntitiesOfClass(Animal.class, p.getBoundingBox().inflate(20));
            if (!list.isEmpty()) { starer = list.get(r.nextInt(list.size())); stare = 160; }
        } else if (kind == 1) {
            for (BlockPos pos : BlockPos.betweenClosed(here.offset(-10, -2, -10), here.offset(10, 3, 10))) {
                BlockState s = level.getBlockState(pos);
                if (s.is(BlockTags.WOODEN_DOORS) && pos.distSqr(here) > 25) {
                    ((DoorBlock) s.getBlock()).setOpen(null, level, s, pos.immutable(), !s.getValue(DoorBlock.OPEN));
                    return;
                }
            }
        } else if (kind == 2) { // a new mark behind the player, on natural ground only
            Vec3 b = p.position().subtract(Vec3.directionFromRotation(0, p.getYRot()).scale(9));
            for (int y = 3; y >= -3; y--) {
                BlockPos at = BlockPos.containing(b.x, p.getY() + y, b.z);
                BlockState under = level.getBlockState(at.below());
                if (level.getBlockState(at).isAir() && under.isFaceSturdy(level, at.below(), Direction.UP)
                        && (under.is(BlockTags.DIRT) || under.is(BlockTags.BASE_STONE_OVERWORLD))) {
                    level.setBlock(at, TheUnseen.SYMBOL.get().defaultBlockState(), 3);
                    return;
                }
            }
        } else { // two hotbar slots swap places
            var inv = p.getInventory();
            int a = r.nextInt(9), b = r.nextInt(9);
            if (a == b || a == inv.selected || b == inv.selected) return;
            ItemStack first = inv.getItem(a);
            inv.setItem(a, inv.getItem(b));
            inv.setItem(b, first);
        }
    }
}
