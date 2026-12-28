package github.com.gengyoubo.sscnf.recipe.altar;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import github.com.gengyoubo.sscnf.items.MorphScaleItems;
import github.com.gengyoubo.sscnf.registry.ModRecipeSerializers;

import java.util.Optional;

/** Fabric's built-in altar recipes: marks one item as morph-scale food or equipment, keeping its components. */
public record AltarMarkRecipe(boolean food, Ingredient catalyst, int time, int fuel) implements AltarRecipe {
    private String marker() {
        return food ? MorphScaleItems.FOOD_MARKER_KEY : MorphScaleItems.MARKER_KEY;
    }

    /** The only occupied grid slot, or -1. */
    private static int onlySlot(AltarInput inv) {
        int slot = -1;
        for (int i = 0; i < 9; i++) {
            if (inv.getItem(i).isEmpty()) continue;
            if (slot >= 0) return -1;
            slot = i;
        }
        return slot;
    }

    @Override
    public boolean matches(AltarInput inv, Level level) {
        ItemStack core = inv.getItem(9);
        if (catalyst.isEmpty() ? !core.isEmpty() : !catalyst.test(core)) return false;
        int slot = onlySlot(inv);
        if (slot < 0) return false;
        ItemStack stack = inv.getItem(slot);
        if (food) {
            return stack.has(DataComponents.FOOD)
                    && !stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getBoolean(marker());
        }
        return !MorphScaleItems.hasUpgradeMarker(stack);
    }

    @Override
    public ItemStack assemble(AltarInput inv, HolderLookup.Provider registries) {
        int slot = onlySlot(inv);
        return slot < 0 ? ItemStack.EMPTY : mark(inv.getItem(slot).copyWithCount(1));
    }

    private ItemStack mark(ItemStack stack) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean(marker(), true));
        return stack;
    }

    /** Example input for recipe viewers. */
    public ItemStack exampleInput() {
        return new ItemStack(food ? Items.APPLE : Items.DIAMOND_CHESTPLATE);
    }

    @Override public ItemStack getResultItem(HolderLookup.Provider registries) { return mark(exampleInput()); }
    @Override public NonNullList<Ingredient> getIngredients() { return NonNullList.of(Ingredient.EMPTY, Ingredient.of(exampleInput())); }
    @Override public boolean isSpecial() { return true; }
    @Override public int getRecipeTime() { return time; }
    @Override public int getFuelCost() { return fuel; }
    @Override public Ingredient getCatalyst() { return catalyst; }
    @Override public boolean canCraft(Player player) { return true; }
    @Override public boolean canCraftInDimensions(int width, int height) { return true; }
    @Override public RecipeSerializer<?> getSerializer() { return ModRecipeSerializers.ALTAR_MARK.get(); }
    @Override public RecipeType<?> getType() { return ModRecipeSerializers.ALTAR_SHAPELESS_TYPE.get(); }

    public static final class Serializer implements RecipeSerializer<AltarMarkRecipe> {
        private static final MapCodec<AltarMarkRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.BOOL.optionalFieldOf("food", false).forGetter(AltarMarkRecipe::food),
                Ingredient.CODEC_NONEMPTY.optionalFieldOf("catalyst")
                        .forGetter(recipe -> Optional.of(recipe.catalyst).filter(item -> !item.isEmpty())),
                Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("time", 200).forGetter(AltarMarkRecipe::time),
                Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("fuel_cost", 1).forGetter(AltarMarkRecipe::fuel)
        ).apply(instance, (food, catalyst, time, fuel) ->
                new AltarMarkRecipe(food, catalyst.orElse(Ingredient.EMPTY), time, fuel)));

        @Override public MapCodec<AltarMarkRecipe> codec() { return CODEC; }
        @Override public StreamCodec<RegistryFriendlyByteBuf, AltarMarkRecipe> streamCodec() {
            return ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());
        }
    }
}
