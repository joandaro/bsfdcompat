package com.jos.bsfdcompat.registry;

import com.jos.bsfdcompat.BSFDCompat;
import com.jos.bsfdcompat.block.VentiumSkilletBlock;
import com.jos.bsfdcompat.block.VentiumSkilletBlockEntity;
import com.jos.bsfdcompat.block.VentiumSkilletMenu;
import com.jos.bsfdcompat.item.VentiumSkilletItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import vectorwing.farmersdelight.common.registry.ModSounds;
import vectorwing.farmersdelight.common.registry.ModBlocks;

@Mod.EventBusSubscriber(modid = BSFDCompat.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class VentiumSkilletRegistry {
    public static final ResourceLocation VENTIUM_SKILLET_ID =
            new ResourceLocation(BSFDCompat.MODID, "ventium_skillet");

    private VentiumSkilletRegistry() {
    }

    @SubscribeEvent
    public static void registerObjects(RegisterEvent event) {
        event.register(ForgeRegistries.Keys.BLOCKS, VENTIUM_SKILLET_ID,
                () -> new VentiumSkilletBlock(
                        BlockBehaviour.Properties.copy(ModBlocks.SKILLET.get()).noOcclusion()));
        event.register(ForgeRegistries.Keys.ITEMS, VENTIUM_SKILLET_ID, VentiumSkilletItem::new);
        event.register(ForgeRegistries.Keys.BLOCK_ENTITY_TYPES, VENTIUM_SKILLET_ID,
                () -> BlockEntityType.Builder.of(
                        VentiumSkilletBlockEntity::new, getSkilletBlock()).build(null));
        event.register(ForgeRegistries.Keys.MENU_TYPES, VENTIUM_SKILLET_ID,
                () -> IForgeMenuType.create(VentiumSkilletMenu::new));
    }

    public static Item getSkillet() {
        return ForgeRegistries.ITEMS.getValue(VENTIUM_SKILLET_ID);
    }

    public static Block getSkilletBlock() {
        return ForgeRegistries.BLOCKS.getValue(VENTIUM_SKILLET_ID);
    }

    public static BlockEntityType<?> getSkilletBlockEntityType() {
        return ForgeRegistries.BLOCK_ENTITY_TYPES.getValue(VENTIUM_SKILLET_ID);
    }

    @SuppressWarnings("unchecked")
    public static MenuType<VentiumSkilletMenu> getSkilletMenuType() {
        return (MenuType<VentiumSkilletMenu>) ForgeRegistries.MENU_TYPES.getValue(VENTIUM_SKILLET_ID);
    }

    @SubscribeEvent
    public static void addCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().location().equals(BSFDCompat.BLUE_SKIES_TAB_ID)) {
            event.accept(getSkillet());
        }
    }

    @Mod.EventBusSubscriber(modid = BSFDCompat.MODID)
    public static final class AttackSounds {
        private AttackSounds() {
        }

        @SubscribeEvent
        public static void playSkilletAttackSound(LivingDamageEvent event) {
            if (!(event.getSource().getEntity() instanceof LivingEntity attacker)
                    || !(attacker.getMainHandItem().getItem() instanceof VentiumSkilletItem)) {
                return;
            }

            // Farmer's Delight's sound event checks its exact item, rather than SkilletItem subclasses.
            boolean strong = !(attacker instanceof Player player)
                    || player.getAttackStrengthScale(0.0F) > 0.8F;
            float pitch = strong ? 0.9F + attacker.getRandom().nextFloat() * 0.2F : 0.9F;
            attacker.level().playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(),
                    strong ? ModSounds.ITEM_SKILLET_ATTACK_STRONG.get()
                            : ModSounds.ITEM_SKILLET_ATTACK_WEAK.get(),
                    SoundSource.PLAYERS, strong ? 1.0F : 0.8F, pitch);
        }
    }
}
