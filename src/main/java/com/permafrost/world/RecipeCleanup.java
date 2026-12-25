package com.permafrost.world;

import com.permafrost.Permafrost;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/**
 * Убирает рецепты ванильных каменных инструментов (прочность 131), чтобы крафтились только инструменты мода
 * (прочность 50). Делается кодом, чтобы не зависеть от подмены файлов рецептов.
 */
@Mod.EventBusSubscriber(modid = Permafrost.MODID)
public class RecipeCleanup {

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        strip(event.getServer());
    }

    @SubscribeEvent
    public static void onReload(OnDatapackSyncEvent event) {
        if (event.getPlayer() == null) {
            strip(event.getPlayerList().getServer());
        }
    }

    private static void strip(MinecraftServer server) {
        RecipeManager manager = server.getRecipeManager();
        List<Recipe<?>> keep = new ArrayList<>();
        boolean changed = false;
        for (Recipe<?> recipe : manager.getRecipes()) {
            if (isVanillaStoneTool(recipe.getResultItem().getItem())) {
                changed = true;
            } else {
                keep.add(recipe);
            }
        }
        if (changed) {
            manager.replaceRecipes(keep);
        }
    }

    private static boolean isVanillaStoneTool(Item item) {
        return item == Items.STONE_SWORD || item == Items.STONE_PICKAXE || item == Items.STONE_AXE
                || item == Items.STONE_SHOVEL || item == Items.STONE_HOE
                || item == Items.TORCH || item == Items.SOUL_TORCH; // ванильные факелы тоже убраны
    }
}
