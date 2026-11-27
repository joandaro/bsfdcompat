package com.jos.bsfdcompat.registry;

import com.jos.bsfdcompat.BSFDCompat;
import com.jos.bsfdcompat.block.BlueCuttingBoardBlock;
import com.jos.bsfdcompat.block.BlueCuttingBoardBlockEntity;
import com.jos.bsfdcompat.block.CuttingBoardWood;
import com.jos.bsfdcompat.item.MixedWoodCuttingBoardRecipe;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import vectorwing.farmersdelight.common.registry.ModBlocks;

public final class CuttingBoardRegistry {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, BSFDCompat.MODID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BSFDCompat.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, BSFDCompat.MODID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, BSFDCompat.MODID);

    public static final RegistryObject<BlueCuttingBoardBlock> CUTTING_BOARD = BLOCKS.register(
            "blue_skies_cutting_board", () -> new BlueCuttingBoardBlock(
                    BlockBehaviour.Properties.copy(ModBlocks.CUTTING_BOARD.get())));
    public static final RegistryObject<Item> CUTTING_BOARD_ITEM = ITEMS.register(
            "blue_skies_cutting_board", () -> new BlockItem(CUTTING_BOARD.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<BlueCuttingBoardBlockEntity>> CUTTING_BOARD_ENTITY =
            BLOCK_ENTITIES.register("blue_skies_cutting_board", () ->
                    BlockEntityType.Builder.of(BlueCuttingBoardBlockEntity::new, CUTTING_BOARD.get()).build(null));
    public static final RegistryObject<RecipeSerializer<MixedWoodCuttingBoardRecipe>> MIXED_CUTTING_BOARD =
            RECIPE_SERIALIZERS.register("mixed_cutting_board", MixedWoodCuttingBoardRecipe.Serializer::new);

    private CuttingBoardRegistry() {
    }

    public static void addCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().location().equals(BSFDCompat.BLUE_SKIES_TAB_ID)) {
            CuttingBoardWood.WOODS.keySet().forEach(wood -> event.accept(CuttingBoardWood.stack(wood)));
        }
    }
}
