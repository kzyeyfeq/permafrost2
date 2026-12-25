package com.permafrost.registry;

import com.permafrost.Permafrost;
import com.permafrost.recipe.AttachRecipe;
import com.permafrost.recipe.RepairRecipe;
import com.permafrost.recipe.UpgradeRecipe;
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

    public static final RegistryObject<RecipeSerializer<UpgradeRecipe>> UPGRADE_SERIALIZER =
            SERIALIZERS.register("upgrade_armor", () -> new SimpleRecipeSerializer<>(UpgradeRecipe::new));

    public static final RegistryObject<RecipeSerializer<AttachRecipe>> ATTACH_SERIALIZER =
            SERIALIZERS.register("attach_gear", () -> new SimpleRecipeSerializer<>(AttachRecipe::new));

    private ModRecipes() {}
}
