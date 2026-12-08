package com.jos.bsfdcompat.block;

import com.jos.bsfdcompat.registry.CabinetRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import vectorwing.farmersdelight.common.block.entity.CabinetBlockEntity;

public final class BlueCabinetBlockEntity extends CabinetBlockEntity {
    public BlueCabinetBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public BlockEntityType<?> getType() {
        // The parent constructor uses FD's type; all our variants share this registered type.
        return CabinetRegistry.CABINET_ENTITY.get();
    }
}
