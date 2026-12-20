package com.permafrost.world;

import com.permafrost.Permafrost;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public final class WorldUtil {
    /** Биом принадлежит этому моду (tundra, ice_spikes, frozen_peaks, frozen_ocean). */
    public static boolean isPermafrostBiome(Level level, BlockPos pos) {
        return level.getBiome(pos).unwrapKey()
                .map(key -> key.location().getNamespace().equals(Permafrost.MODID))
                .orElse(false);
    }

    private WorldUtil() {}
}
