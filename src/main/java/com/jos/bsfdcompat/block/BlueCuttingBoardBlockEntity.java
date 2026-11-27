package com.jos.bsfdcompat.block;

import com.jos.bsfdcompat.registry.CuttingBoardRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;

public final class BlueCuttingBoardBlockEntity extends CuttingBoardBlockEntity {
    private ResourceLocation wood = CuttingBoardWood.DEFAULT;

    public BlueCuttingBoardBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    // Farmer's Delight's constructor fixes its own type, so expose our registered
    // type for saving, loading, block validity checks, packets and rendering.
    @Override
    public BlockEntityType<?> getType() {
        return CuttingBoardRegistry.CUTTING_BOARD_ENTITY.get();
    }

    public ResourceLocation getWood() {
        return wood;
    }

    public void setWood(ResourceLocation wood) {
        this.wood = wood;
        inventoryChanged();
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        ResourceLocation previous = wood;
        wood = CuttingBoardWood.read(tag);
        if (level != null && level.isClientSide && !wood.equals(previous)) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    public void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putString(CuttingBoardWood.TAG, wood.toString());
    }
}
