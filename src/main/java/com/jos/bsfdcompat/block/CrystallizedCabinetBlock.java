package com.jos.bsfdcompat.block;

import com.legacy.blue_skies.blocks.util.ITranslucentBlock;
import java.util.Set;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class CrystallizedCabinetBlock extends BlueCabinetBlock implements ITranslucentBlock {
    public CrystallizedCabinetBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Set<Block> getCullingBlocks() {
        return Set.of(this);
    }

    @Override
    public boolean skipRendering(BlockState state, BlockState adjacentState, Direction direction) {
        return adjacentState.is(this);
    }
}
