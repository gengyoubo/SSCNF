package github.com.gengyoubo.sscnf.other.loot;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import github.com.gengyoubo.sscnf.util.PotionComponents;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import github.com.gengyoubo.sscnf.ShapeShifterCurseNeoForge;
import github.com.gengyoubo.sscnf.registry.ModPotions;

/**
 * Witches and evokers killed by a player may drop the splash familiar-fox potion, matching Fabric.
 * It has no recipe, and the snow-fox potion is brewed from it.
 */
@net.neoforged.fml.common.EventBusSubscriber(modid = ShapeShifterCurseNeoForge.MOD_ID)
public final class FamiliarPotionLootEvents {
    private static final float DROP_PROBABILITY = 0.35F;

    private FamiliarPotionLootEvents() {
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity instanceof Witch || entity instanceof Evoker)
                || !(event.getSource().getEntity() instanceof ServerPlayer)
                || entity.getRandom().nextFloat() >= DROP_PROBABILITY) {
            return;
        }
        event.getDrops().add(new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(),
                PotionComponents.setPotion(new ItemStack(Items.SPLASH_POTION), ModPotions.TO_FAMILIAR_FOX)));
    }
}
