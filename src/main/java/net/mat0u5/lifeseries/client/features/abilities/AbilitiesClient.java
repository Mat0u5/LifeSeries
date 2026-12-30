package net.mat0u5.lifeseries.client.features.abilities;

import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.client.events.ClientKeybinds;
import net.mat0u5.lifeseries.client.gui.other.AbilitiesScreen;
import net.mat0u5.lifeseries.network.packets.simple.SimplePackets;
import net.mat0u5.lifeseries.seasons.season.Seasons;
import net.mat0u5.lifeseries.client.render.ClientRenderer;
import net.mat0u5.lifeseries.client.utils.ClientUtils;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.InBetweenManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Ability;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.SummonAbility;
import net.mat0u5.lifeseries.utils.other.IdentifierHelper;
import net.mat0u5.matlib.client.render.RenderUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.*;

//? if >= 1.21.9
import net.minecraft.network.chat.FontDescription;
//? if >= 26.2
import net.minecraft.world.scores.TeamColor;

public class AbilitiesClient {
	//? if <= 1.21.6 {
	/*private static final Identifier SMALL_CAPS = IdentifierHelper.lifeseries("small_caps");
	private static final Identifier ICONS = IdentifierHelper.lifeseries("icons");
	*///?} else {
	private static final FontDescription SMALL_CAPS = new FontDescription.Resource(IdentifierHelper.lifeseries("small_caps"));
	private static final FontDescription ICONS = new FontDescription.Resource(IdentifierHelper.lifeseries("icons"));
	//?}
	private static final double HEALTH_VISION_DISTANCE_SQ = 4096; // Vanilla name tag distance
	@Nullable
	public static Entity healthOnlyEntity; // Used in <= 1.21

	public record ActiveAbility(Abilities ability, int hearts, int triggerSlot, String extraInfo) {}
	public record HeartTexture(Identifier texture, int width, int height) {}

	private static List<ActiveAbility> activeAbilities = new ArrayList<>();
	public static void onActiveAbilitiesPayload(List<String> payload) {
		List<ActiveAbility> newAbilities = new ArrayList<>();
		for (String str : payload) {
			try {
				String[] split = str.split(";", 4);
				newAbilities.add(new ActiveAbility(Abilities.valueOf(split[0]), Integer.parseInt(split[1]), Integer.parseInt(split[2]), split[3]));
			}catch(Exception ignored) {}
		}
		List<ActiveAbility> sortedAbilities = new ArrayList<>();
		for (Ability.AbilityType type : Ability.AbilityType.values()) {
			sortedAbilities.addAll(getSortedAbilitiesForType(newAbilities, type));
		}
		activeAbilities = sortedAbilities;
	}

	public static List<ActiveAbility> getSortedAbilitiesForType(List<ActiveAbility> input, Ability.AbilityType type) {
		List<ActiveAbility> result = new ArrayList<>(input);
		result.removeIf(activeAbility -> activeAbility.ability().abilityType() != type);
		result.sort(Comparator.comparing(o -> o.ability().title()));
		return result;
	}

	private static Map<Integer, Integer> healthVisionHealths = new HashMap<>(); // Entity id -> health
	public static void onHealthVisionPayload(List<String> payload) {
		Map<Integer, Integer> healths = new HashMap<>();
		for (String str : payload) {
			try {
				String[] split = str.split(";", 2);
				healths.put(Integer.parseInt(split[0]), Integer.parseInt(split[1]));
			}catch(Exception ignored) {}
		}
		healthVisionHealths = healths;
	}

	public static void onAbilityGainMessagePacket(String abilityStr) {
		try {
			Abilities ability = Abilities.valueOf(abilityStr);
			onAbilityGain(ability);
		}catch(Exception ignored) {}
	}

	public static void onAbilityGain(Abilities ability) {
		sendAbilityInfoText(ability);
	}

