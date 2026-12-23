package net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability;

import net.mat0u5.lifeseries.seasons.season.finallife.FinalLifeConfig;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.*;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.weapons.ThrownWeaponManager;
import net.mat0u5.matlib.config.entry.ConfigurableValue;
import net.mat0u5.matlib.utils.other.TextUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.function.Supplier;

public enum Abilities {
	EMPTY(EmptyAbility::new, AbilityIcon.item(Items.STONE), "Empty", ChatFormatting.RESET, "", "")
	,AIR_JUMP(AirJumpAbility::new, AbilityIcon.effect("jump_boost"), "Air Jump", ChatFormatting.AQUA, "Double jump in mid-air.", "• No fall damage for falls under 5 blocks after the jump.\n• Up to 3 charges that recharge over time.")
	,BLAST_RESISTANCE(BlastResistanceAbility::new, AbilityIcon.effect("absorption"), "Blast Resistance", ChatFormatting.GRAY, "Take {0} less explosion damage.", "")
	,DASH(DashAbility::new, AbilityIcon.effect("speed"), "Dash", ChatFormatting.AQUA, "Double-tap a movement key to dash 4 blocks in that direction.", "• Up to 3 charges that recharge over time.")
	//? if > 1.20.3 {
	,EXTRA_REACH(ExtraReachAbility::new, AbilityIcon.item(Items.RABBIT_FOOT), "Extra Reach", Abilities.BROWN_COLOR, "+{0} blocks of attack reach.", "")
	//?}
	,FEATHER_FALLING(FeatherFallingAbility::new, AbilityIcon.custom("slow_falling"), "Feather Falling", ChatFormatting.WHITE, "Permanent Feather Falling {0}.", "• This is in addition to your armour enchantments.")
	,FIRE_RESISTANCE(FireResistanceAbility::new, AbilityIcon.effect("fire_resistance"), "Fire Resistance", ChatFormatting.GOLD, "Permanent Fire Resistance.", "• This is in addition to your armour enchantments.")
	,HASTE(HasteAbility::new, AbilityIcon.effect("haste"), "Haste", ChatFormatting.GOLD, "Permanent Haste {0}.", "")
	,HEALTH_VISION(HealthVisionAbility::new, AbilityIcon.custom("health_vision"), "Health Vision", ChatFormatting.RED, "See other players' health underneath their name tags.", "")
	,KNOCKBACK_RESISTANCE(KnockbackResistanceAbility::new, AbilityIcon.item(Items.IRON_CHESTPLATE), "Knockback Resistance", ChatFormatting.GRAY, "Take {0} less knockback.", "")
	,MORE_DROPS(MoreDropsAbility::new, AbilityIcon.effect("luck"), "More Drops", ChatFormatting.GREEN, "Permanent Luck {0}, for more mob and block drops.", "")
	,PROJECTILE_PROTECTION(ProjectileProtectionAbility::new, AbilityIcon.item(Items.BOW), "Projectile Protection", Abilities.BROWN_COLOR, "Take {0} less projectile damage.", "• This is in addition to your armour enchantments.")
	,RESISTANCE(ResistanceAbility::new, AbilityIcon.effect("resistance"), "Resistance", ChatFormatting.GRAY, "Permanent Resistance {0}.", "• This is in addition to your armour enchantments.")
	,SATURATION(SaturationAbility::new, AbilityIcon.effect("saturation"), "Saturation", ChatFormatting.GOLD, "Regenerate health twice as fast when your hunger bar is nearly full.", "")
	,SECOND_WIND(SecondWindAbility::new, AbilityIcon.custom("second_wind"), "Second Wind", ChatFormatting.YELLOW, "When you drop below {0} hearts, quickly heal back up to {1}.", "")
	,SHIELD_BASH(ShieldBashAbility::new, AbilityIcon.custom("shield_bash"), "Shield Bash", Abilities.BROWN_COLOR, "Launch back nearby players with a shield attack. ", "• Attack while blocking with a shield to activate.")
	//? if > 1.20.3 {
	,SMALLER(SmallerAbility::new, AbilityIcon.item(Items.CAKE), "Smaller", Abilities.BROWN_COLOR, "Your model and hitbox are slightly smaller and harder to hit. ", "")
	//?}
	,SNAIL_PROTECT(SnailProtectAbility::new, AbilityIcon.custom("snail_protect"), "Snail Protect", Abilities.BROWN_COLOR, "A snail on your shoulder protects you from attacks", "• Upon hit the snail will dismount and target your attacker.")
	,SPEED(SpeedAbility::new, AbilityIcon.effect("speed"), "Speed", ChatFormatting.AQUA, "Permanent Speed {0}", "")
	,SUMMON(SummonAbility::new, AbilityIcon.custom("summon"), "???", Abilities.BROWN_COLOR, "???", "§ePress [{}] to activate")
	,THROW_SWORDS(ThrowSwordsAbility::new, AbilityIcon.item(Items.DIAMOND_SWORD), "Throw Swords", ChatFormatting.AQUA, "Hold right-click with a sword to charge, then left-click to throw it.", "")

