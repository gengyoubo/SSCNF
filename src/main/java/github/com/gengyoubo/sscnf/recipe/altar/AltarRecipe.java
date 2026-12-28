package github.com.gengyoubo.sscnf.recipe.altar;

import net.minecraft.world.Container;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;

public interface AltarRecipe extends Recipe<AltarInput> {
    int getRecipeTime();
    int getFuelCost();
    default int getTotalFuelCost() { return -1; }
    default int fuelUsage(int progress) {
        int total = getTotalFuelCost();
        if (total < 0) return getFuelCost();
        return (int) (((long) (progress + 1) * total / getRecipeTime())
                - ((long) progress * total / getRecipeTime()));
    }
    /** Every fuel unit one craft burns, whichever way the recipe states it. */
    default int totalFuelUsage() {
        return getTotalFuelCost() >= 0 ? getTotalFuelCost() : getFuelCost() * getRecipeTime();
    }
    /** Advancement the last user must have, or null. */
    default net.minecraft.resources.ResourceLocation getRequiredAdvancement() { return null; }
    Ingredient getCatalyst();
    boolean canCraft(net.minecraft.world.entity.player.Player player);
}
