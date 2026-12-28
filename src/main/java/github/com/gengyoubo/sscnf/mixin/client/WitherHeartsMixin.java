package github.com.gengyoubo.sscnf.mixin.client;

import net.minecraft.world.entity.player.Player;
import github.com.gengyoubo.sscnf.client.render.ClientPowerEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "net.minecraft.client.gui.Gui$HeartType")
public abstract class WitherHeartsMixin {
    @Redirect(method = "forPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;hasEffect(Lnet/minecraft/core/Holder;)Z", ordinal = 1))
    private static boolean ssc$hideWitherHearts(Player player, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect) {
        return player.hasEffect(effect) && !ClientPowerEffects.has(player, "shape-shifter-curse:disable_wither_hearts");
    }
}
