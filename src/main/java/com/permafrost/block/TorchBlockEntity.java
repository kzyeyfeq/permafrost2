package com.permafrost.block;

import com.permafrost.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Поставленный факел: горит оставшиеся секунды и гаснет (исчезает). */
public class TorchBlockEntity extends BlockEntity {
    private int remaining = TorchRules.BURN_SECONDS;
    private int ticks;

    public TorchBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TORCH.get(), pos, state);
    }

    public int getRemaining() {
        return remaining;
    }

    public void setRemaining(int seconds) {
        this.remaining = seconds;
        setChanged();
    }

    public void serverTick() {
        if (++ticks < 20) return;
        ticks = 0;
        remaining--;
        setChanged();
        if (remaining <= 0 && level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SMOKE, worldPosition.getX() + 0.5D, worldPosition.getY() + 0.7D,
                    worldPosition.getZ() + 0.5D, 6, 0.1D, 0.1D, 0.1D, 0.01D);
            serverLevel.playSound(null, worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.4F, 1.4F);
            serverLevel.removeBlock(worldPosition, false);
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
        if (tag.contains("Remaining")) remaining = tag.getInt("Remaining");
    }
}
