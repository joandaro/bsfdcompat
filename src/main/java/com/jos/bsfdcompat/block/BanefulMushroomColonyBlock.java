package com.jos.bsfdcompat.block;

import com.legacy.blue_skies.registries.SkiesVillagers;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import vectorwing.farmersdelight.common.block.MushroomColonyBlock;

import java.util.function.Supplier;

public final class BanefulMushroomColonyBlock extends MushroomColonyBlock {
    public BanefulMushroomColonyBlock(BlockBehaviour.Properties properties, Supplier<Item> mushroomType) {
        super(properties, mushroomType);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        super.entityInside(state, level, pos, entity);
        if (level.isClientSide || state.getValue(COLONY_AGE) != getMaxAge()
                || !(entity instanceof LivingEntity target)
                || target.hasEffect(MobEffects.POISON)
                || !target.canBeAffected(new MobEffectInstance(MobEffects.POISON))) {
            return;
        }
        if (target instanceof Villager villager
                && villager.getVillagerData().getType() == SkiesVillagers.SHADED_WOODLANDS) {
            return;
        }

        // Match the original Baneful mushroom's difficulty scaling and avoid refreshing existing poison.
        int difficulty = level.getDifficulty().getId();
        target.addEffect(new MobEffectInstance(MobEffects.POISON,
                (difficulty + 3) * 20, difficulty / 2));
    }
}
