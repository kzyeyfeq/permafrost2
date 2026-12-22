package com.permafrost.block;

import com.permafrost.item.KnifeItem;
import com.permafrost.item.SharpenedShardItem;
import com.permafrost.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Туша животного: разделывается ножом (или заострённым осколком) за три удара. */
public class CarcassBlock extends Block {

    public enum Animal implements StringRepresentable {
        SHEEP("sheep"), RABBIT("rabbit"), WOLF("wolf"), BEAR("bear");

        private final String name;

        Animal(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public static final EnumProperty<Animal> ANIMAL = EnumProperty.create("animal", Animal.class);
    public static final IntegerProperty CUTS = IntegerProperty.create("cuts", 0, 2);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape SHAPE = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 8.0D, 15.0D);

    public CarcassBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(ANIMAL, Animal.SHEEP).setValue(CUTS, 0).setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ANIMAL, CUTS, FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (!state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (!(held.getItem() instanceof KnifeItem) && !(held.getItem() instanceof SharpenedShardItem)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) return InteractionResult.SUCCESS;

        level.playSound(null, pos, SoundEvents.SLIME_BLOCK_BREAK, SoundSource.BLOCKS, 0.7F, 0.8F);
        int cuts = state.getValue(CUTS);
        if (cuts < 2) {
            level.setBlock(pos, state.setValue(CUTS, cuts + 1), 3);
        } else {
            butcher(level, pos, state.getValue(ANIMAL));
            level.removeBlock(pos, false);
        }
        held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        return InteractionResult.CONSUME;
    }

    private static void butcher(Level level, BlockPos pos, Animal animal) {
        RandomSource r = level.random;
        switch (animal) {
            case SHEEP -> {
                drop(level, pos, ModItems.FROZEN_MEAT.get(), 2 + r.nextInt(2));
                drop(level, pos, ModItems.SHEEP_HIDE.get(), 1);
                drop(level, pos, Items.WHITE_WOOL, 1);
                drop(level, pos, Items.BONE, 1 + r.nextInt(2));
                drop(level, pos, ModItems.FAT.get(), r.nextInt(2));
            }
            case RABBIT -> {
                drop(level, pos, ModItems.FROZEN_MEAT.get(), 1);
                drop(level, pos, Items.RABBIT_HIDE, 1);
                drop(level, pos, Items.BONE, r.nextInt(2));
            }
            case WOLF -> {
                drop(level, pos, ModItems.FROZEN_MEAT.get(), 1 + r.nextInt(2));
                drop(level, pos, ModItems.WOLF_HIDE.get(), 1);
                drop(level, pos, Items.BONE, 1 + r.nextInt(3));
            }
            case BEAR -> {
                drop(level, pos, ModItems.FROZEN_MEAT.get(), 4 + r.nextInt(3));
                drop(level, pos, ModItems.BEAR_HIDE.get(), 1 + r.nextInt(2));
                drop(level, pos, Items.BONE, 2 + r.nextInt(2));
                drop(level, pos, ModItems.FAT.get(), 2 + r.nextInt(3));
            }
        }
    }

    private static void drop(Level level, BlockPos pos, Item item, int count) {
        if (count > 0) {
            Block.popResource(level, pos, new ItemStack(item, count));
        }
    }
}
