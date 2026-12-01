package com.jos.bsfdcompat.item;

import com.jos.bsfdcompat.registry.StoveRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public final class BlueStoveBlockItem extends BlockItem {
    public BlueStoveBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(StoveRegistry.isEverdawn(stack)
                ? "block.bsfdcompat.lunar_stove"
                : "block.bsfdcompat.turquoise_stove");
    }
}