	,INVISIBILITY(InvisibilityAbility::new, AbilityIcon.effect("invisibility"), "Invisibility", ChatFormatting.WHITE, "Turn fully invisible with Speed I for {0}.", "• Hitting a player or getting hit ends it early.\n\n§ePress [{}] to activate")
	,THROW_AXES(ThrowAxesAbility::new, AbilityIcon.item(Items.DIAMOND_AXE), "Throw Axes", ChatFormatting.AQUA, "Hold right-click with an axe to charge, then left-click to throw it.", "")
	,THROW_END_CRYSTALS(ThrowEndCrystalsAbility::new, AbilityIcon.custom("throw_end_crystals"), "Throw End Crystals", ChatFormatting.LIGHT_PURPLE, "Summon an end crystal above your head, then throw it.", "• Press the powerup key once to hold the crystal, and again to throw it.\n\n§ePress [{}] to activate")
	,SMOKE_SCREEN(SmokeScreenAbility::new, AbilityIcon.custom("smoke_screen"), "Smoke Screen", ChatFormatting.GRAY, "Throw a smoke bomb that blinds other players within {0} blocks.", "• The cloud lasts {1}.\n• Also gives nausea and hunger. You aren't affected.\n\n§ePress [{}] to activate")
	,GROUND_POUND(GroundPoundAbility::new, AbilityIcon.custom("ground_pound"), "Ground Pound", Abilities.BROWN_COLOR, "Jump up and slam down. Levitate nearby players when you land.", "• Players within {0} blocks levitate for 3 seconds.\n• Slamming from 5 blocks or above deals damage to affected players.\n• No fall damage from the slam.\n\n§ePress [{}] to activate")
	,GRAPPLING_CROSSBOW(GrapplingCrossbowAbility::new, AbilityIcon.item(Items.CROSSBOW), "Grappling Crossbow", Abilities.BROWN_COLOR, "Left-click to fire a grappling hook. Left-click again to pull yourself after it.", "• %Up to 3 shorts that recharge over time.")
	,TRIDENT(TridentAbility::new, AbilityIcon.custom("trident"), "Trident", ChatFormatting.AQUA, "A trident to block attacks and pull yourself around.", "• Right-click after throwing to pull yourself to it.\n• Left-click to spin and block arrows or push back players in front of you.")

	,RIDE_RAVAGER(RideRavagerAbility::new, AbilityIcon.custom("ride_ravager"), "Ride Ravager", ChatFormatting.GRAY, "Summon a ravager and ride it.", "• Press the key while riding the ravager to switch between normal mode and mining mode.\n• Hold jump to charge. The faster the ravager gets, the more damage it does and the further it knocks back players and mobs.\n• When in mining mode, charging will additionally break all blocks in the way.\n\n§ePress [{}] to activate")
	,PARRY(ParryAbility::new, AbilityIcon.effect("strength"), "Parry", ChatFormatting.GRAY, "Press the powerup key whilst holding your weapon to counter an attacker.", "• The attacker takes damage, is knocked back and stunned\n\n§ePress [{}] to activate")
	,SUMMON_VEXES(SummonVexesAbility::new, AbilityIcon.custom("summon_vexes"), "Summon Vexes", ChatFormatting.GRAY, "Summon 3 vexes that attack your enemies.", "• Vexes target whoever you hit or whoever hits you.\n• Press the key again to dismiss them.\n\n§ePress [{}] to activate")

	;

	private static final int BROWN_COLOR = 0xA06655;
	public static final List<Abilities> HOTBAR_ABILITIES = List.of(INVISIBILITY, GROUND_POUND, THROW_END_CRYSTALS, SMOKE_SCREEN, RIDE_RAVAGER, PARRY, SUMMON_VEXES);

	private final AbilityIcon icon;
	private final String title;
	private final String description;
	private final String additionalDescription;
	private final Supplier<Ability> supplier;
	private final TextColor choiceColor;

