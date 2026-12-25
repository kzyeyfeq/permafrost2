package com.permafrost.recipe;

import com.permafrost.item.GearTags;
import com.permafrost.registry.ModItems;
import com.permafrost.registry.ModRecipes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * Дополнения с костяной иглой: обувь + кремень или железо = снегоступы;
 * шапка или шлем + стекло (или мёрзлое стекло) = визор.
 */
public class AttachRecipe extends CustomRecipe {

    public AttachRecipe(ResourceLocation id) {
        super(id);
    }

    private static ItemStack result(CraftingContainer container) {
        ItemStack armor = ItemStack.EMPTY;
        ItemStack part = ItemStack.EMPTY;
        int needles = 0;
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (stack.isEmpty()) continue;
            if (stack.is(ModItems.BONE_NEEDLE.get())) {
                needles++;
            } else if (stack.getItem() instanceof ArmorItem && armor.isEmpty()) {
                armor = stack;
            } else if (part.isEmpty()) {
                part = stack;
            } else {
                return ItemStack.EMPTY;
            }
        }
        if (needles != 1 || armor.isEmpty() || part.isEmpty()) return ItemStack.EMPTY;

        EquipmentSlot slot = ((ArmorItem) armor.getItem()).getSlot();
        ItemStack out = armor.copy();
        out.setCount(1);
        if (slot == EquipmentSlot.FEET && (part.is(Items.FLINT) || part.is(Items.IRON_INGOT))
                && !GearTags.hasSnowshoes(armor)) {
            GearTags.addSnowshoes(out);
            return out;
        }
        if (slot == EquipmentSlot.HEAD) {
            int level = part.is(ModItems.FROST_GLASS.get()) ? 2 : (part.is(Items.GLASS) ? 1 : 0);
            if (level > GearTags.visorLevel(armor)) {
                GearTags.setVisor(out, level);
                return out;
            }
        }
        return ItemStack.EMPTY;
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
        return ModRecipes.ATTACH_SERIALIZER.get();
    }
}
