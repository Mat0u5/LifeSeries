package net.mat0u5.lifeseries.client.features.abilities;

import net.mat0u5.lifeseries.utils.other.OtherUtils;
import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.entity.rideravager.RideRavager;
import net.mat0u5.lifeseries.seasons.season.Seasons;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.InBetweenManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.template.ChargeAbility;
import net.mat0u5.lifeseries.utils.other.IdentifierHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;

import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

//? if >= 1.21.2 && <= 1.21.5
//import net.minecraft.client.renderer.rendertype.RenderType;
//? if >= 1.21.6 && <= 26.3
//import net.minecraft.client.renderer.pipeline.RenderPipelines;
//? if > 26.3
import net.minecraft.client.gui.GuiPipeline;

public class AbilityChargesClient {
	private static final List<Abilities> CHARGE_ABILITIES = List.of(Abilities.AIR_JUMP, Abilities.DASH);
	private static final List<Abilities> HOTBAR_ABILITIES = List.of(Abilities.INVISIBILITY, Abilities.GROUND_POUND, Abilities.THROW_END_CRYSTALS, Abilities.SMOKE_SCREEN, Abilities.RIDE_RAVAGER, Abilities.PARRY, Abilities.SUMMON_VEXES);
	private static final int HOTBAR_ICON_SIZE = 16;
	private static final int HOTBAR_ICON_BOTTOM = 37; // above experience number
	private static final Identifier RAVAGER_MINING_TEXTURE = IdentifierHelper.lifeseries("textures/gui/ability_charges/ride_ravager/mining_charge.png");
	private static final int ICON_SIZE = 6;
	private static final int ICON_SPACING = 7;
	private static final int COLUMN_SPACING = 8;
	private static final int HOTBAR_GAP = 6; // Same as the vanilla attack indicator
	private static final int OFFHAND_SLOT_WIDTH = 29;
	private static final Map<Abilities, Charges> charges = new EnumMap<>(Abilities.class);

	private static class Charges {
		private final int levels;
		private final Identifier[] textures;
		private int maxCharges = ChargeAbility.MAX_CHARGES;
		private int currentCharges = ChargeAbility.MAX_CHARGES;
		private int totalTicks = 8 * 20; // Replaced by the server's value
		private boolean isBeingUsed;
		//All times are in nanos
		private long rechargeStart = -1;
		private long rechargeEnd = -1;

		private Charges(Abilities ability) {
			boolean isHotbarAbility = HOTBAR_ABILITIES.contains(ability);
			String prefix = "textures/gui/ability_charges/" + ability.name().toLowerCase(Locale.ROOT) + "/charge_";
			levels = isHotbarAbility ? countChargeTextureLevels(prefix) : getChargeLevels(ability);
			textures = new Identifier[levels + 1];
			for (int i = 0; i <= levels; i++) {
				textures[i] = IdentifierHelper.lifeseries(prefix + i + ".png");
			}
			if (isHotbarAbility) {
				maxCharges = 1;
				currentCharges = 1;
			}
		}

		private void set(int currentCharges, int rechargedTicks, int totalTicks, boolean isBeingUsed) {
			this.currentCharges = currentCharges;
			this.totalTicks = totalTicks;
			this.isBeingUsed = isBeingUsed;
			if (currentCharges >= maxCharges || totalTicks <= 0 || isBeingUsed) {
				rechargeStart = -1;
				rechargeEnd = -1;
				return;
			}
			long now = System.nanoTime();
			rechargeStart = now - rechargedTicks * 50_000_000L;
			rechargeEnd = now + (totalTicks - rechargedTicks) * 50_000_000L;
		}

		private void update() {
			if (currentCharges < maxCharges && rechargeEnd >= 0 && System.nanoTime() >= rechargeEnd) {
				set(maxCharges, 0, totalTicks, false);
			}
		}

		private int rechargeLevel() {
			if (rechargeEnd < 0) {
				return isBeingUsed ? 0 : levels;
			}
			float progress = (float) (System.nanoTime() - rechargeStart) / (rechargeEnd - rechargeStart);
			return OtherUtils.clamp((int) (progress * levels), 0, levels - 1);
		}
	}

	private static int getChargeLevels(Abilities ability) {
		if (ability == Abilities.GRAPPLING_CROSSBOW) return 5;
		return 6;
	}

	// Finds the highest charge_<n>.png
	private static int countChargeTextureLevels(String prefix) {
		ResourceManager resources = Minecraft.getInstance().getResourceManager();
		int level = 0;
		while (resources.getResource(IdentifierHelper.lifeseries(prefix + (level + 1) + ".png")).isPresent()) {
			level++;
		}
		return Math.max(level, 1);
	}

	private static Charges get(Abilities ability) {
		return charges.computeIfAbsent(ability, Charges::new);
	}

	public static void onChargesPayload(List<String> payload) {
		try {
			Charges abilityCharges = get(Abilities.valueOf(payload.get(0)));
			if (payload.size() > 5) abilityCharges.maxCharges = Integer.parseInt(payload.get(5));
			abilityCharges.set(Integer.parseInt(payload.get(1)), Integer.parseInt(payload.get(2)), Integer.parseInt(payload.get(3)), Boolean.parseBoolean(payload.get(4)));
		} catch (Exception ignored) {}
	}

