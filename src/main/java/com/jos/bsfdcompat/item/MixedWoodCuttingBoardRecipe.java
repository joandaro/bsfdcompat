package com.jos.bsfdcompat.item;

import com.google.gson.JsonObject;
import com.jos.bsfdcompat.block.CuttingBoardWood;
import com.jos.bsfdcompat.registry.CuttingBoardRegistry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;

/** The general recipe yields a Delight board, except where a matching-wood recipe applies. */
public final class MixedWoodCuttingBoardRecipe extends ShapedRecipe {
    private MixedWoodCuttingBoardRecipe(ShapedRecipe recipe) {
        super(recipe.getId(), recipe.getGroup(), CraftingBookCategory.MISC,
                recipe.getRecipeWidth(), recipe.getRecipeHeight(), recipe.getIngredients(),
                recipe.getResultItem(RegistryAccess.EMPTY).copy());
    }

    @Override
    public boolean matches(CraftingContainer grid, Level level) {
        return super.matches(grid, level) && CuttingBoardWood.matchingWood(grid) == null;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return CuttingBoardRegistry.MIXED_CUTTING_BOARD.get();
    }

    public static final class Serializer implements RecipeSerializer<MixedWoodCuttingBoardRecipe> {
        @Override
        public MixedWoodCuttingBoardRecipe fromJson(ResourceLocation id, JsonObject json) {
            return new MixedWoodCuttingBoardRecipe(RecipeSerializer.SHAPED_RECIPE.fromJson(id, json));
        }

        @Override
        public MixedWoodCuttingBoardRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            return new MixedWoodCuttingBoardRecipe(RecipeSerializer.SHAPED_RECIPE.fromNetwork(id, buffer));
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, MixedWoodCuttingBoardRecipe recipe) {
            RecipeSerializer.SHAPED_RECIPE.toNetwork(buffer, recipe);
        }
    }
}
