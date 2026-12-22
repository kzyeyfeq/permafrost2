package com.permafrost.block;

import com.permafrost.config.PermafrostConfig;
import com.permafrost.registry.ModBlockEntities;
import com.permafrost.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Сито: блок снега медленно просеивается (кожаное 20 с, железное 10 с), затем лут лежит внизу под полотном
 * и забирается ПКМ. Запас прочности сита считается в просеянных блоках.
 */
public class SieveBlockEntity extends BlockEntity {
    public static final int SLOTS = 6;

    private final NonNullList<ItemStack> outputs = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
    private int remaining = -1;
    private long startTime = -1L;
    private int duration;

    public SieveBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SIEVE.get(), pos, state);
    }

    public NonNullList<ItemStack> getOutputs() {
        return outputs;
    }

    public boolean isSifting() {
        return startTime >= 0L;
    }

    public long getStartTime() {
        return startTime;
    }

    public int getDuration() {
        return duration;
    }

    public boolean hasOutputs() {
        for (ItemStack stack : outputs) {
            if (!stack.isEmpty()) return true;
        }
        return false;
    }

    /** Кладёт блок снега просеиваться. */
    public void start(ServerLevel level, SieveBlock.Kind kind) {
        int seconds = kind == SieveBlock.Kind.LEATHER
                ? PermafrostConfig.SIEVE_LEATHER_SECONDS.get() : PermafrostConfig.SIEVE_IRON_SECONDS.get();
        duration = seconds * 20;
        startTime = level.getGameTime();
        markUpdated();
        level.playSound(null, worldPosition, SoundEvents.SNOW_PLACE, SoundSource.BLOCKS, 0.8F, 1.0F);
    }

    /** Игрок забирает всё, что просеялось. */
    public void collect(Player player) {
        for (int i = 0; i < outputs.size(); i++) {
            ItemStack stack = outputs.get(i);
            if (stack.isEmpty()) continue;
            if (!player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
            outputs.set(i, ItemStack.EMPTY);
        }
        markUpdated();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SieveBlockEntity be) {
        if (be.startTime < 0L || !(level instanceof ServerLevel serverLevel)) return;
        long now = level.getGameTime();
        if (now % 8L == 0L) {
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                    pos.getX() + 0.5D, pos.getY() + 0.35D, pos.getZ() + 0.5D, 3, 0.2D, 0.05D, 0.2D, 0.01D);
        }
        if (now >= be.startTime + be.duration) {
            be.finish(serverLevel, pos, state);
        }
    }

    private void finish(ServerLevel level, BlockPos pos, BlockState state) {
        SieveBlock.Kind kind = state.getBlock() instanceof SieveBlock sieve ? sieve.getKind() : SieveBlock.Kind.LEATHER;
        startTime = -1L;
        duration = 0;
        if (remaining < 0) {
            int min = kind == SieveBlock.Kind.LEATHER ? PermafrostConfig.SIEVE_LEATHER_MIN.get() : PermafrostConfig.SIEVE_IRON_MIN.get();
            int max = kind == SieveBlock.Kind.LEATHER ? PermafrostConfig.SIEVE_LEATHER_MAX.get() : PermafrostConfig.SIEVE_IRON_MAX.get();
            max = Math.max(min, max);
            remaining = min + level.random.nextInt(max - min + 1);
        }
        double bonus = kind == SieveBlock.Kind.IRON ? PermafrostConfig.SIEVE_IRON_BONUS.get() : 0.0D;

        // из сита падают мёрзлые версии предметов
        roll(level, ModItems.FROZEN_CLOD.get(), PermafrostConfig.SIEVE_CHANCE_DIRT.get() + bonus);
        roll(level, ModItems.FROZEN_SAND_PINCH.get(), PermafrostConfig.SIEVE_CHANCE_SAND.get() + bonus);
        roll(level, ModItems.FROZEN_PEBBLES.get(), PermafrostConfig.SIEVE_CHANCE_PEBBLE.get() + bonus);
        roll(level, ModItems.FROZEN_FLINT.get(), PermafrostConfig.SIEVE_CHANCE_FLINT.get() + bonus);
        roll(level, ModItems.ICE_SHARD.get(), PermafrostConfig.SIEVE_CHANCE_SHARD.get() + bonus);
        if (kind == SieveBlock.Kind.IRON) {
            roll(level, ModItems.PINE_CONE.get(), PermafrostConfig.SIEVE_CHANCE_PINE_CONE.get());
        }

        level.playSound(null, pos, SoundEvents.GRAVEL_BREAK, SoundSource.BLOCKS, 0.7F, 1.2F);
        remaining--;
        markUpdated();
        if (remaining <= 0) {
            level.destroyBlock(pos, false); // содержимое выпадет само
        }
    }

    private void roll(ServerLevel level, Item item, double chance) {
        if (level.random.nextDouble() >= chance) return;
        for (int i = 0; i < outputs.size(); i++) {
            if (outputs.get(i).isEmpty()) {
                outputs.set(i, new ItemStack(item));
                return;
            }
        }
    }

    private void markUpdated() {
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Remaining", remaining);
        tag.putLong("StartTime", startTime);
        tag.putInt("Duration", duration);
        ContainerHelper.saveAllItems(tag, outputs, true);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        remaining = tag.contains("Remaining") ? tag.getInt("Remaining") : -1;
        startTime = tag.contains("StartTime") ? tag.getLong("StartTime") : -1L;
        duration = tag.getInt("Duration");
        outputs.clear();
        ContainerHelper.loadAllItems(tag, outputs);
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        tag.putLong("StartTime", startTime);
        tag.putInt("Duration", duration);
        ContainerHelper.saveAllItems(tag, outputs, true);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