	public static void sendAbilityInfoText(Abilities ability) {
		Minecraft client = Minecraft.getInstance();
		var player = client.player;
		if (player == null) return;

		MutableComponent infoText = Component.empty();
		boolean showMoreDetailsText = true;
		if (ability == Abilities.RESISTANCE || ability == Abilities.FIRE_RESISTANCE || ability == Abilities.KNOCKBACK_RESISTANCE || ability == Abilities.PROJECTILE_PROTECTION || ability == Abilities.BLAST_RESISTANCE) {
			infoText.append("§7You have gained ").append(smallCaps(ability.title()).withStyle(ability.choiceStyle())).append("§7!");
		}
		else if (ability == Abilities.GRAPPLING_CROSSBOW) {
			infoText.append("§7You have gained the ").append(smallCaps(ability.title()).withStyle(ability.choiceStyle())).append("§7!");
		}
		//? if > 1.20.3 {
		else if (ability == Abilities.SMALLER) {
			infoText.append("§7You are now ").append(smallCaps(ability.title()).withStyle(ability.choiceStyle())).append("§7!");
		}
		//?}
		else if (ability == Abilities.DASH || ability == Abilities.THROW_SWORDS || ability == Abilities.THROW_AXES) {
			infoText.append("§7You have gained the ability to ").append(smallCaps(ability.title()).withStyle(ability.choiceStyle())).append("§7!");
		}
		else if (ability == Abilities.SUMMON) {
			showMoreDetailsText = false;
			infoText.append("§7Press ").append(getTriggerKeyName(ability).copy().withStyle(ChatFormatting.WHITE, ChatFormatting.BOLD)).append("§7 to summon ???.");
			if (activeAbilities.stream().anyMatch(active -> active.extraInfo().startsWith(SummonAbility.SummonType.SUN.name()))) {
				infoText.append("§7 Make sure it's midday and you are in open air.");
			}
		}
		else if (ability == Abilities.SMOKE_SCREEN) {
			showMoreDetailsText = false;
			infoText.append("§7You have gained the ").append(smallCaps(ability.title()).withStyle(ability.choiceStyle())).append(" §7ability! Press ")
					.append(getTriggerKeyName(ability).copy().withStyle(ChatFormatting.WHITE, ChatFormatting.BOLD)).append("§7 to throw one.");
		}
		else if (ability == Abilities.THROW_END_CRYSTALS) {
			showMoreDetailsText = false;
			infoText.append("§7You have gained the ").append(smallCaps(ability.title()).withStyle(ability.choiceStyle())).append(" §7ability! Press ")
					.append(getTriggerKeyName(ability).copy().withStyle(ChatFormatting.WHITE, ChatFormatting.BOLD)).append("§7 to hold one, and again to throw it.");
		}
		else if (ability == Abilities.PARRY) {
			showMoreDetailsText = false;
			infoText.append("§7You have gained the ").append(smallCaps(ability.title()).withStyle(ability.choiceStyle())).append(" §7ability! Press ")
					.append(getTriggerKeyName(ability).copy().withStyle(ChatFormatting.WHITE, ChatFormatting.BOLD)).append("§7 whilst holding a weapon to activate it.");
		}
		else if (ability == Abilities.SUMMON_VEXES) {
			showMoreDetailsText = false;
			infoText.append("§7You have gained the ").append(smallCaps(ability.title()).withStyle(ability.choiceStyle())).append(" §7ability! Press ")
					.append(getTriggerKeyName(ability).copy().withStyle(ChatFormatting.WHITE, ChatFormatting.BOLD)).append("§7 to summon them.");
		}
		else if (ability.additionalDescription().contains("{}")) {
			showMoreDetailsText = false;
			infoText.append("§7You have gained the ").append(smallCaps(ability.title()).withStyle(ability.choiceStyle())).append(" §7ability! Press ")
					.append(getTriggerKeyName(ability).copy().withStyle(ChatFormatting.WHITE, ChatFormatting.BOLD)).append("§7 to activate it.");
		}
		else {
			infoText.append("§7You have gained the ").append(smallCaps(ability.title()).withStyle(ability.choiceStyle())).append(" §7ability!");
		}

		if (showMoreDetailsText) infoText.append(" §7Press ").append(ClientKeybinds.openAbilityScreen.getTranslatedKeyMessage().copy().withStyle(ChatFormatting.WHITE, ChatFormatting.BOLD)).append("§7 for more details.");

		//? if <= 1.21.11 {
		/*player.displayClientMessage(Component.empty(), false);
		player.displayClientMessage(infoText, false);
		player.displayClientMessage(Component.empty(), false);
		*///?} else {
		player.sendSystemMessage(Component.empty());
		player.sendSystemMessage(infoText);
		player.sendSystemMessage(Component.empty());
		//?}
	}

	public static void onPressOpenScreenKey() {
		if (!LifeSeries.isSeason(Seasons.FINAL_LIFE) || Minecraft.getInstance().player == null) return;
		RenderUtils.setScreen(new AbilitiesScreen());
	}

	public static void onPressTriggerAbility(int slot) {
		Player player = Minecraft.getInstance().player;
		if (!LifeSeries.isSeason(Seasons.FINAL_LIFE) || player == null || InBetweenManager.isInInBetween(player) || SummonClient.isMovementLocked()) return;
		if (slot == 0 && player.isSpectator()) {
			SimplePackets.TRIGGER_ABILITY.sendToServer(slot);
			return;
		}
		for (ActiveAbility activeAbility : activeAbilities) {
			if (activeAbility.triggerSlot() == slot) {
				SimplePackets.TRIGGER_ABILITY.sendToServer(slot);
				return;
			}
		}
	}

