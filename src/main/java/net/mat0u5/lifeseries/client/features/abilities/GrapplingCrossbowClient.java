package net.mat0u5.lifeseries.client.features.abilities;

import net.mat0u5.lifeseries.entity.grapplinghook.GrapplingHook;
import net.mat0u5.lifeseries.network.packets.simple.SimplePackets;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.InBetweenManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.GrapplingCrossbowAbility;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.template.ChargeAbility;
import net.mat0u5.matlib.client.render.RenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

//? if >= 26.3
import net.minecraft.world.item.component.SwingAnimation;

public class GrapplingCrossbowClient {
	private static final int HOOK_DELAY = 10; // Prevent desyncs
	private static final double START_BOOST = 1.6;
	private static final double LOOK_ACCELERATION = 0.12; // Added every tick while swinging
	private static final double PULL_IN_SPEED = 0.3; // Rope gets shorted by this amount of blocks per tick.
	private static final double MIN_ROPE_LENGTH = 4;

	@Nullable
	private static GrapplingHook hook;
	private static boolean isSwinging;
	private static double ropeLength;
	private static int delayTicks;

	public static boolean canBeUsed(LocalPlayer player) {
		return AbilityChargesClient.hasAbility(Abilities.GRAPPLING_CROSSBOW) && GrapplingCrossbowAbility.holdsCrossbow(player) && !player.isSpectator() && !InBetweenManager.isInInBetween(player);
	}

	public static void onKeyPress() {
		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;
		if (player == null || RenderUtils.getScreen() != null || player.isUsingItem() || !canBeUsed(player)) return;
		while (client.options.keyAttack.consumeClick()) {
			onClick(player);
		}
	}

	private static void onClick(LocalPlayer player) {
		if (hook == null && (delayTicks > 0 || !AbilityChargesClient.hasCharge(Abilities.GRAPPLING_CROSSBOW))) return;
		SimplePackets.GRAPPLING_TRIGGER.sendToServer();
		swingHand(player);
		if (hook == null) delayTicks = HOOK_DELAY;
		if (hook == null || !hook.isHooked()) return;
		if (isSwinging || hook.getHookedIn() != null || player.isPassenger()) {
			hook.discard();
			hook = null;
			isSwinging = false;
			return;
		}
		if (!ChargeAbility.hasEnoughFood(player)) return; // The server removes the hook
		isSwinging = true;
		ropeLength = ropeOrigin(player).distanceTo(hook.position());
		player.setDeltaMovement(player.getDeltaMovement().add(player.getLookAngle().scale(START_BOOST)));
		player.setOnGround(false);
	}

	public static boolean shouldCancelClick() {
		LocalPlayer player = Minecraft.getInstance().player;
		return player != null && canBeUsed(player);
	}

	private static void swingHand(LocalPlayer player) {
		//? if <= 26.2 {
		/*player.swing(InteractionHand.MAIN_HAND);
		*///?} else {
		player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, false);
		//?}
	}

	public static void tick(LocalPlayer player) {
		List<GrapplingHook> closeHooks = player.level().getEntitiesOfClass(GrapplingHook.class, player.getBoundingBox().inflate(GrapplingCrossbowAbility.RANGE.get() + 20), entity -> entity.getPlayerOwner() == player);
		hook = closeHooks.isEmpty() ? null : closeHooks.get(0);
		delayTicks = hook != null ? 0 : Math.max(0, delayTicks - 1);
		if (hook == null || !hook.isHooked()) {
			isSwinging = false;
		}
	}

	private static Vec3 ropeOrigin(LocalPlayer player) {
		return player.getBoundingBox().getCenter();
	}

	public static void onTickHookMotion(LocalPlayer player) {
		if (hook == null || !hook.isHooked()) return;
		Vec3 anchor = hook.position();
		Vec3 pos = ropeOrigin(player);
		Vec3 movement = player.getDeltaMovement();
		double maxLength = Math.max(GrapplingCrossbowAbility.RANGE.get(), pos.distanceTo(anchor));
		if (isSwinging) {
			ropeLength = Math.max(MIN_ROPE_LENGTH, Math.min(ropeLength, pos.distanceTo(anchor)) - PULL_IN_SPEED);
			maxLength = ropeLength;
			movement = movement.add(player.getLookAngle().scale(LOOK_ACCELERATION));
		}
		Vec3 next = pos.add(movement).subtract(anchor);
		if (next.length() > maxLength) {
			movement = anchor.add(next.normalize().scale(maxLength)).subtract(pos);
		}
		player.setDeltaMovement(movement);
	}

	public static void reset() {
		hook = null;
		isSwinging = false;
	}
}
