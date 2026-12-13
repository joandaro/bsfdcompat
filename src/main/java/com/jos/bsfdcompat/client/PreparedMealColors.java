package com.jos.bsfdcompat.client;

import com.jos.bsfdcompat.BSFDCompat;
import com.legacy.blue_skies.items.util.FoodPrepUtils;
import com.legacy.blue_skies.items.util.PreparedFood;
import com.legacy.blue_skies.registries.SkiesItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = BSFDCompat.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class PreparedMealColors {
    private static final Map<ResourceLocation, Integer> COLORS = createColors();

    private PreparedMealColors() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        event.register(PreparedMealColors::getColor, SkiesItems.prepared_food);
    }

    private static int getColor(ItemStack stack, int tintIndex) {
        if (tintIndex < 1 || tintIndex > 3) {
            return -1;
        }

        PreparedFood meal = FoodPrepUtils.deserialize(stack.getTag());
        // Preserve Blue Skies' effect tint on the third layer.
        if (tintIndex == 3 && !meal.getEffects().isEmpty()) {
            return meal.getEffects().get(0).getEffect().getColor();
        }

        int ingredientIndex = tintIndex - 1;
        if (meal.getIngredients().size() > ingredientIndex) {
            ItemStack ingredient = meal.getIngredients().get(ingredientIndex);
            Integer color = COLORS.get(ForgeRegistries.ITEMS.getKey(ingredient.getItem()));
            return color != null ? color : FoodPrepUtils.FoodColor.get(ingredient.getItem()).color;
        }

        return switch (tintIndex) {
            case 1 -> FoodPrepUtils.FoodColor.BEEF.color;
            case 2 -> FoodPrepUtils.FoodColor.LETTUCE.color;
            default -> FoodPrepUtils.FoodColor.CHEESE.color;
        };
    }

    private static Map<ResourceLocation, Integer> createColors() {
        Map<ResourceLocation, Integer> colors = new HashMap<>();

        // Farmer's Delight: match the main ingredient or the dish's dominant color.
        add(colors, "farmersdelight", 0x6AAF67,
                "cabbage", "cabbage_leaf", "cabbage_rolls", "mixed_salad", "vegetable_soup");
        add(colors, "farmersdelight", 0xC84932,
                "tomato", "tomato_sauce", "pasta_with_meatballs", "ratatouille");
        add(colors, "farmersdelight", 0xD58B24,
                "pumpkin_slice", "pumpkin_soup", "pumpkin_pie_slice", "stuffed_pumpkin",
                "stuffed_pumpkin_block");
        add(colors, "farmersdelight", 0xE6D8AE,
                "onion", "onion_soup", "rice", "rice_panicle", "cooked_rice", "wheat_dough",
                "raw_pasta", "dumplings", "milk_bottle", "cake_slice");
        add(colors, "farmersdelight", 0xCDB367,
                "fried_egg", "egg_sandwich", "bone_broth", "chicken_soup", "noodle_soup",
                "vegetable_noodles", "fried_rice");
        add(colors, "farmersdelight", 0x7B4834,
                "minced_beef", "beef_patty", "beef_stew", "steak_and_potatoes", "hamburger",
                "barbecue_stick", "dog_food");
        add(colors, "farmersdelight", 0xB19863,
                "bacon", "cooked_bacon", "ham", "smoked_ham", "honey_glazed_ham",
                "honey_glazed_ham_block", "bacon_and_eggs", "bacon_sandwich");
        add(colors, "farmersdelight", 0xC37B50,
                "chicken_cuts", "cooked_chicken_cuts", "chicken_sandwich", "roast_chicken",
                "roast_chicken_block");
        add(colors, "farmersdelight", 0x9B7053,
                "mutton_chops", "cooked_mutton_chops", "mutton_wrap", "pasta_with_mutton_chop",
                "roasted_mutton_chops", "shepherds_pie", "shepherds_pie_block", "mushroom_rice");
        add(colors, "farmersdelight", 0xC9B999,
                "cod_slice", "cooked_cod_slice", "cod_roll", "baked_cod_stew", "fish_stew");
        add(colors, "farmersdelight", 0xAB512B,
                "salmon_slice", "cooked_salmon_slice", "salmon_roll", "grilled_salmon");
        add(colors, "farmersdelight", 0x556B38,
                "kelp_roll", "kelp_roll_slice", "rice_roll_medley_block");
        add(colors, "farmersdelight", 0x443D32, "squid_ink_pasta");
        add(colors, "farmersdelight", 0x9F7422,
                "pie_crust", "apple_pie", "apple_pie_slice", "honey_cookie");
        add(colors, "farmersdelight", 0xBE9240,
                "stuffed_potato", "horse_feed", "apple_cider");
        add(colors, "farmersdelight", 0xE1AE38, "gleaming_salad", "gleaming_salad_block",
                "glow_berry_custard");
        add(colors, "farmersdelight", 0xC97770,
                "fruit_salad", "melon_juice", "melon_popsicle", "sweet_berry_cookie",
                "sweet_berry_cheesecake", "sweet_berry_cheesecake_slice");
        add(colors, "farmersdelight", 0x61402B,
                "hot_cocoa", "chocolate_pie", "chocolate_pie_slice");
        add(colors, "farmersdelight", 0x963E37, "nether_salad");

        // BSFD Compat: blue meats and mushrooms retain their distinctive colors.
        add(colors, "bsfdcompat", 0x354468,
                "carabeef_cuts", "cooked_carabeef_cuts", "venison_cuts", "cooked_venison_cuts",
                "carabeef_roll", "venison_pie", "venison_sandwich", "stardust_shepherds_pie",
                "stardust_shepherds_pie_block");
        add(colors, "bsfdcompat", 0xC37B50,
                "monitor_tail_cuts", "cooked_monitor_tail_cuts", "glazed_monitor_tail",
                "comet_honey_glazed_monitor_tail", "comet_honey_glazed_monitor_tail_block");
        add(colors, "bsfdcompat", 0x533650,
                "grittle_flatfish_slice", "cooked_grittle_flatfish_slice", "grittle_flatfish_sushi");
        add(colors, "bsfdcompat", 0x77BDC6,
                "horizofin_tunid_slice", "cooked_horizofin_tunid_slice", "horizofin_tunid_sushi");
        add(colors, "bsfdcompat", 0x72B28C,
                "municipal_monkfish_slice", "cooked_municipal_monkfish_slice",
                "municipal_monkfish_sushi");
        add(colors, "bsfdcompat", 0xE48C64,
                "charscale_moki_slice", "cooked_charscale_moki_slice", "charscale_moki_sushi");
        add(colors, "bsfdcompat", 0x74B9CF,
                "blue_mushroom_stew", "detoxified_blue_mushroom_stew", "snowcap_mushroom_risotto");
        add(colors, "bsfdcompat", 0x6DC46C,
                "winter_leaf_roll", "winter_garden_salad", "bright_dumpling");
        add(colors, "bsfdcompat", 0x6FBDC7, "cryo_root_fritter");
        add(colors, "bsfdcompat", 0xD58D3C,
                "solnut_butter_toast", "mixed_nut_cookie", "mixed_nut_brittle", "nut_energy_bar",
                "pine_fruit_crumble", "crescent_fruit_bread", "seas_and_skies_burger");
        add(colors, "bsfdcompat", 0xD46495,
                "scalefruit_turnover", "carabeef_stuffed_scalefruit");
        add(colors, "bsfdcompat", 0xC65829,
                "fiery_bean_bun", "fiery_bean_chili", "igneous_root");
        add(colors, "bsfdcompat", 0xEAD58A, "dawn_onigiri", "buffalo_milk");
        add(colors, "bsfdcompat", 0xBB675B,
                "berries_cookie", "comet_berry_tart", "brewberry_jam", "berry_brew",
                "festive_punch");
        add(colors, "bsfdcompat", 0xDA87A7, "pink_brewberry_macaron");
        add(colors, "bsfdcompat", 0x3C3351, "black_brewberry_gummies");
        add(colors, "bsfdcompat", 0xEDB023, "rainbow_brewberry");
        add(colors, "bsfdcompat", 0xCD4903, "crescent_fruit_jam");

        return Map.copyOf(colors);
    }

    private static void add(Map<ResourceLocation, Integer> colors, String namespace,
                            int color, String... names) {
        for (String name : names) {
            colors.put(new ResourceLocation(namespace, name), color);
        }
    }
}
