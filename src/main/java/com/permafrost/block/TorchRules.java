package com.permafrost.block;

import com.permafrost.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.Collections;
import java.util.List;

/** Общие правила напольного и настенного факела. Прочность предмета = секунды горения. */
public final class TorchRules {
    /** 5 минут горения. Задано в коде, потому что это ещё и прочность предмета. */
    public static final int BURN_SECONDS = 300;

    /** При постановке переносим остаток горения из предмета в блок. */
    public static void onPlaced(Level level, BlockPos pos, ItemStack stack) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof TorchBlockEntity torch) {
            torch.setRemaining(Math.max(1, BURN_SECONDS - stack.getDamageValue()));
        }
    }

    /** Сломанный факел выпадает с тем остатком, что был. */
    public static List<ItemStack> drops(LootContext.Builder builder) {
        BlockEntity be = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (!(be instanceof TorchBlockEntity torch) || torch.getRemaining() <= 0) {
            return Collections.emptyList();
        }
        ItemStack stack = new ItemStack(ModItems.TORCH.get());
        stack.setDamageValue(Math.max(0, BURN_SECONDS - torch.getRemaining()));
        return Collections.singletonList(stack);
    }

    private TorchRules() {}
}
