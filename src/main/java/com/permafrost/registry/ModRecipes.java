package com.permafrost.registry;

import com.permafrost.Permafrost;
import com.permafrost.recipe.RepairRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleRecipeSerializer;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, Permafrost.MODID);

    public static final RegistryObject<RecipeSerializer<RepairRecipe>> REPAIR_SERIALIZER =
            SERIALIZERS.register("repair_tools", () -> new SimpleRecipeSerializer<>(RepairRecipe::new));

    private ModRecipes() {}
}
