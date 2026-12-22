package com.unseen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Rare abandoned shelters, symbol circles and odd pillars. Only placed in newly generated chunks. */
public class RelicFeature extends Feature<NoneFeatureConfiguration> {
    public RelicFeature() { super(NoneFeatureConfiguration.CODEC); }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> c) {
        WorldGenLevel l = c.level();
        BlockPos o = c.origin();
        var r = c.random();
        for (int x = -2; x <= 2; x += 2)
            for (int z = -2; z <= 2; z += 2) {
                BlockPos g = o.offset(x, -1, z);
                if (!l.getBlockState(g).isFaceSturdy(l, g, Direction.UP)) return false;
            }
        int kind = r.nextInt(4);
        if (kind < 2) { // shelter
            for (int x = -2; x <= 2; x++)
                for (int z = -2; z <= 2; z++) {
                    l.setBlock(o.offset(x, -1, z), Blocks.SPRUCE_PLANKS.defaultBlockState(), 2);
                    for (int y = 0; y < 4; y++) {
                        boolean wall = Math.abs(x) == 2 || Math.abs(z) == 2;
                        boolean door = x == 0 && z == 2 && y < 2;
                        boolean solid = y == 3 ? r.nextInt(6) > 0 : wall && !door && r.nextInt(12) > 0;
                        l.setBlock(o.offset(x, y, z),
                                solid ? Blocks.SPRUCE_PLANKS.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            BlockPos chest = o.offset(-1, 0, -1);
            l.setBlock(chest, Blocks.CHEST.defaultBlockState(), 2);
            RandomizableContainerBlockEntity.setLootTable(l, r, chest,
                    new ResourceLocation(TheUnseen.ID, "chests/relic"));
            l.setBlock(o.offset(1, 0, -1), Blocks.COBWEB.defaultBlockState(), 2);
            l.setBlock(o, TheUnseen.SYMBOL.get().defaultBlockState(), 2);
        } else if (kind == 2) { // symbol circle
            for (int[] p : new int[][]{{2, 0}, {-2, 0}, {0, 2}, {0, -2}, {1, 1}, {-1, -1}, {1, -1}, {-1, 1}})
                if (l.getBlockState(o.offset(p[0], 0, p[1])).canBeReplaced())
                    l.setBlock(o.offset(p[0], 0, p[1]), TheUnseen.SYMBOL.get().defaultBlockState(), 2);
        } else { // unexplained pillar
            for (int y = 0; y < 5; y++)
                l.setBlock(o.above(y), Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 2);
            l.setBlock(o.above(5), Blocks.SOUL_LANTERN.defaultBlockState(), 2);
        }
        return true;
    }
}
