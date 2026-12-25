package com.permafrost.item;

import com.permafrost.block.TorchRules;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** Факел в руке горит: каждую секунду тратит прочность. В инвентаре не горит. */
public class TorchItem extends StandingAndWallBlockItem {

    public TorchItem(Block standing, Block wall, Properties properties) {
        super(standing, wall, properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide || level.getGameTime() % 20L != 0L) return;
        if (!(entity instanceof Player player) || player.isCreative()) return;
        boolean inHand = selected || player.getOffhandItem() == stack;
        if (!inHand) return;
        int damage = stack.getDamageValue() + 1;
        if (damage >= TorchRules.BURN_SECONDS) {
            stack.shrink(1);
        } else {
            stack.setDamageValue(damage);
        }
    }
}
