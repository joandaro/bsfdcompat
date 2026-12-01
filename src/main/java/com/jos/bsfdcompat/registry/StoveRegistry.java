package com.jos.bsfdcompat.registry;

import com.jos.bsfdcompat.BSFDCompat;
import com.jos.bsfdcompat.block.BlueStoveBlock;
import com.jos.bsfdcompat.block.BlueStoveBlockEntity;
import com.jos.bsfdcompat.item.BlueStoveBlockItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import vectorwing.farmersdelight.common.registry.ModBlocks;

public final class StoveRegistry {
    public static final BooleanProperty EVERDAWN = BooleanProperty.create("everdawn");
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, BSFDCompat.MODID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BSFDCompat.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, BSFDCompat.MODID);

    public static final RegistryObject<BlueStoveBlock> STOVE = BLOCKS.register(
            "blue_skies_stove", () -> new BlueStoveBlock(
                    BlockBehaviour.Properties.copy(ModBlocks.STOVE.get())));
    public static final RegistryObject<Item> STOVE_ITEM = ITEMS.register(
            "blue_skies_stove", () -> new BlueStoveBlockItem(STOVE.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<BlueStoveBlockEntity>> STOVE_ENTITY =
            BLOCK_ENTITIES.register("blue_skies_stove", () ->
                    BlockEntityType.Builder.of(BlueStoveBlockEntity::new, STOVE.get()).build(null));

    private StoveRegistry() {
    }

    public static boolean isEverdawn(ItemStack stack) {
        CompoundTag state = stack.getTagElement("BlockStateTag");
        return state != null && Boolean.parseBoolean(state.getString(EVERDAWN.getName()));
    }

    public static ItemStack stackForVariant(boolean everdawn) {
        ItemStack stack = new ItemStack(STOVE_ITEM.get());
        stack.getOrCreateTagElement("BlockStateTag")
                .putString(EVERDAWN.getName(), Boolean.toString(everdawn));
        return stack;
    }

    public static void addCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().location().equals(BSFDCompat.BLUE_SKIES_TAB_ID)) {
            event.accept(stackForVariant(false));
            event.accept(stackForVariant(true));
        }
    }
}
