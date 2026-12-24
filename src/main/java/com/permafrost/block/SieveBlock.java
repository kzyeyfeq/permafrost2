package com.permafrost.block;

import com.permafrost.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Сито: ПКМ блоком снега запускает просеивание, ПКМ пустой рукой забирает то, что просеялось. */
public class SieveBlock extends BaseEntityBlock {
    public enum Kind { LEATHER, IRON }

    private static final VoxelShape SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 12.0D, 16.0D);

    private final Kind kind;

    public SieveBlock(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    public Kind getKind() {
        return kind;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SieveBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.SIEVE.get(), SieveBlockEntity::serverTick);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof SieveBlockEntity sieve)) return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand);

        if (held.is(Items.SNOW_BLOCK) || held.is(Items.DIRT)) {
            if (sieve.isSifting() || sieve.hasOutputs()) return InteractionResult.PASS;
            if (level.isClientSide) return InteractionResult.SUCCESS;
            if (!(level instanceof ServerLevel serverLevel)) return InteractionResult.PASS;
            Item item = held.getItem();
            if (!player.getAbilities().instabuild) held.shrink(1);
            sieve.start(serverLevel, kind, item);
            return InteractionResult.CONSUME;
        }
        if (held.isEmpty() && hand == InteractionHand.MAIN_HAND && sieve.hasOutputs()) {
            if (!level.isClientSide) sieve.collect(player);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    /** При разборе сита просеянное и недопросеянный снег выпадают. */
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof SieveBlockEntity sieve) {
                Containers.dropContents(level, pos, sieve.getOutputs());
                if (sieve.isSifting()) {
                    Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), sieve.getInput().copy());
                }
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }
}