	Abilities(Supplier<Ability> supplier, AbilityIcon icon, String title, ChatFormatting choiceColor, String description, String additionalDescription) {
		this(supplier, icon, title, TextColor.fromLegacyFormat(choiceColor), description, additionalDescription);
	}

	Abilities(Supplier<Ability> supplier, AbilityIcon icon, String title, int choiceColor, String description, String additionalDescription) {
		this(supplier, icon, title, TextColor.fromRgb(choiceColor), description, additionalDescription);
	}

	Abilities(Supplier<Ability> supplier, AbilityIcon icon, String title, TextColor choiceColor, String description, String additionalDescription) {
		this.supplier = supplier;
		this.icon = icon;
		this.title = title;
		this.description = description;
		this.additionalDescription = additionalDescription;
		this.choiceColor = choiceColor;
	}

	public Ability createAbility() {
		Ability instance = supplier.get();
		if (instance instanceof EmptyAbility) {
			instance = new EmptyAbility(this); // Load the empty ability with the current ability
		}
		instance.reloadHeartsChange();
		return instance;
	}

	public boolean isHotbarAbility() {
		return HOTBAR_ABILITIES.contains(this);
	}

	public boolean isEnabled() {
		FinalLifeConfig config = FinalLifeConfig.get();
		ConfigurableValue<Boolean> enabled = switch (this) {
			case AIR_JUMP -> config.ABILITY_AIR_JUMP_ENABLED;
			case BLAST_RESISTANCE -> config.ABILITY_BLAST_RESISTANCE_ENABLED;
			case DASH -> config.ABILITY_DASH_ENABLED;
			//? if > 1.20.3 {
			case EXTRA_REACH -> config.ABILITY_EXTRA_REACH_ENABLED;
			//?}
			case FEATHER_FALLING -> config.ABILITY_FEATHER_FALLING_ENABLED;
			case FIRE_RESISTANCE -> config.ABILITY_FIRE_RESISTANCE_ENABLED;
			case GRAPPLING_CROSSBOW -> config.ABILITY_GRAPPLING_CROSSBOW_ENABLED;
			case GROUND_POUND -> config.ABILITY_GROUND_POUND_ENABLED;
			case HASTE -> config.ABILITY_HASTE_ENABLED;
			case HEALTH_VISION -> config.ABILITY_HEALTH_VISION_ENABLED;
			case INVISIBILITY -> config.ABILITY_INVISIBILITY_ENABLED;
			case KNOCKBACK_RESISTANCE -> config.ABILITY_KNOCKBACK_RESISTANCE_ENABLED;
			case MORE_DROPS -> config.ABILITY_MORE_DROPS_ENABLED;
			case PARRY -> config.ABILITY_PARRY_ENABLED;
			case PROJECTILE_PROTECTION -> config.ABILITY_PROJECTILE_PROTECTION_ENABLED;
			case RESISTANCE -> config.ABILITY_RESISTANCE_ENABLED;
			case RIDE_RAVAGER -> config.ABILITY_RIDE_RAVAGER_ENABLED;
			case SATURATION -> config.ABILITY_SATURATION_ENABLED;
			case SECOND_WIND -> config.ABILITY_SECOND_WIND_ENABLED;
			case SHIELD_BASH -> config.ABILITY_SHIELD_BASH_ENABLED;
			case SMOKE_SCREEN -> config.ABILITY_SMOKE_SCREEN_ENABLED;
			//? if > 1.20.3 {
			case SMALLER -> config.ABILITY_SMALLER_ENABLED;
			//?}
			case SNAIL_PROTECT -> config.ABILITY_SNAIL_PROTECT_ENABLED;
			case SPEED -> config.ABILITY_SPEED_ENABLED;
			case SUMMON -> config.ABILITY_SUMMON_ENABLED;
			case SUMMON_VEXES -> config.ABILITY_SUMMON_VEXES_ENABLED;
			case THROW_SWORDS -> config.ABILITY_THROW_SWORDS_ENABLED;
			case THROW_AXES -> config.ABILITY_THROW_AXES_ENABLED;
			case THROW_END_CRYSTALS -> config.ABILITY_THROW_END_CRYSTALS_ENABLED;
			case TRIDENT -> config.ABILITY_TRIDENT_ENABLED;
			default -> null;
		};
		return enabled != null && enabled.get();
	}

