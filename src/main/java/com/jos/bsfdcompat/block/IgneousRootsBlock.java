package com.jos.bsfdcompat.block;

import com.jos.bsfdcompat.registry.FoodItems;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CarrotBlock;

/** Vanilla carrot growth and collision shapes, with this mod's root as the planting item. */
public final class IgneousRootsBlock extends CarrotBlock {
    public IgneousRootsBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return FoodItems.IGNEOUS_ROOT.get();
    }
}
