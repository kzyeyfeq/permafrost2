package com.permafrost.recipe;

import com.permafrost.config.PermafrostConfig;
import com.permafrost.registry.ModRecipes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * Ремонт материалом прямо в верстаке: инструмент и подходящий материал (булыжник, железо, кремень...).
 * Каждая единица материала восстанавливает процент от максимальной прочности, излишек сгорает.
 */
public class RepairRecipe extends CustomRecipe {

    public RepairRecipe(ResourceLocation id) {
        super(id);
    }

    private static ItemStack findTool(CraftingContainer container, List<ItemStack> materials) {
        ItemStack tool = ItemStack.EMPTY;
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (stack.isEmpty()) continue;
            if (stack.isDamageableItem()) {
                if (!tool.isEmpty()) return ItemStack.EMPTY;
                tool = stack;
            } else {
                materials.add(stack);
            }
        }
        return tool;
    }

    @Override
    public boolean matches(CraftingContainer container, Level level) {
        List<ItemStack> materials = new ArrayList<>();
        ItemStack tool = findTool(container, materials);
        if (tool.isEmpty() || tool.getDamageValue() <= 0 || materials.isEmpty()) return false;
        for (ItemStack material : materials) {
            if (!tool.getItem().isValidRepairItem(tool, material)) return false;
        }
        return true;
    }

    @Override
    public ItemStack assemble(CraftingContainer container) {
        List<ItemStack> materials = new ArrayList<>();
        ItemStack tool = findTool(container, materials);
        if (tool.isEmpty()) return ItemStack.EMPTY;
        int perUnit = Math.max(1, (int) Math.ceil(tool.getMaxDamage() * PermafrostConfig.REPAIR_PERCENT.get() / 100.0D));
        int restore = perUnit * materials.size();
        ItemStack result = tool.copy();
        result.setCount(1);
        result.setDamageValue(Math.max(0, tool.getDamageValue() - restore));
        return result;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.REPAIR_SERIALIZER.get();
    }
}
