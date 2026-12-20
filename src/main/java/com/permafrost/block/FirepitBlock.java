package com.permafrost.block;

import com.permafrost.config.PermafrostConfig;
import com.permafrost.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Костёр (тир 1) и каменный очаг (тир 2). За основу взят ванильный CampfireBlock:
 * модель, дым, огонь, урон от огня и розжиг кремнём работают как в ванили.
 * Отличия: горит ограниченное время, топливо только палки и уголь, греет игроков, оттаивает предметы.
 */
public class FirepitBlock extends CampfireBlock {

    public enum Tier {
        CAMPFIRE, HEARTH;

        public double heat() {
            return this == CAMPFIRE ? PermafrostConfig.CAMPFIRE_HEAT.get() : PermafrostConfig.HEARTH_HEAT.get();
        }

        public int radius(boolean exposedToBlizzard) {
            if (this == CAMPFIRE) {
                return exposedToBlizzard ? PermafrostConfig.CAMPFIRE_BLIZZARD_RADIUS.get() : PermafrostConfig.CAMPFIRE_RADIUS.get();
            }
            return exposedToBlizzard ? PermafrostConfig.HEARTH_BLIZZARD_RADIUS.get() : PermafrostConfig.HEARTH_RADIUS.get();
        }

        public int maxBurnSeconds() {
            return this == CAMPFIRE ? PermafrostConfig.CAMPFIRE_MAX_BURN_SECONDS.get() : PermafrostConfig.HEARTH_MAX_BURN_SECONDS.get();
        }

        public double fuelMultiplier() {
            return this == CAMPFIRE ? 1.0D : PermafrostConfig.HEARTH_FUEL_MULTIPLIER.get();
        }

        /** Очаг защищён от ветра: метель его не тушит. */
        public boolean windproof() {
            return this == HEARTH;
        }
    }

    private final Tier tier;

    public FirepitBlock(Tier tier, Properties properties) {
        super(true, 1, properties);
        this.tier = tier;
    }

    public Tier getTier() {
        return tier;
    }

    public static int lightLevel(BlockState state) {
        return state.getValue(BlockStateProperties.LIT) ? 15 : 0;
    }

    /** Поставленный костёр не горит: его нужно разжечь. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state == null ? null : state.setValue(LIT, false);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FirepitBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.FIREPIT.get(), FirepitBlockEntity::serverTick);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof FirepitBlockEntity fire)) return InteractionResult.PASS;

        if (FuelHelper.isWholeLog(held)) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("msg.permafrost.no_logs"), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        int seconds = FuelHelper.burnSeconds(held);
        if (seconds > 0) {
            if (level.isClientSide) return InteractionResult.SUCCESS;
            if (fire.addFuel(seconds)) {
                if (!player.getAbilities().instabuild) held.shrink(1);
                level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.8F, 1.0F);
            } else {
                player.displayClientMessage(Component.translatable("msg.permafrost.fuel_full"), true);
            }
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    /** Разжечь костёр (огниво трением). Нужно топливо внутри. */
    public boolean tryLight(Level level, BlockPos pos, BlockState state, Player player) {
        if (state.getValue(LIT) || state.getValue(WATERLOGGED)) return false;
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof FirepitBlockEntity fire) || !fire.hasFuel()) {
            if (player != null) {
                player.displayClientMessage(Component.translatable("msg.permafrost.no_fuel"), true);
            }
            return false;
        }
        level.setBlock(pos, state.setValue(LIT, true), 3);
        level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        return true;
    }
}
