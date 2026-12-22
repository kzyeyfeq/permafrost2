package com.permafrost.block;

import com.permafrost.config.PermafrostConfig;
import com.permafrost.registry.ModBlockEntities;
import com.permafrost.warmth.WarmthProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Запас топлива, горение, обогрев игроков и оттаивание предметов. */
public class FirepitBlockEntity extends BlockEntity {
    private static final String THAW_TAG = "permafrost_thaw";

    private int burnTicks;
    private int meltSeconds;
    private int secondTimer;

    public FirepitBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FIREPIT.get(), pos, state);
    }

    public boolean hasFuel() {
        return burnTicks > 0;
    }

    /** Добавляет топливо. false, если запас уже полный. */
    public boolean addFuel(int seconds) {
        FirepitBlock.Tier tier = tier();
        int max = tier.maxBurnSeconds() * 20;
        if (burnTicks >= max) return false;
        int add = (int) Math.round(seconds * 20.0D * tier.fuelMultiplier());
        burnTicks = Math.min(max, burnTicks + add);
        setChanged();
        return true;
    }

    private FirepitBlock.Tier tier() {
        return getBlockState().getBlock() instanceof FirepitBlock block ? block.getTier() : FirepitBlock.Tier.CAMPFIRE;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Burn", burnTicks);
        tag.putInt("Melt", meltSeconds);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        burnTicks = tag.getInt("Burn");
        meltSeconds = tag.getInt("Melt");
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FirepitBlockEntity be) {
        if (!state.getValue(CampfireBlock.LIT)) {
            be.secondTimer = 0;
            return;
        }
        if (be.burnTicks <= 0) {
            extinguish(level, pos, state, false);
            return;
        }
        be.burnTicks--;
        be.secondTimer++;
        if (be.secondTimer < 20) return;
        be.secondTimer = 0;
        be.setChanged();

        FirepitBlock.Tier tier = be.tier();
        boolean exposed = level.isRaining() && level.canSeeSky(pos.above());
        if (exposed && !tier.windproof()
                && level.random.nextDouble() < PermafrostConfig.BLIZZARD_EXTINGUISH_CHANCE.get()) {
            extinguish(level, pos, state, true);
            return;
        }
        be.meltIce(level, pos, state);
        be.warmPlayers(level, pos, tier, exposed);
        be.thawItems(level, pos);
    }

    private static void extinguish(Level level, BlockPos pos, BlockState state, boolean withEffects) {
        level.setBlock(pos, state.setValue(CampfireBlock.LIT, false), 3);
        if (withEffects) {
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.8F, 1.0F);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE,
                        pos.getX() + 0.5D, pos.getY() + 0.6D, pos.getZ() + 0.5D, 8, 0.2D, 0.1D, 0.2D, 0.02D);
            }
        }
    }

    /** Лёд в ведре над огнём тает и становится водой. */
    private void meltIce(Level level, BlockPos pos, BlockState state) {
        if (state.getValue(FirepitBlock.BUCKET) != FirepitBlock.BucketState.ICE) {
            meltSeconds = 0;
            return;
        }
        meltSeconds++;
        if (meltSeconds >= PermafrostConfig.BUCKET_MELT_SECONDS.get()) {
            meltSeconds = 0;
            level.setBlock(pos, state.setValue(FirepitBlock.BUCKET, FirepitBlock.BucketState.WATER), 3);
            level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.6F, 1.2F);
        }
    }

    private void warmPlayers(Level level, BlockPos pos, FirepitBlock.Tier tier, boolean exposed) {
        int radius = tier.radius(exposed);
        float heat = (float) tier.heat();
        double r2 = (double) radius * radius;
        AABB box = new AABB(pos).inflate(radius);
        for (ServerPlayer sp : level.getEntitiesOfClass(ServerPlayer.class, box)) {
            if (sp.isSpectator() || sp.isCreative()) continue;
            if (sp.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) > r2) continue;
            sp.getCapability(WarmthProvider.WARMTH).ifPresent(w -> w.addHeat(heat));
        }
    }

    private void thawItems(Level level, BlockPos pos) {
        double r = PermafrostConfig.THAW_RADIUS.get();
        int needed = PermafrostConfig.THAW_SECONDS.get();
        AABB box = new AABB(pos).inflate(r, 1.5D, r);
        for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, box)) {
            ThawRecipes.Entry entry = ThawRecipes.find(entity.getItem());
            if (entry == null) continue;

            CompoundTag data = entity.getPersistentData();
            int t = data.getInt(THAW_TAG) + 1;
            if (t < needed) {
                data.putInt(THAW_TAG, t);
                continue;
            }
            data.putInt(THAW_TAG, 0);

            ItemStack stack = entity.getItem();
            int batches = stack.getCount() / entry.inCount();
            if (batches <= 0) continue;

            ItemStack rest = stack.copy();
            rest.shrink(batches * entry.inCount());
            if (rest.isEmpty()) {
                entity.discard();
            } else {
                entity.setItem(rest);
            }
            ItemEntity result = new ItemEntity(level, entity.getX(), entity.getY(), entity.getZ(),
                    new ItemStack(entry.output().get(), batches * entry.outCount()));
            result.setDeltaMovement(0.0D, 0.1D, 0.0D);
            level.addFreshEntity(result);
        }
    }
}
