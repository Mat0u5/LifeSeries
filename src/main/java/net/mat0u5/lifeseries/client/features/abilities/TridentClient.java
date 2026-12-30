package net.mat0u5.lifeseries.client.features.abilities;

import net.mat0u5.lifeseries.utils.other.OtherUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mat0u5.lifeseries.client.entity.grapplinghook.GrapplingHookRenderer;
import net.mat0u5.lifeseries.network.packets.simple.SimplePackets;
import net.mat0u5.lifeseries.registries.EffectRegistry;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.InBetweenManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.TridentAbility;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.template.ChargeAbility;
import net.mat0u5.matlib.client.MatLibClient;
import net.mat0u5.matlib.client.render.RenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

//? if <= 1.21.6 {
/*import net.minecraft.client.renderer.MultiBufferSource;
*///?} else {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
//?}

public class TridentClient {
	private static final int OUTLINE_COLOR = 0xB7FFFE;
	private static final int[][] OUTLINE_ORDER_A = {{0, 16}, {1, 16}, {2, 15}, {3, 14}, {4, 13}, {5, 12}, {6, 11}, {7, 10}, {8, 9}, {9, 9}, {10, 9}, {11, 9}, {12, 9}, {13, 8}, {14, 7}, {15, 6}, {15, 5}, {14, 4}, {14, 3}, {14, 2}};
	private static final int[][] OUTLINE_ORDER_B = {{-1, 15}, {-1, 14}, {0, 13}, {1, 12}, {2, 11}, {3, 10}, {4, 9}, {5, 8}, {6, 7}, {6, 6}, {6, 5}, {6, 4}, {6, 3}, {7, 2}, {8, 1}, {9, 0}, {10, 0}, {11, 1}, {12, 1}, {13, 1}};
	private static final long TICK_NANOS = 50_000_000L;
	private static final double SPIN_DEGREES_PER_SECOND = 1600;
	private static final float FIRST_PERSON_SPIN_SCALE = 0.5f;
	private static final float FIRST_PERSON_SPIN_Y = -0.3f;
	private static final float FIRST_PERSON_SPIN_DEPTH = 1.5f;
	private static final float THIRD_PERSON_SPIN_DISTANCE = 1;
	private static final double TRIDENT_LEAD_START = 1.6;
	private static final double PULL_MAX_SPEED = 1.6;
	private static final double PULL_SPEED_PER_BLOCK = 0.4;
	private static final double PULL_STOP_DISTANCE = 1.5;
	private static final int MAX_PULL_TICKS = 40;
	private static final long START = System.nanoTime();

	private record LeadLine(int ownerId, boolean landed) {}
	private static final Map<Integer, LeadLine> leads = new HashMap<>();
	private static final Map<Integer, Long> spinEnds = new HashMap<>();
	private static long cooldownStart = -1;
	private static long cooldownEnd = -1;
	private static int pullTridentId = -1;
	private static int pullTicks;

	private static boolean hasTridentAbility() {
		return AbilityChargesClient.hasAbility(Abilities.TRIDENT);
	}

	public static void onLeadsPayload(List<String> payload) {
		leads.clear();
		for (String lead : payload) {
			try {
				String[] parts = lead.split(":");
				leads.put(Integer.parseInt(parts[0]), new LeadLine(Integer.parseInt(parts[1]), Boolean.parseBoolean(parts[2])));
			} catch (Exception ignored) {}
		}
	}

	public static void onSpinPayload(List<String> payload) {
		try {
			int entityId = Integer.parseInt(payload.get(0));
			int ticks = Integer.parseInt(payload.get(1));
			long now = timeSinceStart();
			spinEnds.values().removeIf(end -> end <= now);
			if (ticks > 0) {
				spinEnds.put(entityId, now + ticks * TICK_NANOS);
			}
			else {
				spinEnds.remove(entityId);
			}
		} catch (Exception ignored) {}
	}

	public static void onCooldownPayload(List<String> payload) {
		try {
			setCooldown(Integer.parseInt(payload.get(0)), Integer.parseInt(payload.get(1)), Integer.parseInt(payload.get(2)));
		} catch (Exception ignored) {}
	}

	private static void setCooldown(int spinTicks, int remainingTicks, int totalTicks) {
		long now = timeSinceStart();
		if (spinTicks > 0) {
			cooldownStart = now + spinTicks * TICK_NANOS;
			cooldownEnd = cooldownStart + totalTicks * TICK_NANOS;
		}
		else if (remainingTicks > 0) {
			cooldownStart = now - (totalTicks - remainingTicks) * TICK_NANOS;
			cooldownEnd = now + remainingTicks * TICK_NANOS;
		}
		else {
			cooldownStart = -1;
			cooldownEnd = -1;
		}
	}

