package github.com.gengyoubo.sscnf.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.HitResult;
import github.com.gengyoubo.sscnf.entity.TransformativeDeerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Lets a right click reach a deer spirit, which the attack and mining crosshair ignores. */
@Mixin(Minecraft.class)
public abstract class DeerInteractionMixin {
    @Shadow public HitResult hitResult;
    @Shadow public MultiPlayerGameMode gameMode;
    @Shadow public abstract Entity getCameraEntity();
    @Shadow public abstract net.minecraft.client.DeltaTracker getTimer();
    @Shadow public net.minecraft.client.player.LocalPlayer player;
    @Unique private HitResult ssc$crosshair;
    @Unique private HitResult ssc$useTarget;

    @Inject(method = "startUseItem", at = @At("HEAD"))
    private void ssc$targetDeer(CallbackInfo ci) {
        ssc$useTarget = null;
        Entity camera = getCameraEntity();
        if (hitResult == null || camera == null || gameMode == null || player == null) return;
        double reach = player.entityInteractionRange();
        HitResult target = TransformativeDeerEntity.interactionTarget(camera,
                camera.getEyePosition(getTimer().getGameTimeDeltaPartialTick(true)), hitResult, reach);
        if (target == hitResult) return;
        ssc$crosshair = hitResult;
        ssc$useTarget = target;
        hitResult = target;
    }

    @Inject(method = "startUseItem", at = @At("RETURN"))
    private void ssc$restoreCrosshair(CallbackInfo ci) {
        if (ssc$useTarget != null && hitResult == ssc$useTarget) hitResult = ssc$crosshair;
        ssc$useTarget = null;
        ssc$crosshair = null;
    }
}
