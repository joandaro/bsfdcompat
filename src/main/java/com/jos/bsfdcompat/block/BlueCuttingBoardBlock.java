package com.jos.bsfdcompat.block;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import vectorwing.farmersdelight.common.block.CuttingBoardBlock;

import java.util.List;

public final class BlueCuttingBoardBlock extends CuttingBoardBlock {
    public static final IntegerProperty WOOD = IntegerProperty.create("wood", 0, 6);
    private static final List<ResourceLocation> WOOD_TYPES = List.copyOf(CuttingBoardWood.WOODS.keySet());

    public BlueCuttingBoardBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(WOOD, 0));
    }

    public static int variantFor(ResourceLocation wood) {
        return Math.max(0, WOOD_TYPES.indexOf(wood));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(WOOD);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state == null ? null : state.setValue(WOOD,
                variantFor(CuttingBoardWood.read(context.getItemInHand())));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BlueCuttingBoardBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state,
                            LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.getBlockEntity(pos) instanceof BlueCuttingBoardBlockEntity board) {
            board.setWood(CuttingBoardWood.read(stack));
        }
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        if (level.getBlockEntity(pos) instanceof BlueCuttingBoardBlockEntity board) {
            return CuttingBoardWood.stack(board.getWood());
        }
        return CuttingBoardWood.stack(CuttingBoardWood.DEFAULT);
    }
}
