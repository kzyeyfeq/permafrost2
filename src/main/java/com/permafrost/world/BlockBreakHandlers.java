package com.permafrost.world;

import com.permafrost.Permafrost;
import com.permafrost.item.SharpenedShardItem;
import com.permafrost.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Снег даёт дроп и без лопаты, лёд не превращается в воду. */
@Mod.EventBusSubscriber(modid = Permafrost.MODID)
public class BlockBreakHandlers {

    /** Блок снега даёт дроп (снежки, иногда осколок льда) и руками тоже. Сами шансы заданы в таблице лута. */
    @SubscribeEvent
    public static void onHarvestCheck(PlayerEvent.HarvestCheck event) {
        Player player = event.getEntity();
        if (event.getTargetBlock().is(Blocks.SNOW_BLOCK)
                && WorldUtil.isPermafrostBiome(player.level, player.blockPosition())) {
            event.setCanHarvest(true);
        }
    }

    /** Лёд ломается без воды. Даёт 1-2 осколка льда (кроме кирки и лопаты, которые его крошат). */
    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        BlockState state = event.getState();
        if (!state.is(Blocks.ICE)) return;
        BlockPos pos = event.getPos();
        if (!WorldUtil.isPermafrostBiome(level, pos)) return;

        Player player = event.getPlayer();
        event.setCanceled(true);
        level.destroyBlock(pos, false, player);
        if (player.isCreative()) return;

        ItemStack held = player.getMainHandItem();
        Item tool = held.getItem();
        if (!(tool instanceof PickaxeItem) && !(tool instanceof ShovelItem)) {
            Block.popResource(level, pos, new ItemStack(ModItems.ICE_SHARD.get(), 1 + level.random.nextInt(2)));
        }
        if (tool instanceof SharpenedShardItem) {
            held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(InteractionHand.MAIN_HAND));
        }
    }
}
