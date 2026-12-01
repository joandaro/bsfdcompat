package com.jos.bsfdcompat.block;

import com.jos.bsfdcompat.registry.StoveRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import vectorwing.farmersdelight.common.block.entity.StoveBlockEntity;

/** Keeps Delight's cooking, inventory, smoke, and item placement behavior. */
public final class BlueStoveBlockEntity extends StoveBlockEntity {
    public BlueStoveBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public BlockEntityType<?> getType() {
        // The parent constructor fixes its type; use ours for saving and validation.
        return StoveRegistry.STOVE_ENTITY.get();
    }
}
