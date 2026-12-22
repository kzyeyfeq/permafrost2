package com.permafrost.block;

import com.permafrost.config.PermafrostConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.List;

/**
 * Росток ёлки (из шишки). Растёт на обычной земле (не на мёрзлой), через случайные тики превращается
 * в мини-ёлку: 2 бревна (иногда 3), 1 листва сверху и 4 вокруг верхнего бревна.
 */
public class ConiferSaplingBlock extends BushBlock {
    private static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 12.0D, 14.0D);

    public ConiferSaplingBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getMaxLocalRawBrightness(pos.above()) >= 9
                && random.nextInt(PermafrostConfig.SAPLING_GROW_ONE_IN.get()) == 0) {
            grow(level, pos, random);
        }
    }

    private void grow(ServerLevel level, BlockPos pos, RandomSource random) {
        int height = random.nextFloat() < 0.2F ? 3 : 2;
        BlockPos topLog = pos.above(height - 1);

        List<BlockPos> leafPositions = new ArrayList<>();
        leafPositions.add(topLog.above());
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            leafPositions.add(topLog.relative(dir));
        }
        for (int i = 1; i < height; i++) {
            if (!canReplace(level, pos.above(i))) return;
        }
        for (BlockPos p : leafPositions) {
            if (!canReplace(level, p)) return;
        }

        BlockState log = Blocks.SPRUCE_LOG.defaultBlockState();
        BlockState leaves = Blocks.SPRUCE_LEAVES.defaultBlockState()
                .setValue(LeavesBlock.DISTANCE, 1)
                .setValue(LeavesBlock.PERSISTENT, false);
        for (int i = 0; i < height; i++) {
            level.setBlock(pos.above(i), log, 3);
        }
        for (BlockPos p : leafPositions) {
            level.setBlock(p, leaves, 3);
        }
    }

    private static boolean canReplace(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isAir() || state.getMaterial().isReplaceable();
    }
}
