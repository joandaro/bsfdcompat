package com.jos.bsfdcompat.block;

import com.jos.bsfdcompat.registry.StoveRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import vectorwing.farmersdelight.common.block.StoveBlock;
import vectorwing.farmersdelight.common.block.entity.StoveBlockEntity;

/** A Delight stove whose brick appearance is carried by its block-state tag. */
public final class BlueStoveBlock extends StoveBlock {
    public BlueStoveBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(StoveRegistry.EVERDAWN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(StoveRegistry.EVERDAWN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state == null ? null : state.setValue(StoveRegistry.EVERDAWN,
                StoveRegistry.isEverdawn(context.getItemInHand()));
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return StoveRegistry.stackForVariant(state.getValue(StoveRegistry.EVERDAWN));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BlueStoveBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide && state.getValue(LIT)) {
            return createTickerHelper(type, StoveRegistry.STOVE_ENTITY.get(),
                    StoveBlockEntity::particleTick);
        }
        return createStoveTicker(level, type, StoveRegistry.STOVE_ENTITY.get());
    }
}
