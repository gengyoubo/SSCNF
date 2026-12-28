package github.com.gengyoubo.sscnf.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import github.com.gengyoubo.sscnf.registry.ModRecipeSerializers;

import java.util.stream.IntStream;
import java.util.stream.Stream;

/** An enchanted book holding one enchantment at any level; NeoForge's component ingredient only matches exact levels. */
public record StoredEnchantmentIngredient(Holder<Enchantment> enchantment) implements ICustomIngredient {
    public static final MapCodec<StoredEnchantmentIngredient> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Enchantment.CODEC.fieldOf("enchantment").forGetter(StoredEnchantmentIngredient::enchantment)
    ).apply(instance, StoredEnchantmentIngredient::new));

    @Override
    public boolean test(ItemStack stack) {
        return stack.is(Items.ENCHANTED_BOOK) && stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS,
                ItemEnchantments.EMPTY).getLevel(enchantment) > 0;
    }

    @Override
    public Stream<ItemStack> getItems() {
        return IntStream.rangeClosed(enchantment.value().getMinLevel(), enchantment.value().getMaxLevel())
                .mapToObj(level -> EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchantment, level)));
    }

    @Override public boolean isSimple() { return false; }
    @Override public IngredientType<?> getType() { return ModRecipeSerializers.STORED_ENCHANTMENT.get(); }
}