	private static boolean canStartSpinning() {
		return cooldownEnd < 0 || timeSinceStart() >= cooldownEnd;
	}

	public static boolean isSpinning(Entity entity) {
		Long endTime = spinEnds.get(entity.getId());
		return endTime != null && endTime > timeSinceStart();
	}

	public static void onKeyPress() {
		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;
		if (player == null) return;
		if (RenderUtils.getScreen() != null || player.isSpectator() || !hasTridentAbility() || InBetweenManager.isInInBetween(player)) return;

		boolean spinning = isSpinning(player);
		if (TridentAbility.isHoldingTrident(player) && !player.isUsingItem() && (spinning || canStartSpinning())) {
			while (client.options.keyAttack.consumeClick()) {
				if (isSpinning(player)) {
					stopSpin(player);
				}
				else if (canStartSpinning()) {
					startSpin(player);
				}
			}
		}

		if (pullTridentId < 0 && player.getMainHandItem().isEmpty()) {
			ThrownTrident trident = getThrownTrident(player);
			if (trident == null || !client.options.keyUse.consumeClick()) return;
			while (client.options.keyUse.consumeClick()) {}
			SimplePackets.TRIDENT_PULL_TRIGGER.sendToServer();
			if (EffectRegistry.hasStickyFeet(player) || player.isPassenger() || !ChargeAbility.hasEnoughFood(player)) {
				return;
			}
			pullTicks = 0;
			pullTridentId = trident.getId();
		}
	}

	public static boolean shouldCancelAttack() {
		LocalPlayer player = Minecraft.getInstance().player;
		return player != null && isSpinning(player);
	}

	private static void startSpin(LocalPlayer player) {
		SimplePackets.TRIDENT_SPIN_TRIGGER.sendToServer();
		spinEnds.put(player.getId(), timeSinceStart() + TridentAbility.SPIN_TICKS * TICK_NANOS);
		setCooldown(TridentAbility.SPIN_TICKS, TridentAbility.COOLDOWN.get(), TridentAbility.COOLDOWN.get());
	}

	private static void stopSpin(LocalPlayer player) {
		SimplePackets.TRIDENT_SPIN_TRIGGER.sendToServer();
		spinEnds.remove(player.getId());
		setCooldown(0, TridentAbility.COOLDOWN.get(), TridentAbility.COOLDOWN.get());
	}

	@Nullable
	private static ThrownTrident getThrownTrident(LocalPlayer player) {
		for (Map.Entry<Integer, LeadLine> entry : leads.entrySet()) {
			if (entry.getValue().ownerId() != player.getId() || !entry.getValue().landed()) continue;
			if (player.level().getEntity(entry.getKey()) instanceof ThrownTrident trident && trident.distanceTo(player) <= TridentAbility.PULL_RANGE.get()) {
				return trident;
			}
		}
		return null;
	}

	public static void pullToTridentMotion(LocalPlayer player) {
		if (pullTridentId < 0) return;
		Entity tridentEntity = player.level().getEntity(pullTridentId);
		Vec3 offset = tridentEntity == null ? Vec3.ZERO : tridentEntity.position().subtract(player.getBoundingBox().getCenter());
		double distance = offset.length();
		if (tridentEntity == null || !leads.containsKey(pullTridentId) || !hasTridentAbility() || distance < PULL_STOP_DISTANCE || ++pullTicks > MAX_PULL_TICKS) {
			if (tridentEntity != null) {
				player.setDeltaMovement(player.getDeltaMovement().scale(0.5));
			}
			pullTridentId = -1;
			return;
		}
		player.setDeltaMovement(offset.scale(Math.min(PULL_MAX_SPEED, distance * PULL_SPEED_PER_BLOCK) / distance));
		player.setOnGround(false);
	}

	@Nullable
	public static Vec3[] getLead(ThrownTrident trident, float partialTicks) {
		LeadLine lead = leads.get(trident.getId());
		if (lead == null) return null;
		if (!(trident.level().getEntity(lead.ownerId()) instanceof Player owner)) return null;
		float yRotation = Mth.lerp(partialTicks, trident.yRotO, trident.getYRot()) *Mth.DEG_TO_RAD;
		float xRotation = Mth.lerp(partialTicks, trident.xRotO, trident.getXRot()) *Mth.DEG_TO_RAD;
		Vec3 start = new Vec3(Mth.sin(yRotation) * Mth.cos(xRotation), Mth.sin(xRotation), Mth.cos(yRotation) * Mth.cos(xRotation)).scale(-TRIDENT_LEAD_START).subtract(0, 0.25, 0);
		Vec3 offset = GrapplingHookRenderer.getLineOriginOffset(owner, owner.getMainArm(), trident.getPosition(partialTicks).add(start), partialTicks);
		return new Vec3[]{start, offset};
	}