	public static boolean hasAbility(Abilities ability) {
		return !LifeSeries.modDisabled() && LifeSeries.isSeason(Seasons.FINAL_LIFE) && AbilitiesClient.isActive(ability);
	}

	public static boolean hasCharge(Abilities ability) {
		if (!hasAbility(ability) || InBetweenManager.isInInBetween(Minecraft.getInstance().player)) return false;
		Charges abilityCharges = get(ability);
		abilityCharges.update();
		return abilityCharges.currentCharges > 0;
	}

	public static boolean tryUse(Abilities ability, Player player) {
		if (!hasCharge(ability) || (ChargeAbility.usesFood(ability) && !ChargeAbility.hasEnoughFood(player))) return false;
		Charges abilityCharges = get(ability);
		abilityCharges.set(abilityCharges.currentCharges - 1, 0, abilityCharges.totalTicks, false);
		return true;
	}

	public static void renderCharges(GuiGraphicsExtractor graphics) {
		Player player = Minecraft.getInstance().player;
		if (player == null) return;
		int x = graphics.guiWidth() / 2 + 91 + HOTBAR_GAP;
		if (player.getMainArm() == HumanoidArm.LEFT && !player.getOffhandItem().isEmpty()) {
			x += OFFHAND_SLOT_WIDTH;
		}
		int y = graphics.guiHeight() - 22;
		for (Abilities ability : CHARGE_ABILITIES) {
			if (!hasAbility(ability)) continue;
			drawCharges(graphics, ability, x, y, ICON_SIZE, ICON_SPACING);
			x += COLUMN_SPACING;
		}
	}

	public static boolean isBeingUsed(Abilities ability) {
		return hasAbility(ability) && get(ability).isBeingUsed;
	}

	public static void renderHotbarIcons(GuiGraphicsExtractor graphics) {
		boolean ravagerMining = Minecraft.getInstance().player != null && Minecraft.getInstance().player.getVehicle() instanceof RideRavager ravager && ravager.isMiningMode();
		int x = graphics.guiWidth() / 2 - HOTBAR_ICON_SIZE / 2;
		int y = graphics.guiHeight() - HOTBAR_ICON_BOTTOM - HOTBAR_ICON_SIZE;
		for (Abilities ability : HOTBAR_ABILITIES) {
			if (!hasAbility(ability)) continue;
			Charges abilityCharges = get(ability);
			abilityCharges.update();
			int level = abilityCharges.currentCharges >= abilityCharges.maxCharges ? abilityCharges.levels : abilityCharges.rechargeLevel();
			if (ability == Abilities.RIDE_RAVAGER && ravagerMining) {
				drawIcon(graphics, RAVAGER_MINING_TEXTURE, x, y, 20, HOTBAR_ICON_SIZE);
			}
			else {
				drawIcon(graphics, abilityCharges.textures[level], x, y, HOTBAR_ICON_SIZE, HOTBAR_ICON_SIZE);
			}
			y -= HOTBAR_ICON_SIZE + 1;
		}
	}

	public static void renderCrossbowCharges(GuiGraphicsExtractor graphics, int x, int y, Player player, ItemStack stack) {
		if (player != Minecraft.getInstance().player || !(stack.getItem() instanceof CrossbowItem) || !hasAbility(Abilities.GRAPPLING_CROSSBOW)) return;
		//? if <= 1.21.5 {
		/*graphics.pose().pushPose();
		graphics.pose().translate(0, 0, 300);
		*///?}
		drawCharges(graphics, Abilities.GRAPPLING_CROSSBOW, x + 10, y, 5, 5);
		//? if <= 1.21.5
		//graphics.pose().popPose();
	}

	private static void drawCharges(GuiGraphicsExtractor graphics, Abilities ability, int x, int y, int size, int spacing) {
		Charges abilityCharges = get(ability);
		abilityCharges.update();
		int rechargeLevel = abilityCharges.rechargeLevel();
		for (int i = 0; i < abilityCharges.maxCharges; i++) {
			int level = i >= abilityCharges.maxCharges - abilityCharges.currentCharges ? abilityCharges.levels : rechargeLevel;
			drawIcon(graphics, abilityCharges.textures[level], x, y + i * spacing, size, size);
		}
	}

	private static void drawIcon(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, int width, int height) {
		//? if <= 1.21 {
		/*graphics.blit(texture, x, y, 0.0F, 0.0F, width, height, width, height);
		*///?} else if <= 1.21.5 {
		/*graphics.blit(RenderType::guiTextured, texture, x, y, 0.0F, 0.0F, width, height, width, height);
		*///?} else if <= 26.3 {
		/*graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0F, 0.0F, width, height, width, height);
		*///?} else {
		graphics.blit(GuiPipeline.TEXTURED, texture, x, y, 0.0F, 0.0F, width, height, width, height);
		//?}
	}

	public static void reset() {
		charges.clear();
	}
}
