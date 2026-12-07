package com.jos.bsfdcompat.registry;

import com.jos.bsfdcompat.BSFDCompat;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class TemplateRegistry {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BSFDCompat.MODID);

    public static final RegistryObject<SmithingTemplateItem> SHADOW_UPGRADE_SMITHING_TEMPLATE =
            ITEMS.register("shadow_upgrade_smithing_template", () -> new SmithingTemplateItem(
                    description("applies_to").withStyle(ChatFormatting.BLUE),
                    description("ingredients").withStyle(ChatFormatting.BLUE),
                    Component.translatable("upgrade.bsfdcompat.shadow_upgrade").withStyle(ChatFormatting.GRAY),
                    description("base_slot_description"),
                    description("additions_slot_description"),
                    List.of(
                            new ResourceLocation("minecraft", "item/empty_armor_slot_helmet"),
                            new ResourceLocation("minecraft", "item/empty_armor_slot_chestplate"),
                            new ResourceLocation("minecraft", "item/empty_armor_slot_leggings"),
                            new ResourceLocation("minecraft", "item/empty_armor_slot_boots")),
                    List.of()) {
                @Override
                public String getDescriptionId() {
                    return "item.bsfdcompat.shadow_upgrade_smithing_template";
                }
            });

    private TemplateRegistry() {
    }

    private static MutableComponent description(String name) {
        return Component.translatable("item.bsfdcompat.smithing_template.shadow_upgrade." + name);
    }

    public static void addCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().location().equals(BSFDCompat.BLUE_SKIES_TAB_ID)) {
            ITEMS.getEntries().forEach(item -> event.accept(item.get()));
        }
    }
}
