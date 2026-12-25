package com.permafrost.world;

import com.permafrost.Permafrost;
import com.permafrost.block.FirepitBlock;
import com.permafrost.registry.ModItems;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Shift + ПКМ палкой по горящему костру: палка превращается в факел. */
@Mod.EventBusSubscriber(modid = Permafrost.MODID)
public class TorchHandlers {

    @SubscribeEvent
    public static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        ItemStack held = event.getItemStack();
        if (!player.isShiftKeyDown() || !held.is(Items.STICK)) return;
        Level level = player.level;
        BlockState state = level.getBlockState(event.getPos());
        if (!(state.getBlock() instanceof FirepitBlock) || !state.getValue(CampfireBlock.LIT)) return;

        if (!level.isClientSide) {
            if (!player.getAbilities().instabuild) held.shrink(1);
            ItemStack torch = new ItemStack(ModItems.TORCH.get());
            if (!player.getInventory().add(torch)) player.drop(torch, false);
            level.playSound(null, event.getPos(), SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 0.6F, 1.2F);
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
    }
}
