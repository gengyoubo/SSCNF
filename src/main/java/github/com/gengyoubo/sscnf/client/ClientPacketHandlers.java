package github.com.gengyoubo.sscnf.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import github.com.gengyoubo.sscnf.client.codex.FormColorSelectMenuV2;
import github.com.gengyoubo.sscnf.client.codex.NormalFormSelectScreen;
import github.com.gengyoubo.sscnf.client.screen.FormUpgradeScreen;
import net.minecraft.resources.ResourceLocation;

import java.util.Set;
import java.util.UUID;

/**
 * Client-only packet side effects.
 *
 * <p>Network packet classes are loaded on the dedicated server too (for registration).
 * Any client-only class referenced directly in a packet's bytecode (for example a
 * {@code Screen} subclass) is therefore loaded during that registration, which throws
 * "Attempted to load class ... for invalid dist DEDICATED_SERVER". Routing the client
 * work through this helper keeps the packet classes free of client references: the
 * packets only contain a deferred {@code invokestatic} into this class, which is never
 * loaded on the server.</p>
 */
// TODO[C-S] Any new server->client packet must route its client-only work through this helper
//   (never reference Minecraft/Screen subclasses directly), or the dedicated server crashes on load.
public final class ClientPacketHandlers {
    public static void startDepthPulse(ResourceLocation shader, net.minecraft.world.phys.Vec3 origin, int ticks, float range) {
        github.com.gengyoubo.sscnf.client.effect.WorldDepthPulse.start(origin, shader, ticks, range);
    }
    public static void markEntity(UUID target, int slotMask, int ticks) {
        github.com.gengyoubo.sscnf.client.effect.EntityMarkers.showTarget(
                Minecraft.getInstance().level, target, slotMask, ticks);
    }
    private ClientPacketHandlers() {
    }

    /** Completed charge tier for the web resource bar (Fabric's {@code ChargePower.renderTier}). */
    public static void setChargeTier(String chargeKey, int tier) {
        ManaClientState.setChargeTier(chargeKey, tier);
    }

    public static void openSelectForm(String targetName, UUID targetUUID) {
        Minecraft.getInstance().setScreen(new NormalFormSelectScreen(
                Component.literal("FormSelectScreen"), targetName, targetUUID));
    }

    public static void openRippleMirror(java.util.List<ResourceLocation> forms) {
        var minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            minecraft.setScreen(new github.com.gengyoubo.sscnf.client.codex.RippleMirrorSelectScreen(
                    minecraft.player.getGameProfile().getName(), minecraft.player.getUUID(), forms));
        }
    }

    public static void openColorMenu() {
        if (FormColorSelectMenuV2.instance == null && Minecraft.getInstance().player != null) {
            Minecraft.getInstance().setScreen(new FormColorSelectMenuV2(
                    Component.literal("text.shape-shifter-curse.config.form_color_select_menu_v2"),
                    Minecraft.getInstance().screen));
        }
    }

    /** Like Fabric, the attuner opens the skill tree directly; refreshes update it in place. */
    public static void openFormAttuner(int level, int maxLevel, String formGroupId,
                                       Set<String> unlockedPerks, String statusKey) {
        ResourceLocation groupId = ResourceLocation.tryParse(formGroupId == null ? "" : formGroupId);
        Set<ResourceLocation> unlocked = new java.util.LinkedHashSet<>();
        if (unlockedPerks != null) for (String perkId : unlockedPerks) {
            ResourceLocation id = ResourceLocation.tryParse(perkId);
            if (id != null) unlocked.add(id);
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen instanceof FormUpgradeScreen open && java.util.Objects.equals(open.formGroupId(), groupId)) {
            open.update(level, unlocked, statusKey);
            return;
        }
        minecraft.setScreen(new FormUpgradeScreen(level, groupId, unlocked, statusKey));
    }

    public static void setInstinct(float value, float rate, boolean visible, boolean locked) {
        InstinctClientState.set(value, rate, visible, locked);
    }

    public static void setItemStores(net.minecraft.nbt.CompoundTag stores) {
        var player = Minecraft.getInstance().player;
        if (player != null) github.com.gengyoubo.sscnf.api.SscApi.currentForm(player)
                .ifPresent(data -> data.setItemStores(stores));
    }

    public static void setBatAttachState(UUID playerId, BlockPos pos, Direction side) {
        github.com.gengyoubo.sscnf.power.BatAttachService.applyClientState(
                playerId, Minecraft.getInstance().level, pos, side);
    }

    public static void applyForcedSneaking(int entityId, boolean forced) {
        var level = Minecraft.getInstance().level;
        if (level == null || !(level.getEntity(entityId) instanceof net.minecraft.world.entity.player.Player player)) {
            return;
        }
        github.com.gengyoubo.sscnf.power.MovementPowerService.applySyncedForcedSneaking(player, forced);
    }

    public static void setTransformState(int entityId, boolean transforming,
                                         String startFormId, String endFormId) {
        TransformClientState.apply(entityId, transforming, startFormId, endFormId);
    }

    public static void applyMovementLock(int noMoveTicks, int noJumpTicks) {
        TransformClientState.applyMovementLock(noMoveTicks, noJumpTicks);
    }

    /** Plays the vanilla totem activation animation for a virtual totem stack. */
    public static void displayTotem(net.minecraft.world.item.ItemStack stack) {
        if (!stack.isEmpty()) {
            Minecraft.getInstance().gameRenderer.displayItemActivation(stack);
        }
    }
}
