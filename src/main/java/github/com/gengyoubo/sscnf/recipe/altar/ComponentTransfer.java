package github.com.gengyoubo.sscnf.recipe.altar;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;

/**
 * Copies data components (for example enchantments) from one altar ingredient onto the result.
 * This is the 1.21 form of the Forge recipes' {@code transfer_nbt}.
 *
 * @param ingredient index of the source in the recipe's ingredient list
 * @param all        copy every changed component; otherwise only {@code components}
 */
public record ComponentTransfer(int ingredient, boolean all, List<DataComponentType<?>> components) {
    public static final Codec<ComponentTransfer> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(0, 8).optionalFieldOf("index", 0).forGetter(ComponentTransfer::ingredient),
            Codec.BOOL.optionalFieldOf("transfer_all", true).forGetter(ComponentTransfer::all),
            DataComponentType.PERSISTENT_CODEC.listOf().optionalFieldOf("components", List.of())
                    .forGetter(ComponentTransfer::components)
    ).apply(instance, ComponentTransfer::new));

    public ComponentTransfer {
        components = List.copyOf(components);
    }

    void apply(ItemStack source, ItemStack result) {
        if (all) {
            result.applyComponents(source.getComponentsPatch());
            return;
        }
        for (DataComponentType<?> type : components) copy(type, source, result);
    }

    private static <T> void copy(DataComponentType<T> type, ItemStack source, ItemStack result) {
        Optional<? extends T> value = source.getComponentsPatch().get(type);
        // Null means the source never changed this component, so the result keeps its own.
        if (value != null && value.isPresent()) result.set(type, value.get());
    }
}
