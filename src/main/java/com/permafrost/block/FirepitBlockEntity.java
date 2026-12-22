package com.permafrost.block;

import com.permafrost.config.PermafrostConfig;
import com.permafrost.registry.ModBlockEntities;
import com.permafrost.warmth.WarmthProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import java.util.Optional;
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

    private final NonNullList<ItemStack> items;
    private final int[] cookingProgress;
    private final int[] cookingTime;
    private int burnTicks;
    private int meltSeconds;
    private int secondTimer;

    public FirepitBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FIREPIT.get(), pos, state);
        // костёр жарит 4 предмета, каменный очаг 8 (4 по углам и 4 посередине сторон)
        int slots = state.getBlock() instanceof FirepitBlock block && block.getTier() == FirepitBlock.Tier.HEARTH ? 8 : 4;
        items = NonNullList.withSize(slots, ItemStack.EMPTY);
        cookingProgress = new int[slots];
        cookingTime = new int[slots];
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

    public NonNullList<ItemStack> getItems() {
        return items;
    }

    /** Рецепт жарки для предмета, если есть свободная ячейка (как у ванильного костра). */
    public Optional<CampfireCookingRecipe> getCookableRecipe(ItemStack stack) {
        if (level == null || stack.isEmpty()) return Optional.empty();
        boolean hasFree = false;
        for (ItemStack item : items) {
            if (item.isEmpty()) {
                hasFree = true;
                break;
            }
        }
        if (!hasFree) return Optional.empty();
        return level.getRecipeManager().getRecipeFor(RecipeType.CAMPFIRE_COOKING, new SimpleContainer(stack), level);
    }

    /** Кладёт один предмет жариться. */
    public boolean placeFood(ItemStack stack, int cookTime) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).isEmpty()) {
                cookingTime[i] = cookTime;
                cookingProgress[i] = 0;
                items.set(i, stack.split(1));
                markUpdated();
                return true;
            }
        }
        return false;
    }

    private void markUpdated() {
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    private void cookTick(Level level, BlockPos pos, BlockState state) {
        boolean any = false;
        for (int i = 0; i < items.size(); i++) {
            ItemStack stack = items.get(i);
            if (stack.isEmpty()) continue;
            any = true;
            cookingProgress[i]++;
            if (cookingProgress[i] >= cookingTime[i]) {
                SimpleContainer container = new SimpleContainer(stack);
                ItemStack result = level.getRecipeManager()
                        .getRecipeFor(RecipeType.CAMPFIRE_COOKING, container, level)
                        .map(recipe -> recipe.assemble(container))
                        .orElse(stack);
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), result);
                items.set(i, ItemStack.EMPTY);
                level.sendBlockUpdated(pos, state, state, 3);
            }
        }
        if (any) setChanged();
    }

    private void cooldownTick(Level level, BlockPos pos, BlockState state) {
        boolean any = false;
        for (int i = 0; i < items.size(); i++) {
            if (cookingProgress[i] > 0) {
                any = true;
                cookingProgress[i] = Math.max(0, cookingProgress[i] - 2);
            }
        }
        if (any) setChanged();
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        ContainerHelper.saveAllItems(tag, items, true);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    private FirepitBlock.Tier tier() {
        return getBlockState().getBlock() instanceof FirepitBlock block ? block.getTier() : FirepitBlock.Tier.CAMPFIRE;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Burn", burnTicks);
        ContainerHelper.saveAllItems(tag, items, true);
        tag.putIntArray("CookingTimes", cookingProgress);
        tag.putIntArray("CookingTotalTimes", cookingTime);
        tag.putInt("Melt", meltSeconds);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        burnTicks = tag.getInt("Burn");
        items.clear();
        ContainerHelper.loadAllItems(tag, items);
        if (tag.contains("CookingTimes", 11)) {
            int[] progress = tag.getIntArray("CookingTimes");
            System.arraycopy(progress, 0, cookingProgress, 0, Math.min(cookingProgress.length, progress.length));
        }
        if (tag.contains("CookingTotalTimes", 11)) {
            int[] total = tag.getIntArray("CookingTotalTimes");
            System.arraycopy(total, 0, cookingTime, 0, Math.min(cookingTime.length, total.length));
        }
        meltSeconds = tag.getInt("Melt");
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FirepitBlockEntity be) {
        boolean lit = state.getValue(CampfireBlock.LIT);
        if (lit) {
            be.cookTick(level, pos, state);
        } else {
            be.cooldownTick(level, pos, state);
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