	public static Component getTriggerKeyName(Abilities ability) {
		int slot = 0;
		for (ActiveAbility activeAbility : activeAbilities) {
			if (activeAbility.ability() == ability && activeAbility.triggerSlot() >= 0) slot = activeAbility.triggerSlot();
		}
		return ClientKeybinds.triggerAbility[slot].getTranslatedKeyMessage();
	}

	public static boolean isActive(Abilities ability) {
		for (ActiveAbility activeAbility : activeAbilities) {
			if (activeAbility.ability() == ability) return true;
		}
		return false;
	}

	public static List<ActiveAbility> getActiveAbilities() {
		return activeAbilities;
	}

	@Nullable
	public static Component healthVisionText(Entity entity, double distanceSq) {
		Minecraft client = Minecraft.getInstance();
		if (distanceSq >= HEALTH_VISION_DISTANCE_SQ || !isActive(Abilities.HEALTH_VISION)) return null;
		if (!(entity instanceof Player player) || client.player == null || player == client.getCameraEntity()) return null;
		//? if <= 26.1 {
		/*if (!Minecraft.renderNames()) return null;
		*///?} else {
		if (client.gui.hud.isHidden()) return null;
		//?}
		if (player.isSpectator() || player.isInvisibleTo(client.player)) return null;
		Integer health = healthVisionHealths.get(player.getId());
		if (health == null) return null;

		String teamColor = null;
		String teamName = null;
		var team = player.getTeam();
		if (team != null) {
			//~ if >= 26.2 'team.getColor().getName()' -> 'team.getColor().orElse(TeamColor.WHITE).getSerializedName()' {
			teamColor = team.getColor().orElse(TeamColor.WHITE).getSerializedName();
			//~}
			teamName = team.getName();
		}
		ClientUtils.HeartStyle style = ClientUtils.heartStyle(teamColor, teamName);
		int colorIndex = ClientRenderer.lifeSkinsAllowedColors.indexOf(style == null ? "red" : style.color());
		boolean hardcore = (style != null && style.hardcore()) || player.level().getLevelData().isHardcore();
		// font/icons.json: heart container, a step back, then <color>_full / <color>_hardcore_full
		String heart = String.valueOf(new char[]{(char) 0xE000, (char) 0xE001, (char) (0xE010 + colorIndex * 2 + (hardcore ? 1 : 0))});
		return Component.empty()
				.append(Component.literal(heart).withStyle(style1 -> style1.withFont(ICONS)))
				.append(Component.literal(" " + health).withStyle(ChatFormatting.WHITE));
	}

	public static void reset() {
		activeAbilities = new ArrayList<>();
		healthVisionHealths = new HashMap<>();
		SecondWindClient.reset();
		ShieldBashClient.reset();
		AbilityChargesClient.reset();
		AirJumpClient.reset();
		GrapplingCrossbowClient.reset();
		TridentClient.reset();
		DashClient.reset();
		SnailProtectClient.reset();
		InvisibilityClient.reset();
		SmokeScreenClient.reset();
		ThrowEndCrystalsClient.reset();
		ThrowWeaponsClient.reset();
		ParryClient.reset();
		SummonClient.reset();
	}

	// textures/gui/menu/heart_texture/hearts_<hearts>.png, null when theres none
	@Nullable
	public static HeartTexture findHeartTexture(double hearts) {
		if (hearts % 1 != 0) return null;
		Identifier texture = IdentifierHelper.lifeseries("textures/gui/menu/heart_texture/hearts_" + (int) hearts + ".png");
		Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(texture);
		if (resource.isEmpty()) return null;
		try (InputStream stream = resource.get().open()) {
			ByteBuffer header = ByteBuffer.wrap(stream.readNBytes(24));
			return new HeartTexture(texture, header.getInt(16), header.getInt(20)); // Get the width and height
		} catch (Exception e) {
			return null;
		}
	}

	public static MutableComponent smallCaps(String text) {
		return Component.literal(text.toLowerCase(Locale.ROOT)).withStyle(style -> style.withFont(SMALL_CAPS));
	}

	public static MutableComponent smallCaps(MutableComponent text) {
		return text.withStyle(style -> style.withFont(SMALL_CAPS));
	}

	public static HumanoidModel<?> posedModel;
	public static LivingEntity posedEntity;
	public static void poseModel(HumanoidModel<?> model, LivingEntity entity) {
		TridentClient.poseSpinningArm(model, entity);
		ThrowEndCrystalsClient.poseHoldingArms(model, entity);
		ThrowWeaponsClient.posePullingArm(model, entity);
		ParryClient.poseArm(model, entity);
	}
}
