package com.jos.bsfdcompat.event;

import com.jos.bsfdcompat.BSFDCompat;
import com.legacy.blue_skies.registries.SkiesItems;
import com.legacy.blue_skies.util.StringUtil;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BSFDCompat.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class RunicArcTooltipEvents {
    private RunicArcTooltipEvents() {
    }

    @SubscribeEvent
    public static void removeUnusedHints(ItemTooltipEvent event) {
        if (!event.getItemStack().is(SkiesItems.runic_arc)) {
            return;
        }
        event.getToolTip().removeIf(line -> line.equals(StringUtil.UNFINISHED)
                || (line.getContents() instanceof TranslatableContents translation
                && translation.getKey().equals("gui.blue_skies.item.ability.summon_boss")));
    }
}
