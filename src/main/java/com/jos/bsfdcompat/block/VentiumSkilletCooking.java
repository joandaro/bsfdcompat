package com.jos.bsfdcompat.block;

import com.jos.bsfdcompat.BSFDCompat;
import com.legacy.blue_skies.items.util.FoodPrepUtils;
import com.legacy.blue_skies.items.util.PreparedFood;
import com.legacy.blue_skies.registries.SkiesItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.ThrowablePotionItem;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SuspiciousEffectHolder;
import net.minecraftforge.registries.ForgeRegistries;
import vectorwing.farmersdelight.common.registry.ModItems;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class VentiumSkilletCooking {
    public static final int MAX_INGREDIENTS = 5;
    private static final double VARIETY_BONUS = 2.5D;
    private static final float HUNGER_PER_SERVING = 6.0F;
    private static final float MIN_SATURATION = 0.1F;
    private static final float EFFECT_DURATION_MULTIPLIER = 1.1F;
    private static final float BERRY_BREW_DURATION_MULTIPLIER = 1.9F;
    private static final int FLOWER_DURATION_MULTIPLIER = 2;
    private static final ResourceLocation BERRY_BREW_ID =
            new ResourceLocation(BSFDCompat.MODID, "berry_brew");

    public static final TagKey<Item> INGREDIENTS = TagKey.create(Registries.ITEM,
            new ResourceLocation(BSFDCompat.MODID, "skillet_ingredients"));
    private static final TagKey<Item> RICE = TagKey.create(Registries.ITEM,
            new ResourceLocation("forge", "crops/rice"));
    private static final TagKey<Item> RAW_PASTA = TagKey.create(Registries.ITEM,
            new ResourceLocation("forge", "pasta/raw_pasta"));
    private static final TagKey<Item> EGGS = TagKey.create(Registries.ITEM,
            new ResourceLocation("forge", "eggs"));

    private VentiumSkilletCooking() {
    }

    public static boolean isStewFlower(ItemStack stack) {
        return stack.is(ItemTags.SMALL_FLOWERS)
                && SuspiciousEffectHolder.tryGet(stack.getItem()) != null;
    }

    public static boolean isDrinkablePotion(ItemStack stack) {
        return stack.getItem() instanceof PotionItem
                && !(stack.getItem() instanceof ThrowablePotionItem);
    }

    public static boolean isSpecialIngredient(ItemStack stack) {
        return isPotionIngredient(stack) || isStewFlower(stack);
    }

    public static boolean isPotionIngredient(ItemStack stack) {
        return isDrinkablePotion(stack) || isBerryBrew(stack);
    }

    private static boolean isBerryBrew(ItemStack stack) {
        return BERRY_BREW_ID.equals(ForgeRegistries.ITEMS.getKey(stack.getItem()));
    }

    private static boolean isRawPasta(ItemStack stack) {
        return stack.is(RAW_PASTA);
    }

    public static boolean isValidIngredient(ItemStack stack) {
        if (stack.isEmpty() || stack.getItem() instanceof ThrowablePotionItem) {
            return false;
        }
        if (isSpecialIngredient(stack)) {
            return true;
        }
        if (!stack.is(INGREDIENTS)) {
            return false;
        }
        // The ingredient tag contains raw ingredients only; GUI admission never queries recipes.
        return stack.isEdible() || isRawPasta(stack) || stack.is(RICE)
                || stack.is(EGGS) || stack.is(Items.KELP);
    }

    public static ItemStack prepareIngredient(ItemStack input, Level level, Map<Item, Item> references) {
        if (isSpecialIngredient(input)) {
            return single(input);
        }
        Item whole = references.get(input.getItem());
        ItemStack reference = whole == null ? single(input) : new ItemStack(whole);
        if (isRawPasta(reference)) {
            return reference;
        }
        return getCookedFood(reference, level).orElse(reference);
    }

    public static Map<Item, Item> buildIngredientReferences(Level level) {
        Map<Item, Item> parents = new HashMap<>();
        Set<Item> products = new HashSet<>();
        for (var recipe : level.getRecipeManager().getAllRecipesFor(ModRecipeTypes.CUTTING.get())) {
            List<ItemStack> results = recipe.getResults().stream()
                    .filter(VentiumSkilletCooking::canMergeIngredient).toList();
            if (results.isEmpty()) {
                continue;
            }
            for (Ingredient ingredient : recipe.getIngredients()) {
                for (ItemStack input : ingredient.getItems()) {
                    if (!canMergeIngredient(input)) {
                        continue;
                    }
                    for (ItemStack result : results) {
                        Item raw = input.getItem();
                        Item cut = result.getItem();
                        if (raw == cut) {
                            continue;
                        }
                        parents.putIfAbsent(raw, raw);
                        parents.putIfAbsent(cut, cut);
                        Item rawRoot = findRoot(parents, raw);
                        Item cutRoot = findRoot(parents, cut);
                        if (rawRoot != cutRoot) {
                            parents.put(cutRoot, rawRoot);
                        }
                        products.add(cut);
                    }
                }
            }
        }

        Map<Item, List<Item>> groups = new HashMap<>();
        for (Item item : parents.keySet()) {
            groups.computeIfAbsent(findRoot(parents, item), root -> new ArrayList<>()).add(item);
        }
        Map<Item, Item> references = new HashMap<>();
        for (List<Item> group : groups.values()) {
            List<Item> sources = group.stream().filter(item -> !products.contains(item)).toList();
            Item reference = chooseReference(sources.isEmpty() ? group : sources, level);
            for (Item item : group) {
                if (item != reference) {
                    references.put(item, reference);
                }
            }
        }
        return Map.copyOf(references);
    }

    private static boolean canMergeIngredient(ItemStack stack) {
        // Flowers and drinks retain their separate modifier behavior.
        return !isSpecialIngredient(stack) && isValidIngredient(stack);
    }

    private static Item findRoot(Map<Item, Item> parents, Item item) {
        Item root = item;
        while (parents.get(root) != root) {
            root = parents.get(root);
        }
        while (item != root) {
            Item next = parents.put(item, root);
            item = next;
        }
        return root;
    }

    private static Item chooseReference(List<Item> candidates, Level level) {
        if (candidates.size() == 1) {
            return candidates.get(0);
        }
        Item best = null;
        int bestHunger = Integer.MIN_VALUE;
        float bestSaturation = Float.NEGATIVE_INFINITY;
        String bestId = "";
        for (Item item : candidates) {
            ItemStack raw = new ItemStack(item);
            ItemStack prepared = isRawPasta(raw) ? new ItemStack(Items.BREAD)
                    : getCookedFood(raw, level).orElse(raw);
            FoodProperties food = prepared.isEdible() ? prepared.getFoodProperties(null) : null;
            int hunger = food == null ? 0 : food.getNutrition();
            float saturation = food == null ? 0.0F : food.getSaturationModifier();
            String id = String.valueOf(ForgeRegistries.ITEMS.getKey(item));
            if (best == null || hunger > bestHunger
                    || hunger == bestHunger && (saturation > bestSaturation
                    || saturation == bestSaturation && id.compareTo(bestId) < 0)) {
                best = item;
                bestHunger = hunger;
                bestSaturation = saturation;
                bestId = id;
            }
        }
        return best;
    }

    private static Optional<ItemStack> getCookedFood(ItemStack input, Level level) {
        if (input.is(RICE)) {
            return Optional.of(new ItemStack(ModItems.COOKED_RICE.get()));
        }
        return findCookedFood(input, level, RecipeType.CAMPFIRE_COOKING)
                .or(() -> findCookedFood(input, level, RecipeType.SMOKING))
                .or(() -> findCookedFood(input, level, RecipeType.SMELTING));
    }

    private static <T extends AbstractCookingRecipe> Optional<ItemStack> findCookedFood(
            ItemStack input, Level level, RecipeType<T> recipeType) {
        SimpleContainer container = new SimpleContainer(single(input));
        return level.getRecipeManager().getRecipeFor(recipeType, container, level)
                .map(recipe -> recipe.assemble(container, level.registryAccess()))
                .filter(result -> !result.isEmpty() && result.isEdible())
                .map(VentiumSkilletCooking::single);
    }

    private static ItemStack single(ItemStack stack) {
        ItemStack copy = stack.copy();
        copy.setCount(1);
        return copy;
    }

    /** Build a native meal from prepared ingredients, applying local nutrition overrides here. */
    public static ItemStack createMeal(List<ItemStack> ingredients) {
        if (ingredients.size() != MAX_INGREDIENTS) {
            return ItemStack.EMPTY;
        }

        double hungerSum = 0.0D;
        float saturationSum = 0.0F;
        int edibleCount = 0;
        boolean berryBrew = false;
        Set<Item> uniqueFoods = new HashSet<>();
        Map<MobEffect, MobEffectInstance> effects = new LinkedHashMap<>();
        List<ItemStack> savedIngredients = new ArrayList<>();

        for (ItemStack ingredient : ingredients) {
            if (ingredient.isEmpty()) {
                return ItemStack.EMPTY;
            }
            savedIngredients.add(single(ingredient));

            if (isStewFlower(ingredient)) {
                SuspiciousEffectHolder flower = SuspiciousEffectHolder.tryGet(ingredient.getItem());
                addEffect(effects, new MobEffectInstance(
                        flower.getSuspiciousEffect(),
                        flower.getEffectDuration() * FLOWER_DURATION_MULTIPLIER));
            }

            FoodProperties food = ingredient.isEdible() ? ingredient.getFoodProperties(null) : null;
            // Borrow bread's nutrition for pasta while retaining the real ingredient and its effects.
            FoodProperties nutrition = isRawPasta(ingredient)
                    ? new ItemStack(Items.BREAD).getFoodProperties(null) : food;
            if (nutrition != null) {
                hungerSum += nutrition.getNutrition();
                if (uniqueFoods.add(ingredient.getItem())) {
                    hungerSum += VARIETY_BONUS;
                }
                saturationSum += nutrition.getSaturationModifier();
                edibleCount++;
            }
            if (food != null) {
                // Match the initial Blue Skies rule: collect effects without rolling their chances.
                for (var effect : food.getEffects()) {
                    addEffect(effects, effect.getFirst());
                }
            }

            if (isDrinkablePotion(ingredient)) {
                PotionUtils.getMobEffects(ingredient).forEach(effect -> addEffect(effects, effect));
            }
            if (isBerryBrew(ingredient)) {
                berryBrew = true;
            }
        }

        int hunger = (int) Math.max(1.0D, hungerSum);
        int uses = Math.max(1, Math.round(hunger / HUNGER_PER_SERVING));
        float saturation = Math.max(MIN_SATURATION,
                edibleCount == 0 ? MIN_SATURATION : saturationSum / edibleCount);
        float durationMultiplier = berryBrew
                ? BERRY_BREW_DURATION_MULTIPLIER : EFFECT_DURATION_MULTIPLIER;
        List<MobEffectInstance> mealEffects = new ArrayList<>();
        for (MobEffectInstance effect : effects.values()) {
            if (effect.getEffect().isInstantenous() && effect.getEffect() != MobEffects.SATURATION) {
                continue;
            }
            int duration = Math.round((float) effect.getDuration() / uses * durationMultiplier);
            mealEffects.add(new MobEffectInstance(effect.getEffect(), duration, effect.getAmplifier()));
        }

        ItemStack result = new ItemStack(SkiesItems.prepared_food);
        FoodPrepUtils.serialize(result.getOrCreateTag(), new PreparedFood(
                savedIngredients, mealEffects, hunger, uses, uses, saturation));
        result.hideTooltipPart(ItemStack.TooltipPart.ADDITIONAL);
        result.setHoverName(Component.translatableWithFallback("item.bsfdcompat.stir_fry", "Stir-Fry")
                .withStyle(style -> style.withItalic(false)));
        result.getOrCreateTag().putInt("CustomModelData", 1);
        return result;
    }

    private static void addEffect(Map<MobEffect, MobEffectInstance> effects,
                                   MobEffectInstance added) {
        MobEffect type = added.getEffect();
        MobEffectInstance existing = effects.get(type);
        if (existing == null) {
            effects.put(type, new MobEffectInstance(type, added.getDuration(), added.getAmplifier()));
            return;
        }

        int duration;
        int amplifier = Math.max(existing.getAmplifier(), added.getAmplifier());
        if (existing.getAmplifier() == added.getAmplifier()) {
            duration = existing.getDuration() + added.getDuration();
        } else {
            MobEffectInstance stronger = existing.getAmplifier() > added.getAmplifier() ? existing : added;
            MobEffectInstance weaker = stronger == existing ? added : existing;
            float ratio = (weaker.getAmplifier() + 1.0F) / (stronger.getAmplifier() + 1.0F);
            duration = (int) (stronger.getDuration() + weaker.getDuration() * ratio);
        }
        effects.put(type, new MobEffectInstance(type, duration, amplifier));
    }
}
