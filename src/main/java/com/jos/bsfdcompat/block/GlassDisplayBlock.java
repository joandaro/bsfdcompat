package com.jos.bsfdcompat.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class GlassDisplayBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final IntegerProperty CUPS = IntegerProperty.create("cups", 1, 4);
    public static final IntegerProperty LIDS = IntegerProperty.create("lids", 0, 15);

    private static final double[][][] CUP_BOUNDS = {
            {},
            {{6, 0, 6, 10, 6, 10}},
            {{4.25, 0, 5.75, 8.25, 6, 9.75}, {8.75, 0, 7, 11.75, 7, 10}},
            {{4.25, 0, 3.5, 8.25, 6, 7.5}, {8.75, 0, 4, 11.75, 7, 7}, {5.75, 0, 8, 10.25, 4, 12.5}},
            {{3.5, 0, 3.5, 7.5, 6, 7.5}, {8.25, 0, 3.75, 11.25, 7, 6.75}, {3.75, 0, 8, 8.25, 4, 12.5}, {9, 0, 7.5, 12.5, 5, 11}}
    };
    private static final VoxelShape[][][] SHAPES = createShapes();

    private static VoxelShape[][][] createShapes() {
        VoxelShape[][][] shapes = new VoxelShape[5][16][4];
        for (int cups = 1; cups <= 4; cups++) {
            for (int lids = 0; lids < 16; lids++) {
                VoxelShape shape = Shapes.empty();
                for (int i = 0; i < cups; i++) {
                    double[] b = CUP_BOUNDS[cups][i];
                    shape = Shapes.or(shape, box(b[0], b[1], b[2], b[3], b[4], b[5]));
                    if ((lids & (1 << i)) != 0) {
                        shape = Shapes.or(shape, box(b[0] + 0.5D, b[4], b[2] + 0.5D,
                                b[3] - 0.5D, b[4] + 0.5D, b[5] - 0.5D));
                    }
                }
                shapes[cups][lids][Direction.NORTH.get2DDataValue()] = shape;
                VoxelShape east = rotateClockwise(shape);
                shapes[cups][lids][Direction.EAST.get2DDataValue()] = east;
                VoxelShape south = rotateClockwise(east);
                shapes[cups][lids][Direction.SOUTH.get2DDataValue()] = south;
                shapes[cups][lids][Direction.WEST.get2DDataValue()] = rotateClockwise(south);
            }
        }
        return shapes;
    }

    private static VoxelShape rotateClockwise(VoxelShape shape) {
        VoxelShape result = Shapes.empty();
        for (AABB bounds : shape.toAabbs()) {
            result = Shapes.or(result, Shapes.box(
                    1.0D - bounds.maxZ, bounds.minY, bounds.minX,
                    1.0D - bounds.minZ, bounds.maxY, bounds.maxX));
        }
        return result;
    }

    public GlassDisplayBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)
                .setValue(CUPS, 1).setValue(LIDS, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, CUPS, LIDS);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GlassDisplayBlockEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos,
                               CollisionContext context) {
        return SHAPES[state.getValue(CUPS)][state.getValue(LIDS)]
                [state.getValue(FACING).get2DDataValue()];
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return canSupportCenter(level, pos.below(), Direction.UP);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN && !canSurvive(state, level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!player.getItemInHand(hand).isEmpty()) {
            return InteractionResult.PASS;
        }
        if (player.isSpectator() || !player.mayBuild() || !level.mayInteract(player, pos)) {
            return InteractionResult.FAIL;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(pos) instanceof GlassDisplayBlockEntity display)) {
            return InteractionResult.FAIL;
        }

        ItemStack drink = display.takeLastDrink();
        if (drink.isEmpty()) {
            return InteractionResult.FAIL;
        }
        player.setItemInHand(hand, drink);
        level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.5F, 1.2F);
        level.gameEvent(player, display.getDrinkCount() == 0
                ? GameEvent.BLOCK_DESTROY : GameEvent.BLOCK_CHANGE, pos);
        return InteractionResult.CONSUME;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos,
                         BlockState nextState, boolean isMoving) {
        if (!state.is(nextState.getBlock()) && !level.isClientSide
                && level.getBlockEntity(pos) instanceof GlassDisplayBlockEntity display) {
            display.dropDrinks();
        }
        super.onRemove(state, level, pos, nextState, isMoving);
    }
}