	public static void renderOutline(GuiGraphicsExtractor graphics, int x, int y, Player player, ItemStack stack) {
		if (!MatLibClient.isClientPlayer(player.getUUID()) || !hasTridentAbility()) return;
		if (!(stack.getItem() instanceof TridentItem)) return;
		float progress = calculateOutlineProgress();
		//? if <= 1.21.5 {
		/*graphics.pose().pushPose();
		graphics.pose().translate(0, 0, 180); // Between the item and its durability bar
		*///?}
		int pixels = OUTLINE_ORDER_A.length + OUTLINE_ORDER_B.length;
		for (int i = 0; i < pixels; i++) {
			float alpha = OtherUtils.clamp(progress * pixels - i, 0, 1);
			if (alpha <= 0) break;
			int[] pixel = (i % 2 == 0 ? OUTLINE_ORDER_A : OUTLINE_ORDER_B)[i / 2];
			graphics.fill(x + pixel[0], y + pixel[1], x + pixel[0] + 1, y + pixel[1] + 1, (Math.round(alpha * 255) << 24) | OUTLINE_COLOR);
		}
		//? if <= 1.21.5
		//graphics.pose().popPose();
	}

	private static float calculateOutlineProgress() {
		long now = timeSinceStart();
		if (cooldownEnd < 0 || now >= cooldownEnd || now < cooldownStart) return 1;
		return OtherUtils.clamp((float) (now - cooldownStart) / (cooldownEnd - cooldownStart), 0, 1);
	}

	public static boolean isSpinningWithHand(LivingEntity entity, boolean mainHand) {
		return mainHand && entity.getMainHandItem().getItem() instanceof TridentItem && isSpinning(entity);
	}

	public static void applyFirstPersonSpin(PoseStack poseStack) {
		poseStack.translate(0, FIRST_PERSON_SPIN_Y, -FIRST_PERSON_SPIN_DEPTH);
		poseStack.scale(FIRST_PERSON_SPIN_SCALE, FIRST_PERSON_SPIN_SCALE, FIRST_PERSON_SPIN_SCALE);
	}

	public static void applyThirdPersonSpin(PoseStack poseStack) {
		poseStack.translate(0, THIRD_PERSON_SPIN_DISTANCE, 0);
		rotateDegrees(poseStack, Axis.XP, -90);
	}

	public static void poseSpinningArm(HumanoidModel<?> model, LivingEntity entity) {
		if (!isSpinningWithHand(entity, true)) return;
		ModelPart arm = entity.getMainArm() == HumanoidArm.RIGHT ? model.rightArm : model.leftArm;
		arm.xRot = model.head.xRot - Mth.HALF_PI;
		arm.yRot = model.head.yRot;
		arm.zRot = 0;
	}

	//? if <= 1.21.6 {
	/*public static void renderSpinningTrident(PoseStack poseStack, MultiBufferSource buffers, LivingEntity entity, int light) {
	*///?} else {
	public static void renderSpinningTrident(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, LivingEntity entity, int light) {
	//?}
		float currentAngle = (float) ((timeSinceStart() / 1.0E9 * SPIN_DEGREES_PER_SECOND) % 360);
		ItemStack stack = entity.getMainHandItem();
		poseStack.pushPose();
		rotateDegrees(poseStack, Axis.ZP, -currentAngle);
		poseStack.translate(0.5f, 1.21875f, 0.5f);
		//? if <= 1.21.4 {
		/*Minecraft.getInstance().getItemRenderer().renderStatic(entity, stack, ItemDisplayContext.NONE, false, poseStack, buffers, entity.level(), light, OverlayTexture.NO_OVERLAY, entity.getId());
		*///?} else if <= 1.21.6 {
		/*Minecraft.getInstance().getItemRenderer().renderStatic(entity, stack, ItemDisplayContext.NONE, poseStack, buffers, entity.level(), light, OverlayTexture.NO_OVERLAY, entity.getId());
		*///?} else {
		ItemStackRenderState state = new ItemStackRenderState();
		Minecraft.getInstance().getItemModelResolver().updateForLiving(state, stack, ItemDisplayContext.NONE, entity);
		state.submit(poseStack, submitNodeCollector, light, OverlayTexture.NO_OVERLAY, 0);
		//?}
		poseStack.popPose();
	}

	private static void rotateDegrees(PoseStack poseStack, Axis axis, float degrees) {
		//? if <= 26.2 {
		/*poseStack.mulPose(axis.rotationDegrees(degrees));
		*///?} else {
		poseStack.rotateDegrees(axis, degrees);
		//?}
	}

	public static void reset() {
		spinEnds.clear();
		leads.clear();
		pullTridentId = -1;
		cooldownStart = -1;
		cooldownEnd = -1;
	}

	private static long timeSinceStart() {
		return System.nanoTime() - START;
	}
}
