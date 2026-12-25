package com.permafrost.registry;

import com.permafrost.Permafrost;
import com.permafrost.block.FirepitBlockEntity;
import com.permafrost.block.SieveBlockEntity;
import com.permafrost.block.TorchBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Permafrost.MODID);

    public static final RegistryObject<BlockEntityType<FirepitBlockEntity>> FIREPIT = BLOCK_ENTITIES.register("firepit",
            () -> BlockEntityType.Builder.of(FirepitBlockEntity::new,
                    ModBlocks.CAMPFIRE.get(), ModBlocks.STONE_HEARTH.get()).build(null));

    public static final RegistryObject<BlockEntityType<SieveBlockEntity>> SIEVE = BLOCK_ENTITIES.register("sieve",
            () -> BlockEntityType.Builder.of(SieveBlockEntity::new,
                    ModBlocks.LEATHER_SIEVE.get(), ModBlocks.IRON_SIEVE.get()).build(null));

    public static final RegistryObject<BlockEntityType<TorchBlockEntity>> TORCH = BLOCK_ENTITIES.register("torch",
            () -> BlockEntityType.Builder.of(TorchBlockEntity::new,
                    ModBlocks.TORCH.get(), ModBlocks.WALL_TORCH.get()).build(null));

    private ModBlockEntities() {}
}
