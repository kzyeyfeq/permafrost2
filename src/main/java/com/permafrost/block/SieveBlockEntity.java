package com.permafrost.block;

import com.permafrost.config.PermafrostConfig;
import com.permafrost.registry.ModBlockEntities;
import com.permafrost.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Запас прочности сита (в блоках снега). Число выбирается случайно при первом использовании. */
public class SieveBlockEntity extends BlockEntity {
    private int remaining = -1;

    public SieveBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SIEVE.get(), pos, state);
    }

    public void sift(ServerLevel level, BlockPos pos, SieveBlock.Kind kind) {
        if (remaining < 0) {
            int min = kind == SieveBlock.Kind.LEATHER ? PermafrostConfig.SIEVE_LEATHER_MIN.get() : PermafrostConfig.SIEVE_IRON_MIN.get();
            int max = kind == SieveBlock.Kind.LEATHER ? PermafrostConfig.SIEVE_LEATHER_MAX.get() : PermafrostConfig.SIEVE_IRON_MAX.get();
            max = Math.max(min, max);
            remaining = min + level.random.nextInt(max - min + 1);
        }
        double bonus = kind == SieveBlock.Kind.IRON ? PermafrostConfig.SIEVE_IRON_BONUS.get() : 0.0D;

        roll(level, pos, ModItems.DIRT_CLOD.get(), PermafrostConfig.SIEVE_CHANCE_DIRT.get() + bonus);
        roll(level, pos, Items.SAND, PermafrostConfig.SIEVE_CHANCE_SAND.get() + bonus);
        roll(level, pos, ModItems.PEBBLE.get(), PermafrostConfig.SIEVE_CHANCE_PEBBLE.get() + bonus);
        roll(level, pos, Items.FLINT, PermafrostConfig.SIEVE_CHANCE_FLINT.get() + bonus);
        roll(level, pos, ModItems.ICE_SHARD.get(), PermafrostConfig.SIEVE_CHANCE_SHARD.get() + bonus);
        if (kind == SieveBlock.Kind.IRON) {
            roll(level, pos, ModItems.PINE_CONE.get(), PermafrostConfig.SIEVE_CHANCE_PINE_CONE.get());
        }

        level.playSound(null, pos, SoundEvents.GRAVEL_BREAK, SoundSource.BLOCKS, 0.7F, 1.2F);
        remaining--;
        setChanged();
        if (remaining <= 0) {
            level.destroyBlock(pos, false);
        }
    }

    private static void roll(ServerLevel level, BlockPos pos, Item item, double chance) {
        if (level.random.nextDouble() < chance) {
            Block.popResource(level, pos.above(), new ItemStack(item));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Remaining", remaining);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        remaining = tag.contains("Remaining") ? tag.getInt("Remaining") : -1;
    }
}
