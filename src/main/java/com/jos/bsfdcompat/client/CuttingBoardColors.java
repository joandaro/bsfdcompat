package com.jos.bsfdcompat.client;

import com.jos.bsfdcompat.BSFDCompat;
import com.jos.bsfdcompat.block.BlueCuttingBoardBlock;
import com.jos.bsfdcompat.block.CuttingBoardWood;
import com.jos.bsfdcompat.registry.CuttingBoardRegistry;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import vectorwing.farmersdelight.client.renderer.CuttingBoardRenderer;

@Mod.EventBusSubscriber(modid = BSFDCompat.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class CuttingBoardColors {
    private static final ResourceLocation WOOD_MODEL = new ResourceLocation(BSFDCompat.MODID, "board_wood");

    private CuttingBoardColors() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemProperties.register(CuttingBoardRegistry.CUTTING_BOARD_ITEM.get(),
                WOOD_MODEL, (stack, level, entity, seed) ->
                        BlueCuttingBoardBlock.variantFor(CuttingBoardWood.read(stack))));
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(CuttingBoardRegistry.CUTTING_BOARD_ENTITY.get(), context -> {
            CuttingBoardRenderer renderer = new CuttingBoardRenderer(context);
            return renderer::render;
        });
    }
}
