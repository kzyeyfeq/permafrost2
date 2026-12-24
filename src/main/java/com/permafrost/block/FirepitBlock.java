package com.permafrost.block;

import com.permafrost.config.PermafrostConfig;
import com.permafrost.item.FlaskItem;
import com.permafrost.registry.ModBlockEntities;
import com.permafrost.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.stats.Stats;
import net.minecraft.world.Containers;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import java.util.Optional;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Костёр (тир 1) и каменный очаг (тир 2). За основу взят ванильный CampfireBlock:
 * модель, дым, огонь, урон от огня и розжиг кремнём работают как в ванили.
 * Отличия: горит ограниченное время, топливо только палки и уголь, греет игроков, оттаивает предметы,
 * на огонь можно поставить ведро, растопить в нём лёд и нагреть флягу.
 */
public class FirepitBlock extends CampfireBlock {

    /** Что стоит над огнём. */
    public enum BucketState implements StringRepresentable {
        NONE("none"), EMPTY("empty"), ICE("ice"), WATER("water"), TEA("tea");

        private final String name;

        BucketState(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public static final EnumProperty<BucketState> BUCKET = EnumProperty.create("bucket", BucketState.class);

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

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BUCKET);
    }

    /** Поставленный костёр не горит: его нужно разжечь. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state == null ? null : state.setValue(LIT, false).setValue(BUCKET, BucketState.NONE);
    }

    /** Только что поставленный костёр уже содержит топливо одной палки. */
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof FirepitBlockEntity fire && !fire.hasFuel()) {
            fire.addFuel(PermafrostConfig.STICK_BURN_SECONDS.get());
        }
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
        BucketState bucket = state.getValue(BUCKET);
        boolean client = level.isClientSide;

        // ---- ведро над огнём ----
        if (held.is(Items.BUCKET) && bucket == BucketState.NONE) {
            if (!client) {
                setBucket(level, pos, state, BucketState.EMPTY, SoundEvents.ANVIL_PLACE);
                if (!player.getAbilities().instabuild) held.shrink(1);
            }
            return InteractionResult.sidedSuccess(client);
        }
        if (held.is(Items.ICE) && bucket == BucketState.EMPTY) {
            if (!client) {
                setBucket(level, pos, state, BucketState.ICE, SoundEvents.GLASS_PLACE);
                if (!player.getAbilities().instabuild) held.shrink(1);
            }
            return InteractionResult.sidedSuccess(client);
        }
        if (held.is(ModItems.CONIFER_NEEDLES.get()) && bucket == BucketState.WATER
                && held.getCount() >= PermafrostConfig.TEA_NEEDLES.get()) {
            if (!client) {
                setBucket(level, pos, state, BucketState.TEA, SoundEvents.BREWING_STAND_BREW);
                if (!player.getAbilities().instabuild) held.shrink(PermafrostConfig.TEA_NEEDLES.get());
            }
            return InteractionResult.sidedSuccess(client);
        }
        if (held.getItem() instanceof FlaskItem flask) {
            boolean potHasDrink = bucket == BucketState.WATER || bucket == BucketState.TEA;
            if (potHasDrink && FlaskItem.getDoses(held) < FlaskItem.MAX_DOSES) {
                if (!client) {
                    flask.fill(held, true, level, bucket == BucketState.TEA);
                    setBucket(level, pos, state, BucketState.EMPTY, SoundEvents.BOTTLE_FILL);
                }
                return InteractionResult.sidedSuccess(client);
            }
            if (state.getValue(LIT) && FlaskItem.getDoses(held) > 0 && !FlaskItem.isHot(held)) {
                if (!client) {
                    flask.heat(held, level);
                    level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8F, 0.8F);
                }
                return InteractionResult.sidedSuccess(client);
            }
            return InteractionResult.PASS;
        }
        if (held.isEmpty() && hand == InteractionHand.MAIN_HAND && bucket != BucketState.NONE) {
            if (!client) {
                ItemStack give;
                BucketState next;
                if (bucket == BucketState.WATER || bucket == BucketState.TEA) {
                    give = new ItemStack(Items.WATER_BUCKET);
                    next = BucketState.NONE;
                } else if (bucket == BucketState.ICE) {
                    give = new ItemStack(Items.ICE);
                    next = BucketState.EMPTY;
                } else {
                    give = new ItemStack(Items.BUCKET);
                    next = BucketState.NONE;
                }
                setBucket(level, pos, state, next, SoundEvents.BUCKET_FILL);
                if (!player.getInventory().add(give)) {
                    player.drop(give, false);
                }
            }
            return InteractionResult.sidedSuccess(client);
        }

        // ---- топливо: только палки и уголь ----
        int seconds = FuelHelper.burnSeconds(held);
        if (seconds > 0) {
            if (client) return InteractionResult.SUCCESS;
            if (fire.addFuel(seconds)) {
                if (!player.getAbilities().instabuild) held.shrink(1);
                level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.8F, 1.0F);
            }
            return InteractionResult.CONSUME;
        }

        // ---- жарка еды, как на ванильном костре ----
        Optional<CampfireCookingRecipe> recipe = fire.getCookableRecipe(held);
        if (recipe.isPresent()) {
            if (!client && fire.placeFood(player.getAbilities().instabuild ? held.copy() : held,
                    recipe.get().getCookingTime())) {
                player.awardStat(Stats.INTERACT_WITH_CAMPFIRE);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    /** При разборе костра еда с него выпадает. */
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof FirepitBlockEntity fire) {
                Containers.dropContents(level, pos, fire.getItems());
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    private static void setBucket(Level level, BlockPos pos, BlockState state, BucketState value, SoundEvent sound) {
        level.setBlock(pos, state.setValue(BUCKET, value), 3);
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 0.8F, 1.0F);
    }

    /** Разжечь костёр (огниво трением). Нужно топливо внутри. */
    public boolean tryLight(Level level, BlockPos pos, BlockState state) {
        if (state.getValue(LIT) || state.getValue(WATERLOGGED)) return false;
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof FirepitBlockEntity fire) || !fire.hasFuel()) return false;
        level.setBlock(pos, state.setValue(LIT, true), 3);
        level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        return true;
    }
}
