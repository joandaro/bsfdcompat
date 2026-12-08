package com.jos.bsfdcompat.registry;

import com.jos.bsfdcompat.BSFDCompat;
import com.jos.bsfdcompat.block.BlueCabinetBlock;
import com.jos.bsfdcompat.block.BlueCabinetBlockEntity;
import com.jos.bsfdcompat.block.CrystallizedCabinetBlock;
import com.legacy.blue_skies.registries.SkiesBlocks;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import vectorwing.farmersdelight.common.registry.ModBlocks;

public final class CabinetRegistry {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, BSFDCompat.MODID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BSFDCompat.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, BSFDCompat.MODID);

    public static final Map<String, RegistryObject<BlueCabinetBlock>> CABINETS = registerCabinets();

    public static final RegistryObject<BlockEntityType<BlueCabinetBlockEntity>> CABINET_ENTITY =
            BLOCK_ENTITIES.register("blue_skies_cabinet", () ->
                    BlockEntityType.Builder.of(BlueCabinetBlockEntity::new,
                            CABINETS.values().stream().map(RegistryObject::get).toArray(Block[]::new))
                            .build(null));

    private CabinetRegistry() {
    }

    private static Map<String, RegistryObject<BlueCabinetBlock>> registerCabinets() {
        Map<String, RegistryObject<BlueCabinetBlock>> cabinets = new LinkedHashMap<>();
        for (String wood : new String[]{"bluebright", "starlit", "frostbright", "lunar",
                "dusk", "maple", "comet", "crystallized"}) {
            String name = wood + "_cabinet";
            RegistryObject<BlueCabinetBlock> block = BLOCKS.register(name, () -> {
                if (wood.equals("crystallized")) {
                    return new CrystallizedCabinetBlock(
                            BlockBehaviour.Properties.copy(SkiesBlocks.crystallized_planks));
                }
                return new BlueCabinetBlock(BlockBehaviour.Properties.copy(ModBlocks.OAK_CABINET.get()));
            });
            ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
            cabinets.put(wood, block);
        }
        return Collections.unmodifiableMap(cabinets);
    }

    public static void addCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().location().equals(BSFDCompat.BLUE_SKIES_TAB_ID)) {
            ITEMS.getEntries().forEach(item -> event.accept(item.get()));
        }
    }
}
