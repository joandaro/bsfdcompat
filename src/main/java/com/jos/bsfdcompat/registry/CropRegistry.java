package com.jos.bsfdcompat.registry;

import com.jos.bsfdcompat.BSFDCompat;
import com.jos.bsfdcompat.block.IgneousRootsBlock;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class CropRegistry {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, BSFDCompat.MODID);

    public static final RegistryObject<IgneousRootsBlock> IGNEOUS_ROOTS =
            BLOCKS.register("igneous_roots", () -> new IgneousRootsBlock(
                    BlockBehaviour.Properties.copy(Blocks.CARROTS)));

    private CropRegistry() {
    }

    @Mod.EventBusSubscriber(modid = BSFDCompat.MODID, bus = Mod.EventBusSubscriber.Bus.MOD,
            value = Dist.CLIENT)
    public static final class Client {
        private Client() {
        }

        @SubscribeEvent
        public static void clientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> ItemBlockRenderTypes.setRenderLayer(
                    IGNEOUS_ROOTS.get(), RenderType.cutout()));
        }
    }
}
