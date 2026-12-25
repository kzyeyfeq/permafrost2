package com.permafrost.registry;

import com.permafrost.Permafrost;
import com.permafrost.block.ConiferSaplingBlock;
import com.permafrost.block.FirepitBlock;
import com.permafrost.block.PermafrostTorchBlock;
import com.permafrost.block.PermafrostWallTorchBlock;
import com.permafrost.block.SieveBlock;
import com.permafrost.block.ScatterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, Permafrost.MODID);

    public static final RegistryObject<Block> FROZEN_DIRT = BLOCKS.register("frozen_dirt",
            () -> new Block(BlockBehaviour.Properties.of(Material.DIRT, MaterialColor.COLOR_LIGHT_GRAY)
                    .strength(3.0F, 3.0F).sound(SoundType.GRAVEL).requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> FROZEN_STONE = BLOCKS.register("frozen_stone",
            () -> new Block(BlockBehaviour.Properties.of(Material.STONE, MaterialColor.COLOR_GRAY)
                    .strength(3.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> FROZEN_COAL_ORE = BLOCKS.register("frozen_coal_ore",
            () -> new Block(BlockBehaviour.Properties.of(Material.STONE, MaterialColor.COLOR_GRAY)
                    .strength(4.5F, 3.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> FROZEN_IRON_ORE = BLOCKS.register("frozen_iron_ore",
            () -> new Block(BlockBehaviour.Properties.of(Material.STONE, MaterialColor.COLOR_GRAY)
                    .strength(4.5F, 3.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> FROZEN_LOG = BLOCKS.register("frozen_log",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of(Material.WOOD, MaterialColor.COLOR_LIGHT_GRAY)
                    .strength(2.5F).sound(SoundType.WOOD)));

    public static final RegistryObject<Block> STICK_PILE = BLOCKS.register("stick_pile",
            () -> new ScatterBlock(scatterProps(SoundType.WOOD)));

    public static final RegistryObject<Block> PEBBLE_PILE = BLOCKS.register("pebble_pile",
            () -> new ScatterBlock(scatterProps(SoundType.GRAVEL)));

    public static final RegistryObject<Block> CAMPFIRE = BLOCKS.register("campfire",
            () -> new FirepitBlock(FirepitBlock.Tier.CAMPFIRE,
                    BlockBehaviour.Properties.of(Material.WOOD, MaterialColor.PODZOL)
                            .strength(2.0F).sound(SoundType.WOOD)
                            .lightLevel(FirepitBlock::lightLevel).noOcclusion()));

    public static final RegistryObject<Block> STONE_HEARTH = BLOCKS.register("stone_hearth",
            () -> new FirepitBlock(FirepitBlock.Tier.HEARTH,
                    BlockBehaviour.Properties.of(Material.STONE, MaterialColor.STONE)
                            .strength(3.0F, 6.0F).sound(SoundType.STONE)
                            .lightLevel(FirepitBlock::lightLevel).noOcclusion()));

    public static final RegistryObject<Block> LEATHER_SIEVE = BLOCKS.register("leather_sieve",
            () -> new SieveBlock(SieveBlock.Kind.LEATHER,
                    BlockBehaviour.Properties.of(Material.WOOD).strength(1.0F).sound(SoundType.WOOD).noOcclusion()));

    public static final RegistryObject<Block> IRON_SIEVE = BLOCKS.register("iron_sieve",
            () -> new SieveBlock(SieveBlock.Kind.IRON,
                    BlockBehaviour.Properties.of(Material.METAL).strength(2.0F).sound(SoundType.METAL).noOcclusion()));

    public static final RegistryObject<Block> CONIFER_SAPLING = BLOCKS.register("conifer_sapling",
            () -> new ConiferSaplingBlock(BlockBehaviour.Properties.of(Material.PLANT)
                    .noCollission().randomTicks().instabreak().sound(SoundType.GRASS)));

    public static final RegistryObject<Block> TORCH = BLOCKS.register("torch",
            () -> new PermafrostTorchBlock(BlockBehaviour.Properties.of(Material.DECORATION)
                    .noCollission().instabreak().lightLevel(s -> 14).sound(SoundType.WOOD)));

    public static final RegistryObject<Block> WALL_TORCH = BLOCKS.register("wall_torch",
            () -> new PermafrostWallTorchBlock(BlockBehaviour.Properties.of(Material.DECORATION)
                    .noCollission().instabreak().lightLevel(s -> 14).sound(SoundType.WOOD)));

    private static BlockBehaviour.Properties scatterProps(SoundType sound) {
        return BlockBehaviour.Properties.of(Material.DECORATION)
                .noCollission().noOcclusion().strength(0.5F).sound(sound);
    }

    private ModBlocks() {}
}
