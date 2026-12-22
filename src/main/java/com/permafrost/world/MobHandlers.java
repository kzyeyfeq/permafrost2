package com.permafrost.world;

import com.permafrost.Permafrost;
import com.permafrost.block.CarcassBlock;
import com.permafrost.config.PermafrostConfig;
import com.permafrost.registry.ModBlocks;
import com.permafrost.registry.ModItems;
import com.permafrost.warmth.WarmthProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.PolarBear;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Stray;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Туши вместо дропа, холод от ледяных мобов, враждебные волки и медведи. */
@Mod.EventBusSubscriber(modid = Permafrost.MODID)
public class MobHandlers {

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        LivingEntity mob = event.getEntity();
        Level level = mob.level;
        if (level.isClientSide || !WorldUtil.isPermafrostBiome(level, mob.blockPosition())) return;

        CarcassBlock.Animal animal = null;
        if (mob instanceof Sheep) animal = CarcassBlock.Animal.SHEEP;
        else if (mob instanceof Rabbit) animal = CarcassBlock.Animal.RABBIT;
        else if (mob instanceof Wolf) animal = CarcassBlock.Animal.WOLF;
        else if (mob instanceof PolarBear) animal = CarcassBlock.Animal.BEAR;

        if (animal != null) {
            if (mob.isBaby()) return;
            BlockState carcass = ModBlocks.CARCASS.get().defaultBlockState()
                    .setValue(CarcassBlock.ANIMAL, animal)
                    .setValue(CarcassBlock.FACING, mob.getDirection());
            BlockPos spot = findSpot(level, mob.blockPosition(), carcass);
            if (spot != null) {
                level.setBlock(spot, carcass, 3);
                event.setCanceled(true); // вместо обычного дропа остаётся туша
            }
            return;
        }

        if (mob instanceof Stray || mob instanceof Zombie) {
            int shards = level.random.nextInt(3);
            if (shards > 0) {
                event.getDrops().add(new ItemEntity(level, mob.getX(), mob.getY(), mob.getZ(),
                        new ItemStack(ModItems.ICE_SHARD.get(), shards)));
            }
        }
    }

    private static BlockPos findSpot(Level level, BlockPos origin, BlockState carcass) {
        for (BlockPos pos : new BlockPos[]{origin, origin.above(), origin.below(),
                origin.relative(Direction.NORTH), origin.relative(Direction.SOUTH),
                origin.relative(Direction.EAST), origin.relative(Direction.WEST)}) {
            if (level.getBlockState(pos).getMaterial().isReplaceable()
                    && level.getFluidState(pos).isEmpty()
                    && carcass.canSurvive(level, pos)) {
                return pos;
            }
        }
        return null;
    }

    /** Ледяные стрелы скелета и удары зомби отнимают тепло. */
    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.isCreative()) return;
        Entity attacker = event.getSource().getEntity();
        float cold = 0.0F;
        if (attacker instanceof Stray) cold = PermafrostConfig.STRAY_HIT_COLD.get().floatValue();
        else if (attacker instanceof Zombie) cold = PermafrostConfig.ZOMBIE_HIT_COLD.get().floatValue();
        if (cold <= 0.0F) return;
        float loss = cold;
        sp.getCapability(WarmthProvider.WARMTH).ifPresent(w -> w.addLoss(loss));
    }

    /** Волки и белые медведи в мире мода нападают сами. Биом проверяется уже во время поиска цели. */
    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        Entity entity = event.getEntity();
        if (entity instanceof Wolf wolf) {
            wolf.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(wolf, Player.class, 10, true, false,
                    target -> !wolf.isTame() && WorldUtil.isPermafrostBiome(wolf.level, wolf.blockPosition())));
        } else if (entity instanceof PolarBear bear) {
            Mob mob = bear;
            mob.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(mob, Player.class, 10, true, false,
                    target -> !bear.isBaby() && WorldUtil.isPermafrostBiome(bear.level, bear.blockPosition())));
        }
    }
}
