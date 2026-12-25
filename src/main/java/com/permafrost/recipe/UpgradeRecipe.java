package com.permafrost.recipe;

import com.permafrost.item.ColdArmorMaterial;
import com.permafrost.registry.ModItems;
import com.permafrost.registry.ModRecipes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/** Улучшение комплекта: вещь + шкура следующего тира + костяная игла. Овчина → волк → медведь. */
public class UpgradeRecipe extends CustomRecipe {

    public UpgradeRecipe(ResourceLocation id) {
        super(id);
    }

    private static ItemStack result(CraftingContainer container) {
        ItemStack armor = ItemStack.EMPTY;
        ItemStack hide = ItemStack.EMPTY;
        int needles = 0;
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (stack.isEmpty()) continue;
            if (stack.is(ModItems.BONE_NEEDLE.get())) {
                needles++;
            } else if (stack.getItem() instanceof ArmorItem && armor.isEmpty()) {
                armor = stack;
            } else if (hide.isEmpty()) {
                hide = stack;
            } else {
                return ItemStack.EMPTY;
            }
        }
        if (needles != 1 || armor.isEmpty() || hide.isEmpty()) return ItemStack.EMPTY;

        ArmorItem item = (ArmorItem) armor.getItem();
        ColdArmorMaterial next = null;
        if (item.getMaterial() == ColdArmorMaterial.SHEEP && hide.is(ModItems.WOLF_HIDE.get())) next = ColdArmorMaterial.WOLF;
        if (item.getMaterial() == ColdArmorMaterial.WOLF && hide.is(ModItems.BEAR_HIDE.get())) next = ColdArmorMaterial.BEAR;
        if (next == null) return ItemStack.EMPTY;

        ItemStack upgraded = new ItemStack(ModItems.armor(next, item.getSlot()));
        CompoundTag tag = armor.getTag();
        if (tag != null) {
            CompoundTag copy = tag.copy();
            copy.remove("Damage"); // новая вещь целая, улучшения (снегоступы, визор) сохраняются
            upgraded.setTag(copy);
        }
        return upgraded;
    }

    @Override
    public boolean matches(CraftingContainer container, Level level) {
        return !result(container).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingContainer container) {
        return result(container);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 3;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.UPGRADE_SERIALIZER.get();
    }
}
