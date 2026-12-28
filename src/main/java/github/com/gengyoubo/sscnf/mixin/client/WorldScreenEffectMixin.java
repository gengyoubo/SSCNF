package github.com.gengyoubo.sscnf.mixin.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import github.com.gengyoubo.sscnf.client.effect.WorldScreenEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Draws world-space screen effects after the world and hand, but still below the HUD. */
@Mixin(GameRenderer.class)
public abstract class WorldScreenEffectMixin {
    @Inject(method = "render(Lnet/minecraft/client/DeltaTracker;Z)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/GameRenderer;renderLevel(Lnet/minecraft/client/DeltaTracker;)V",
            shift = At.Shift.AFTER))
    private void ssc$renderWorldEffects(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo ci) {
        WorldScreenEffects.renderAfterLevel(deltaTracker.getGameTimeDeltaPartialTick(true));
    }
}