	public int getHearts() {
		FinalLifeConfig config = FinalLifeConfig.get();
		ConfigurableValue<Integer> hearts = switch (this) {
			case AIR_JUMP -> config.ABILITY_AIR_JUMP_HEARTS;
			case BLAST_RESISTANCE -> config.ABILITY_BLAST_RESISTANCE_HEARTS;
			case DASH -> config.ABILITY_DASH_HEARTS;
			//? if > 1.20.3 {
			case EXTRA_REACH -> config.ABILITY_EXTRA_REACH_HEARTS;
			//?}
			case FEATHER_FALLING -> config.ABILITY_FEATHER_FALLING_HEARTS;
			case FIRE_RESISTANCE -> config.ABILITY_FIRE_RESISTANCE_HEARTS;
			case GRAPPLING_CROSSBOW -> config.ABILITY_GRAPPLING_CROSSBOW_HEARTS;
			case GROUND_POUND -> config.ABILITY_GROUND_POUND_HEARTS;
			case HASTE -> config.ABILITY_HASTE_HEARTS;
			case HEALTH_VISION -> config.ABILITY_HEALTH_VISION_HEARTS;
			case INVISIBILITY -> config.ABILITY_INVISIBILITY_HEARTS;
			case KNOCKBACK_RESISTANCE -> config.ABILITY_KNOCKBACK_RESISTANCE_HEARTS;
			case MORE_DROPS -> config.ABILITY_MORE_DROPS_HEARTS;
			case PARRY -> config.ABILITY_PARRY_HEARTS;
			case PROJECTILE_PROTECTION -> config.ABILITY_PROJECTILE_PROTECTION_HEARTS;
			case RESISTANCE -> config.ABILITY_RESISTANCE_HEARTS;
			case RIDE_RAVAGER -> config.ABILITY_RIDE_RAVAGER_HEARTS;
			case SATURATION -> config.ABILITY_SATURATION_HEARTS;
			case SECOND_WIND -> config.ABILITY_SECOND_WIND_HEARTS;
			case SHIELD_BASH -> config.ABILITY_SHIELD_BASH_HEARTS;
			case SMOKE_SCREEN -> config.ABILITY_SMOKE_SCREEN_HEARTS;
			//? if > 1.20.3 {
			case SMALLER -> config.ABILITY_SMALLER_HEARTS;
			//?}
			case SNAIL_PROTECT -> config.ABILITY_SNAIL_PROTECT_HEARTS;
			case SPEED -> config.ABILITY_SPEED_HEARTS;
			case SUMMON -> config.ABILITY_SUMMON_HEARTS;
			case SUMMON_VEXES -> config.ABILITY_SUMMON_VEXES_HEARTS;
			case THROW_SWORDS -> config.ABILITY_THROW_SWORDS_HEARTS;
			case THROW_AXES -> config.ABILITY_THROW_AXES_HEARTS;
			case THROW_END_CRYSTALS -> config.ABILITY_THROW_END_CRYSTALS_HEARTS;
			case TRIDENT -> config.ABILITY_TRIDENT_HEARTS;
			default -> null;
		};
		return hearts == null ? 0 : hearts.get();
	}

	public AbilityIcon icon() {
		return this.icon;
	}

	public String title() {
		return this.title;
	}

	public Style choiceStyle() {
		return Style.EMPTY.withColor(this.choiceColor);
	}

