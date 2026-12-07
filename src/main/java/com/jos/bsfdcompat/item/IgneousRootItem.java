package com.jos.bsfdcompat.item;

import com.jos.bsfdcompat.registry.ModEffects;
import com.legacy.blue_skies.items.SkyPlantableBlockItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public final class IgneousRootItem extends SkyPlantableBlockItem {
    public IgneousRootItem(Block crop, Properties properties) {
        super(crop, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isEdible() && ModEffects.hasAdaptation(player)) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }
        return super.use(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity consumer) {
        ItemStack result = super.finishUsingItem(stack, level, consumer);
        if (!level.isClientSide && consumer.getRandom().nextFloat() < 0.05F) {
            consumer.setSecondsOnFire(2);
        }
        return result;
    }
}
