package github.com.gengyoubo.sscnf.integration.jei;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Example stacks for the recipe page; the recipe's own ingredients are never changed. */
final class AltarIngredientExamples {
    private AltarIngredientExamples() { }

    /** Each slot starts at a different item, showing that one tag's items can be mixed. */
    static List<ItemStack> forSlot(Ingredient ingredient, int index) {
        List<ItemStack> examples = new ArrayList<>(List.of(ingredient.getItems()));
        Collections.rotate(examples, -index);
        return examples;
    }
}
