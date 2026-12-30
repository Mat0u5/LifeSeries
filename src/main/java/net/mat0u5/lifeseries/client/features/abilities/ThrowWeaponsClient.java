package net.mat0u5.lifeseries.client.features.abilities;

import net.mat0u5.lifeseries.network.packets.simple.SimplePackets;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.utils.other.OtherUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.weapons.ThrownWeaponManager;
import net.mat0u5.matlib.client.render.RenderUtils;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public class ThrowWeaponsClient {
	private static final long TICK_NANOS = 50_000_000L;
	private static final int MIN_PULL_TICKS = 3;
	private static final Vector3f AXE_OFFSET = new Vector3f(0.012F, 0.156F, 0.031F);
	private static final Quaternionf AXE_ROTATION = new Quaternionf().rotationX(rad(38.7F));
	private static final Vector3f SWORD_OFFSET = new Vector3f(-0.487F+0.3F, 0.276F-0.05F, -0.208F+0.1F);
	private static final Quaternionf SWORD_ROTATION = new Quaternionf().rotationXYZ(rad(7.0F), rad(-16.0F), rad(-80.0F));
	private static final Vector3f ARM_POSE = new Vector3f(rad(-18.12F), rad(-16.5441F), rad(42.464F));

	private record Pull(long start, InteractionHand hand, int slot, Item item) {}
	private record Cooldown(int remainingTicks, int totalTicks, boolean paused, long receivedAt) {}

	private static final Map<LivingEntity, Pull> pulls = new WeakHashMap<>();
	private static final Map<Abilities, Cooldown> cooldowns = new HashMap<>();
	private static boolean attackHeldSinceThrow;

	private static float rad(float degrees) {
		return degrees * Mth.DEG_TO_RAD;
	}

	public static void onCooldownPayload(List<String> payload) {
		try {
			cooldowns.put(Abilities.valueOf(payload.get(0)), new Cooldown(Integer.parseInt(payload.get(1)), Integer.parseInt(payload.get(2)), Boolean.parseBoolean(payload.get(3)), System.nanoTime()));
		} catch (Exception ignored) {}
	}

	public static void onKeyPress() {
		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;
		KeyMapping keyAttack = client.options.keyAttack;
		if (!keyAttack.isDown()) attackHeldSinceThrow = false;
		if (player == null || getCharge(player) < 1 || RenderUtils.getScreen() != null || !keyAttack.consumeClick()) return;
		while (keyAttack.consumeClick()) {}
		SimplePackets.THROW_WEAPON.sendToServer();
		attackHeldSinceThrow = true;

		InteractionHand hand = player.getUsedItemHand();
		if (ThrownWeaponManager.getChargingHand(player) != hand || ThrownWeaponManager.hasShieldInOtherHand(player, hand)) return;
		KeyMapping keyUse = client.options.keyUse;
		keyUse.setDown(false);
		if (keyUse.isDown()) {
			keyUse.setDown(true);
		}
	}

	public static boolean shouldCancelAttack() {
		return attackHeldSinceThrow;
	}

	private static float getCharge(LivingEntity entity) {
		InteractionHand hand = ThrownWeaponManager.getChargingHand(entity);
		if (hand == null) {
			pulls.remove(entity);
			return 0;
		}
		ItemStack stack = entity.getItemInHand(hand);
		int slot = entity instanceof Player player ? ThrownWeaponManager.getSelectedSlot(player) : 0;
		long now = System.nanoTime();
		long useStart = now - entity.getTicksUsingItem() * TICK_NANOS;
		Pull pull = pulls.get(entity);
		if (pull == null || pull.hand() != hand || pull.slot() != slot || pull.item() != stack.getItem()) {
			pull = new Pull(now, hand, slot, stack.getItem());
		}
		else if (pull.start() < useStart - 3*TICK_NANOS) {
			pull = new Pull(useStart, hand, slot, stack.getItem());
		}
		pulls.put(entity, pull);
		int pullTicks = Math.max(MIN_PULL_TICKS, ThrownWeaponManager.getSyncedChargeTicks(stack));
		return OtherUtils.clamp((now - pull.start()) / ((float) (pullTicks*TICK_NANOS)), 0, 1);
	}

	private static float getPullProgress(LivingEntity entity) {
		float charge = getCharge(entity);
		return 1 - (1 - charge) * (1 - charge);
	}

	public static void renderCooldown(GuiGraphicsExtractor graphics, int x, int y, Player player, ItemStack stack) {
		if (player != Minecraft.getInstance().player || !ThrownWeaponManager.isThrowableWeapon(stack)) return;
		Cooldown cooldown = cooldowns.get(ThrownWeaponManager.isAxe(stack) ? Abilities.THROW_AXES : Abilities.THROW_SWORDS);
		if (cooldown == null || cooldown.totalTicks() <= 0) return;

		float elapsedTicks = cooldown.paused() ? 0 : (System.nanoTime() - cooldown.receivedAt()) /((float) TICK_NANOS) ;
		float remaining = OtherUtils.clamp((cooldown.remainingTicks()-elapsedTicks) / cooldown.totalTicks(), 0, 1);
		if (remaining <= 0) return;

		//? if <= 1.21.5 {
		/*graphics.pose().pushPose();
		graphics.pose().translate(0, 0, 300);
		*///?}
		graphics.fill(x, y + Mth.floor(16 * (1 - remaining)), x + 16, y + 16, 0x7FFFFFFF); // Same as vanilla
		//? if <= 1.21.5
		//graphics.pose().popPose();
	}

	public static void reset() {
		cooldowns.clear();
		attackHeldSinceThrow = false;
	}

	public static boolean isRightArm(LivingEntity entity, InteractionHand hand) {
		return (hand == InteractionHand.MAIN_HAND) == (entity.getMainArm() == HumanoidArm.RIGHT);
	}

	public static void applyFirstPersonPull(PoseStack poseStack, InteractionHand hand) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null || ThrownWeaponManager.getChargingHand(player) != hand) return;
		float progress = getPullProgress(player);
		if (progress <= 0) return;
		boolean axe = ThrownWeaponManager.isAxe(player.getItemInHand(hand));
		Vector3f offset = axe ? AXE_OFFSET : SWORD_OFFSET;
		Quaternionf rotation = new Quaternionf().slerp(axe ? AXE_ROTATION : SWORD_ROTATION, progress);
		int invert = 1;
		if (!isRightArm(player, hand)) {
			invert = -1;
			rotation.set(rotation.x, -rotation.y, -rotation.z, rotation.w);
		}
		poseStack.translate(invert * offset.x * progress, offset.y * progress, offset.z * progress);
		//? if <= 26.2 {
		/*poseStack.mulPose(rotation);
		*///?} else {
		poseStack.rotate(rotation);
		//?}
	}

	public static void posePullingArm(HumanoidModel<?> model, LivingEntity entity) {
		float progress = getPullProgress(entity);
		InteractionHand hand = ThrownWeaponManager.getChargingHand(entity);
		if (progress <= 0 || hand == null) return;
		poseArm(model, entity, hand, progress);
	}

	public static void poseArm(HumanoidModel<?> model, LivingEntity entity, InteractionHand hand, float progress) {
		boolean right = isRightArm(entity, hand);
		ModelPart arm = right ? model.rightArm : model.leftArm;
		int invert = right ? 1 : -1;
		arm.xRot = Mth.lerp(progress, arm.xRot, ARM_POSE.x);
		arm.yRot = Mth.lerp(progress, arm.yRot, invert * ARM_POSE.y);
		arm.zRot = Mth.lerp(progress, arm.zRot, invert * ARM_POSE.z);
	}
}