	public Ability.AbilityType abilityType() {
		FinalLifeConfig config = FinalLifeConfig.get();
		ConfigurableValue<Ability.AbilityType> type = switch (this) {
			case AIR_JUMP -> config.ABILITY_AIR_JUMP_TYPE;
			case BLAST_RESISTANCE -> config.ABILITY_BLAST_RESISTANCE_TYPE;
			case DASH -> config.ABILITY_DASH_TYPE;
			//? if > 1.20.3 {
			case EXTRA_REACH -> config.ABILITY_EXTRA_REACH_TYPE;
			//?}
			case FEATHER_FALLING -> config.ABILITY_FEATHER_FALLING_TYPE;
			case FIRE_RESISTANCE -> config.ABILITY_FIRE_RESISTANCE_TYPE;
			case GRAPPLING_CROSSBOW -> config.ABILITY_GRAPPLING_CROSSBOW_TYPE;
			case GROUND_POUND -> config.ABILITY_GROUND_POUND_TYPE;
			case HASTE -> config.ABILITY_HASTE_TYPE;
			case HEALTH_VISION -> config.ABILITY_HEALTH_VISION_TYPE;
			case INVISIBILITY -> config.ABILITY_INVISIBILITY_TYPE;
			case KNOCKBACK_RESISTANCE -> config.ABILITY_KNOCKBACK_RESISTANCE_TYPE;
			case MORE_DROPS -> config.ABILITY_MORE_DROPS_TYPE;
			case PARRY -> config.ABILITY_PARRY_TYPE;
			case PROJECTILE_PROTECTION -> config.ABILITY_PROJECTILE_PROTECTION_TYPE;
			case RESISTANCE -> config.ABILITY_RESISTANCE_TYPE;
			case RIDE_RAVAGER -> config.ABILITY_RIDE_RAVAGER_TYPE;
			case SATURATION -> config.ABILITY_SATURATION_TYPE;
			case SECOND_WIND -> config.ABILITY_SECOND_WIND_TYPE;
			case SHIELD_BASH -> config.ABILITY_SHIELD_BASH_TYPE;
			case SMOKE_SCREEN -> config.ABILITY_SMOKE_SCREEN_TYPE;
			//? if > 1.20.3 {
			case SMALLER -> config.ABILITY_SMALLER_TYPE;
			//?}
			case SNAIL_PROTECT -> config.ABILITY_SNAIL_PROTECT_TYPE;
			case SPEED -> config.ABILITY_SPEED_TYPE;
			case SUMMON -> config.ABILITY_SUMMON_TYPE;
			case SUMMON_VEXES -> config.ABILITY_SUMMON_VEXES_TYPE;
			case THROW_SWORDS -> config.ABILITY_THROW_SWORDS_TYPE;
			case THROW_AXES -> config.ABILITY_THROW_AXES_TYPE;
			case THROW_END_CRYSTALS -> config.ABILITY_THROW_END_CRYSTALS_TYPE;
			case TRIDENT -> config.ABILITY_TRIDENT_TYPE;
			default -> null;
		};
		return type == null ? Ability.AbilityType.GREEN : type.get();
	}

	public String description() {
		return fillConfigValues(this.description);
	}

	public String additionalDescription() {
		return fillConfigValues(this.additionalDescription);
	}

	private String fillConfigValues(String text) {
		if (!text.contains("{0}")) return text;
		List<String> values = descriptionValues();
		for (int i = 0; i < values.size(); i++) {
			text = text.replace("{" + i + "}", values.get(i));
		}
		return text;
	}

	private List<String> descriptionValues() {
		return switch (this) {
			case BLAST_RESISTANCE -> List.of(asPercent(BlastResistanceAbility.PERCENTAGE.get()));
			//? if > 1.20.3 {
			case EXTRA_REACH -> List.of(asNumber(ExtraReachAbility.RANGE.get()));
			//?}
			case FEATHER_FALLING -> List.of(TextUtils.toRomanNumeral(FeatherFallingAbility.LEVEL.get()));
			case HASTE -> List.of(TextUtils.toRomanNumeral(HasteAbility.AMPLIFIER.get() + 1));
			case KNOCKBACK_RESISTANCE -> List.of(asPercent(KnockbackResistanceAbility.VALUE.get()));
			case MORE_DROPS -> List.of(TextUtils.toRomanNumeral(Math.max(MoreDropsAbility.getFortuneLevelAdd(), MoreDropsAbility.getLootingLevelAdd())));
			case PROJECTILE_PROTECTION -> List.of(asPercent(ProjectileProtectionAbility.PERCENTAGE.get()));
			case RESISTANCE -> List.of(TextUtils.toRomanNumeral(ResistanceAbility.AMPLIFIER.get() + 1));
			case SECOND_WIND -> List.of(asNumber(SecondWindAbility.TRIGGER_HEALTH.get() / 2.0), asNumber(SecondWindAbility.TARGET_HEALTH.get() / 2.0));
			case SPEED -> List.of(TextUtils.toRomanNumeral(SpeedAbility.AMPLIFIER.get() + 1));
			case INVISIBILITY -> List.of(asSeconds(InvisibilityAbility.INVIS_DURATION_TICKS.get()));
			case SMOKE_SCREEN -> List.of(asNumber(SmokeScreenAbility.RADIUS.get()), asSeconds(SmokeScreenAbility.SMOKE_TICKS.get()));
			case GROUND_POUND -> List.of(asNumber(GroundPoundAbility.RADIUS.get()));
			default -> List.of();
		};
	}

	private static String asNumber(double value) {
		double rounded = Math.round(value * 100) / 100.0;
		return rounded == (long) rounded ? String.valueOf((long) rounded) : String.valueOf(rounded);
	}

	private static String asPercent(double value) {
		return asNumber(value * 100) + "%";
	}

	private static String asSeconds(int ticks) {
		String seconds = asNumber(ticks / 20.0);
		return seconds + (seconds.equals("1") ? " second" : " seconds");
	}
}
