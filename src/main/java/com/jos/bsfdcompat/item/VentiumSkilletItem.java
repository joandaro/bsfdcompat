package com.jos.bsfdcompat.item;

import com.jos.bsfdcompat.client.VentiumSkilletRenderer;
import com.jos.bsfdcompat.block.VentiumSkilletBlockEntity;
import com.jos.bsfdcompat.registry.VentiumSkilletRegistry;
import com.legacy.blue_skies.registries.SkiesItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import vectorwing.farmersdelight.common.item.SkilletItem;

import java.util.function.Consumer;

public final class VentiumSkilletItem extends SkilletItem {
    public VentiumSkilletItem() {
        super(VentiumSkilletRegistry.getSkilletBlock(), new Item.Properties());
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repairMaterial) {
        return repairMaterial.is(SkiesItems.ventium_ingot);
    }

    @Override
    public String getDescriptionId() {
        return "item.bsfdcompat.ventium_skillet";
    }

    @Override
    protected boolean updateCustomBlockEntityTag(BlockPos pos, Level level, Player player,
                                                  ItemStack stack, BlockState state) {
        if (level.getBlockEntity(pos) instanceof VentiumSkilletBlockEntity skillet) {
            skillet.setSkilletItem(stack);
            return true;
        }
        return false;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        VentiumSkilletRenderer.initialize(consumer);
    }
}
