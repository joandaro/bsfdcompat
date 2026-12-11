package com.jos.bsfdcompat.registry;

import com.jos.bsfdcompat.BSFDCompat;
import com.jos.bsfdcompat.block.GlassDisplayBlock;
import com.jos.bsfdcompat.block.GlassDisplayBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class GlassDisplayRegistry {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, BSFDCompat.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, BSFDCompat.MODID);

    public static final RegistryObject<GlassDisplayBlock> GLASS_DISPLAY = BLOCKS.register(
            "glass_display", () -> new GlassDisplayBlock(BlockBehaviour.Properties.of()
                    .strength(0.3F)
                    .sound(SoundType.GLASS)
                    .noOcclusion()
                    .noLootTable()));
    public static final RegistryObject<BlockEntityType<GlassDisplayBlockEntity>> GLASS_DISPLAY_ENTITY =
            BLOCK_ENTITIES.register("glass_display", () -> BlockEntityType.Builder.of(
                    GlassDisplayBlockEntity::new, GLASS_DISPLAY.get()).build(null));

    private GlassDisplayRegistry() {
    }
}
