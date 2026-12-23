package net.mat0u5.lifeseries.seasons.season.finallife;

import net.mat0u5.lifeseries.config.LifeSeriesConfigTypes;
import net.mat0u5.lifeseries.config.SeasonConfig;
import net.mat0u5.lifeseries.config.modifiable.ModifiableText;
import net.mat0u5.lifeseries.seasons.season.Season;
import net.mat0u5.lifeseries.seasons.season.Seasons;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Ability;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.window.InBetweenFileSync;
import net.mat0u5.lifeseries.utils.enums.BoogeymanColor;
import net.mat0u5.lifeseries.utils.enums.TriviaGuiType;
import net.mat0u5.matlib.config.entry.ConfigGuiEntry;
import net.mat0u5.matlib.config.entry.ConfigHeader;
import net.mat0u5.matlib.config.entry.ConfigurableValue;
import net.mat0u5.matlib.config.type.ConfigTypes;
import net.mat0u5.matlib.utils.other.IntegerRange;
import net.mat0u5.lifeseries.utils.player.PlayerUtils;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Objects;

import static net.mat0u5.lifeseries.LifeSeries.currentSeason;

public class FinalLifeConfig extends SeasonConfig {
	public static final List<String> BLACKLISTED_ITEMS = List.of(
			"lectern",
			"bookshelf",
			//? if >= 1.21
			"mace",
			"end_crystal",
			//? if >= 1.21.11
			"#minecraft:spears",
			"elytra",
			"golden_apple",
			"enchanted_golden_apple",
			"potion",
			"splash_potion",
			"lingering_potion",
			"tipped_arrow"
	);

	public static final List<String> BLACKLISTED_BLOCKS = List.of(
			"lectern",
			"bookshelf"
	);
	public static final List<String> CLAMPED_ENCHANTMENTS = List.of(
			"sharpness",
			"smite",
			"bane_of_arthropods",
			"fire_aspect",
			"knockback",
			//? if <= 1.20.3 {
			/*"sweeping",
			*///?} else {
			"sweeping_edge",
			//?}

			"power",
			"punch",

			"protection",
			"projectile_protection",
			"blast_protection",
			"fire_protection",
			"feather_falling",
			"thorns",

			//? if >= 1.21 {
			"breach",
			"density",
			"wind_burst",
			//?}

			"multishot",
			"piercing",
			"quick_charge"
	);


	public final ConfigurableValue<Boolean> FINAL_DEATH_AUTOMATIC = ConfigurableValue.register(this, "final_death_automatic", true)
			.name("Automatic Final Death")
			.description("Kills the last player (winner) automatically shortly after the last kill for them to see the credits.")
			.setNew(true)
			.group("season");
	public final ConfigurableValue<Boolean> FINAL_LIFE_BOOGEYMAN = ConfigurableValue.register(this, "final_life_boogeyman", true)
			.name("Final Life Boogeyman")
			.description("Controls whether the Final Life Boogeyman is activated")
			.setNew(true)
			.setRequiresReload(true)
			.group("season.boogeyman").groupHeader(true);
	public final ConfigurableValue<List<String>> FINAL_LIFE_BOOGEYMAN_LIST = ConfigurableValue.register(this, "final_life_boogeyman_list", List.of(), ConfigTypes.STRING_LIST)
			.name("Boogeyman List")
			.description("List of active boogeyman UUIDs")
			.setNew(true)
			.group("season.boogeyman");
	public final ConfigurableValue<Boolean> FINAL_LIFE_BOOGEYMAN_HIDE_IN_TAB = ConfigurableValue.register(this, "final_life_boogeyman_hide_in_tab", true)
			.name("Hide in Tab")
			.description("Controls whether the secret boogeyman player is shown in the tab list")
			.setNew(true)
			.group("season.boogeyman");
	public final ConfigurableValue<Boolean> FINAL_LIFE_BOOGEYMAN_HIDE_ARMOR = ConfigurableValue.register(this, "final_life_boogeyman_hide_armor", true)
			.name("Hide Armor")
			.description("Controls whether the armor of the boogeyman shows up.")
			.setNew(true)
			.serverShared()
			.group("season.boogeyman");
	public final ConfigurableValue<BoogeymanColor> FINAL_LIFE_BOOGEYMAN_NAME_COLOR = ConfigurableValue.register(this, "final_life_boogeyman_name_color", BoogeymanColor.LIVES)
			.name("Boogeyman Name Color")
			.description("The name color of the boogeyman.\nLIVES - the color of their lives like everyone else.\nMAX_UNTIL_LAST_LIFE - uses the max life color until last life.")
			.setNew(true)
			.group("season.boogeyman");
	public final ConfigurableValue<Boolean> FINAL_LIFE_BOOGEYMAN_UNBREAKABLE_ITEMS = ConfigurableValue.register(this, "final_life_boogeyman_unbreakable_items", false)
			.name("Unbreakable Items")
			.description("Controls whether tools, weapons and armor lose no durability while the boogeyman is using them.")
			.setNew(true)
			.group("season.boogeyman");
	public final ConfigurableValue<Boolean> FINAL_LIFE_BOOGEYMAN_HEARTBEAT = ConfigurableValue.register(this, "final_life_boogeyman_heartbeat", true)
			.name("Heartbeat")
			.description("Controls whether players hear their heartbeat when the boogeyman is close to them.")
			.setNew(true)
			.group("season.boogeyman");
	public final ConfigurableValue<Double> FINAL_LIFE_BOOGEYMAN_HEARTBEAT_RANGE = ConfigurableValue.register(this, "final_life_boogeyman_heartbeat_range", 20.0)
			.bounded(0.0, null)
			.name("Heartbeat Range")
			.description("How many blocks away from the boogeyman players start hearing their heartbeat.")
			.setNew(true)
			.group("season.boogeyman");
	public final ConfigurableValue<Double> FINAL_LIFE_BOOGEYMAN_SPAWN_MINUTE = ConfigurableValue.register(this, "final_life_boogeyman_spawn_minute", 15.0, ConfigTypes.MINUTES)
			.name("Boogeyman Spawn Time")
			.description("The number of minutes (in the session) after which the boogeyman can spawn in.")
			.setNew(true)
			.group("season.boogeyman");

	public final ConfigurableValue<Boolean> IN_BETWEEN = ConfigurableValue.register(this, "in_between", true)
			.name("The In-Between")
			.description("Controls whether players who die are sent to the In-Between before respawning.")
			.setNew(true)
			.group("season.inbetween").groupHeader(true);
	public final ConfigurableValue<Boolean> IN_BETWEEN_ISOLATE_CHAT = ConfigurableValue.register(this, "in_between_isolate_chat", true)
			.name("Isolate Chat")
			.description("Controls whether the In-Between players have isolated chat.")
			.setNew(true)
			.serverShared()
			.group("season.inbetween");
	public final ConfigurableValue<Boolean> IN_BETWEEN_WINDOWS = ConfigurableValue.register(this, "in_between_windows", true)
			.name("Memory Windows")
			.description("Controls whether the memory windows show up in the In-Between.")
			.setNew(true)
			.group("season.inbetween");
	public final ConfigurableValue<Boolean> IN_BETWEEN_TRIVIA = ConfigurableValue.register(this, "in_between_trivia", true)
			.name("Enable Trivia")
			.description("Controls whether the trivia bot shows up in the In-Between.")
			.setNew(true)
			.group("season.inbetween.trivia").groupHeader(true);
	public final ConfigurableValue<List<Integer>> TRIVIA_DEATH_NUMBERS = ConfigurableValue.register(this, "trivia_death_numbers", List.of(3), ConfigTypes.INTEGER_LIST)
			.bounded(1, null)
			.name("Trivia Death Numbers")
			.description("Controls on which deaths the trivia bot shows up in the In-Between.")
			.setNew(true)
			.group("season.inbetween.trivia");
	public final ConfigurableValue<TriviaGuiType> TRIVIA_GUI_TYPE = ConfigurableValue.register(this, "gui_type", TriviaGuiType.NICE_LIFE)
			.name("Gui Type")
			.description("Controls the trivia gui style.")
			.group("season.inbetween.trivia");
	public final ConfigurableValue<Integer> TRIVIA_QUESTION_TIME = ConfigurableValue.register(this, "trivia_question_time", 68, ConfigTypes.SECONDS)
			.bounded(1, null)
			.name("Trivia Question Time")
			.description("Controls how much time people have to answer the trivia, in seconds.")
			.group("season.inbetween.trivia");
	public final ConfigHeader GROUP_TRIVIA_QUESTIONS = ConfigHeader.register(this, "group_trivia_questions", "Trivia Questions")
			.group("season.inbetween.trivia.questions").groupHeader(true);
	public final ConfigHeader GROUP_ABILITIES = ConfigHeader.register(this, "group_abilities", "Abilities")
			.group("season.abilities").groupHeader(true);
	public final ConfigurableValue<IntegerRange> ABILITY_GREEN_DEATHS = ConfigurableValue.register(this, "ability_green_deaths", IntegerRange.of(1, 3))
			.bounded(1, null)
			.name("Green Ability Deaths")
			.description("Controls on which deaths green abilities can show up in the In-Between.")
			.setNew(true)
			.group("season.abilities");
	public final ConfigurableValue<IntegerRange> ABILITY_YELLOW_DEATHS = ConfigurableValue.register(this, "ability_yellow_deaths", IntegerRange.of(2, 4))
			.bounded(1, null)
			.name("Yellow Ability Deaths")
			.description("Controls on which deaths yellow abilities can show up in the In-Between.")
			.setNew(true)
			.group("season.abilities");
	public final ConfigurableValue<IntegerRange> ABILITY_RED_DEATHS = ConfigurableValue.register(this, "ability_red_deaths", IntegerRange.of(3, 5))
			.bounded(1, null)
			.name("Red Ability Deaths")
			.description("Controls on which deaths red abilities can show up in the In-Between.")
			.setNew(true)
			.group("season.abilities");
	public final ConfigurableValue<IntegerRange> ABILITY_DARK_RED_DEATHS = ConfigurableValue.register(this, "ability_dark_red_deaths", IntegerRange.of(4, 5))
			.bounded(1, null)
			.name("Dark Red Ability Deaths")
			.description("Controls on which deaths dark red abilities can show up in the In-Between.")
			.setNew(true)
			.group("season.abilities");
	public final ConfigurableValue<Integer> ABILITY_GREEN_TARGET = ConfigurableValue.register(this, "ability_green_target", 2)
			.bounded(0, null)
			.name("Green Ability Target")
			.description("Controls how many green abilities each player should end up with. Any further deaths give random abilities.")
			.setNew(true)
			.group("season.abilities");
	public final ConfigurableValue<Integer> ABILITY_YELLOW_TARGET = ConfigurableValue.register(this, "ability_yellow_target", 1)
			.bounded(0, null)
			.name("Yellow Ability Target")
			.description("Controls how many yellow abilities each player should end up with. Any further deaths give random abilities.")
			.setNew(true)
			.group("season.abilities");
	public final ConfigurableValue<Integer> ABILITY_RED_TARGET = ConfigurableValue.register(this, "ability_red_target", 1)
			.bounded(0, null)
			.name("Red Ability Target")
			.description("Controls how many red abilities each player should end up with. Any further deaths give random abilities.")
			.setNew(true)
			.group("season.abilities");
	public final ConfigurableValue<Integer> ABILITY_DARK_RED_TARGET = ConfigurableValue.register(this, "ability_dark_red_target", 1)
			.bounded(0, null)
			.name("Dark Red Ability Target")
			.description("Controls how many dark red abilities each player should end up with. Any further deaths give random abilities.")
			.setNew(true)
			.group("season.abilities");
	public final ConfigurableValue<Boolean> ABILITY_AIR_JUMP_ENABLED = ConfigurableValue.register(this, "ability_air_jump_enabled", true)
			.name("Air Jump Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.airjump").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_AIR_JUMP_HEARTS = ConfigurableValue.register(this, "ability_air_jump_hearts", 1, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.airjump");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_AIR_JUMP_TYPE = ConfigurableValue.register(this, "ability_air_jump_type", Ability.AbilityType.YELLOW)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.airjump");
	public final ConfigurableValue<Integer> ABILITY_AIR_JUMP_RECHARGE_TICKS = ConfigurableValue.register(this, "ability_air_jump_recharge_ticks", 8 * 20)
			.bounded(0, null)
			.name("Recharge Ticks")
			.description("How many ticks the ability takes to recharge.")
			.setNew(true)
			.group("season.abilities.airjump");
	public final ConfigurableValue<Boolean> ABILITY_BLAST_RESISTANCE_ENABLED = ConfigurableValue.register(this, "ability_blast_resistance_enabled", true)
			.name("Blast Resistance Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.blastresistance").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_BLAST_RESISTANCE_HEARTS = ConfigurableValue.register(this, "ability_blast_resistance_hearts", 1, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.blastresistance");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_BLAST_RESISTANCE_TYPE = ConfigurableValue.register(this, "ability_blast_resistance_type", Ability.AbilityType.GREEN)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.blastresistance");
	public final ConfigurableValue<Double> ABILITY_BLAST_RESISTANCE_PERCENTAGE = ConfigurableValue.register(this, "ability_blast_resistance_percentage", 0.75, ConfigTypes.PERCENTAGE)
			.name("Damage Reduction Percentage")
			.description("Controls by how much the damage is reduced.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.blastresistance");
	public final ConfigurableValue<Boolean> ABILITY_DASH_ENABLED = ConfigurableValue.register(this, "ability_dash_enabled", true)
			.name("Dash Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.dash").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_DASH_HEARTS = ConfigurableValue.register(this, "ability_dash_hearts", 1, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.dash");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_DASH_TYPE = ConfigurableValue.register(this, "ability_dash_type", Ability.AbilityType.YELLOW)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.dash");
	public final ConfigurableValue<Integer> ABILITY_DASH_RECHARGE_TICKS = ConfigurableValue.register(this, "ability_dash_recharge_ticks", 5 * 20)
			.bounded(0, null)
			.name("Recharge Ticks")
			.description("How many ticks the ability takes to recharge.")
			.setNew(true)
			.group("season.abilities.dash");
	public final ConfigurableValue<Boolean> ABILITY_EXTRA_REACH_ENABLED = ConfigurableValue.register(this, "ability_extra_reach_enabled", true)
			.name("Extra Reach Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.extrareach").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_EXTRA_REACH_HEARTS = ConfigurableValue.register(this, "ability_extra_reach_hearts", 1, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.extrareach");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_EXTRA_REACH_TYPE = ConfigurableValue.register(this, "ability_extra_reach_type", Ability.AbilityType.GREEN)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.extrareach");
	public final ConfigurableValue<Double> ABILITY_EXTRA_REACH_RANGE = ConfigurableValue.register(this, "ability_extra_reach_range", 0.5)
			.bounded(0.0, null)
			.name("Extra Range")
			.description("How many blocks of attack reach you gain.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.extrareach");
	public final ConfigurableValue<Boolean> ABILITY_FEATHER_FALLING_ENABLED = ConfigurableValue.register(this, "ability_feather_falling_enabled", true)
			.name("Feather Falling Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.featherfalling").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_FEATHER_FALLING_HEARTS = ConfigurableValue.register(this, "ability_feather_falling_hearts", 1, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.featherfalling");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_FEATHER_FALLING_TYPE = ConfigurableValue.register(this, "ability_feather_falling_type", Ability.AbilityType.GREEN)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.featherfalling");
	public final ConfigurableValue<Integer> ABILITY_FEATHER_FALLING_LEVEL = ConfigurableValue.register(this, "ability_feather_falling_level", 4)
			.bounded(0, 255)
			.name("Feather Falling Level")
			.description("The level of the permanent Feather Falling. Each level is 12% less damage (additive).")
			.setNew(true)
			.serverShared()
			.group("season.abilities.featherfalling");
	public final ConfigurableValue<Boolean> ABILITY_FIRE_RESISTANCE_ENABLED = ConfigurableValue.register(this, "ability_fire_resistance_enabled", true)
			.name("Fire Resistance Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.fireresistance").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_FIRE_RESISTANCE_HEARTS = ConfigurableValue.register(this, "ability_fire_resistance_hearts", 2, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.fireresistance");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_FIRE_RESISTANCE_TYPE = ConfigurableValue.register(this, "ability_fire_resistance_type", Ability.AbilityType.GREEN)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.fireresistance");
	public final ConfigurableValue<Double> ABILITY_FIRE_RESISTANCE_PERCENTAGE = ConfigurableValue.register(this, "ability_fire_resistance_percentage", 0.5, ConfigTypes.PERCENTAGE)
			.name("Damage Reduction Percentage")
			.description("Controls by how much the damage is reduced.")
			.setNew(true)
			.group("season.abilities.fireresistance");
	public final ConfigurableValue<Boolean> ABILITY_GRAPPLING_CROSSBOW_ENABLED = ConfigurableValue.register(this, "ability_grappling_crossbow_enabled", true)
			.name("Grappling Crossbow Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.grapplingcrossbow").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_GRAPPLING_CROSSBOW_HEARTS = ConfigurableValue.register(this, "ability_grappling_crossbow_hearts", 2, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.grapplingcrossbow");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_GRAPPLING_CROSSBOW_TYPE = ConfigurableValue.register(this, "ability_grappling_crossbow_type", Ability.AbilityType.RED)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.grapplingcrossbow");
	public final ConfigurableValue<Double> ABILITY_GRAPPLING_CROSSBOW_RANGE = ConfigurableValue.register(this, "ability_grappling_crossbow_range", 25.0)
			.bounded(1.0, null)
			.name("Range")
			.description("Grappling hook range.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.grapplingcrossbow");
	public final ConfigurableValue<Integer> ABILITY_GRAPPLING_CROSSBOW_RECHARGE_TICKS = ConfigurableValue.register(this, "ability_grappling_crossbow_recharge_ticks", 10 * 20)
			.bounded(0, null)
			.name("Recharge Ticks")
			.description("How many ticks the ability takes to recharge.")
			.setNew(true)
			.group("season.abilities.grapplingcrossbow");
	public final ConfigurableValue<Boolean> ABILITY_GROUND_POUND_ENABLED = ConfigurableValue.register(this, "ability_ground_pound_enabled", true)
			.name("Ground Pound Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.groundpound").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_GROUND_POUND_HEARTS = ConfigurableValue.register(this, "ability_ground_pound_hearts", 2, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.groundpound");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_GROUND_POUND_TYPE = ConfigurableValue.register(this, "ability_ground_pound_type", Ability.AbilityType.DARK_RED)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.groundpound");
	public final ConfigurableValue<Integer> ABILITY_GROUND_POUND_RECHARGE_TICKS = ConfigurableValue.register(this, "ability_ground_pound_recharge_ticks", 10 * 20)
			.bounded(0, null)
			.name("Recharge Ticks")
			.description("How many ticks the ability takes to recharge.")
			.setNew(true)
			.group("season.abilities.groundpound");
	public final ConfigurableValue<Double> ABILITY_GROUND_POUND_RADIUS = ConfigurableValue.register(this, "ability_ground_pound_radius", 6.0)
			.bounded(0.0, 32.0)
			.name("Radius")
			.description("How many blocks away players are affected.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.groundpound");
	public final ConfigurableValue<Boolean> ABILITY_HASTE_ENABLED = ConfigurableValue.register(this, "ability_haste_enabled", true)
			.name("Haste Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.haste").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_HASTE_HEARTS = ConfigurableValue.register(this, "ability_haste_hearts", 3, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.haste");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_HASTE_TYPE = ConfigurableValue.register(this, "ability_haste_type", Ability.AbilityType.GREEN)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.haste");
	public final ConfigurableValue<Integer> ABILITY_HASTE_AMPLIFIER = ConfigurableValue.register(this, "ability_haste_amplifier", 1)
			.bounded(0, 255)
			.name("Effect Amplifier")
			.description("The amplifier of the Haste effect.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.haste");
	public final ConfigurableValue<Boolean> ABILITY_HEALTH_VISION_ENABLED = ConfigurableValue.register(this, "ability_health_vision_enabled", true)
			.name("Health Vision Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.healthvision").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_HEALTH_VISION_HEARTS = ConfigurableValue.register(this, "ability_health_vision_hearts", 4, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.healthvision");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_HEALTH_VISION_TYPE = ConfigurableValue.register(this, "ability_health_vision_type", Ability.AbilityType.YELLOW)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.healthvision");
	public final ConfigurableValue<Boolean> ABILITY_INVISIBILITY_ENABLED = ConfigurableValue.register(this, "ability_invisibility_enabled", true)
			.name("Invisibility Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.invisibility").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_INVISIBILITY_HEARTS = ConfigurableValue.register(this, "ability_invisibility_hearts", 2, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.invisibility");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_INVISIBILITY_TYPE = ConfigurableValue.register(this, "ability_invisibility_type", Ability.AbilityType.DARK_RED)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.invisibility");
	public final ConfigurableValue<Integer> ABILITY_INVISIBILITY_DURATION_TICKS = ConfigurableValue.register(this, "ability_invisibility_duration_ticks", 7 * 20)
			.bounded(1, null)
			.name("Duration Ticks")
			.description("How many ticks the invisiblity lasts.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.invisibility");
	public final ConfigurableValue<Integer> ABILITY_INVISIBILITY_RECHARGE_TICKS = ConfigurableValue.register(this, "ability_invisibility_recharge_ticks", 9*20)
			.bounded(0, null)
			.name("Recharge Ticks")
			.description("How many ticks the ability takes to recharge.")
			.setNew(true)
			.group("season.abilities.invisibility");
	public final ConfigurableValue<Boolean> ABILITY_KNOCKBACK_RESISTANCE_ENABLED = ConfigurableValue.register(this, "ability_knockback_resistance_enabled", true)
			.name("Knockback Resistance Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.knockbackresistance").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_KNOCKBACK_RESISTANCE_HEARTS = ConfigurableValue.register(this, "ability_knockback_resistance_hearts", 3, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.knockbackresistance");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_KNOCKBACK_RESISTANCE_TYPE = ConfigurableValue.register(this, "ability_knockback_resistance_type", Ability.AbilityType.GREEN)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.knockbackresistance");
	public final ConfigurableValue<Double> ABILITY_KNOCKBACK_RESISTANCE_VALUE = ConfigurableValue.register(this, "ability_knockback_resistance_value", 0.75, ConfigTypes.PERCENTAGE)
			.name("Knockback Resistance Percentage")
			.description("Controls how much knochback is reduced.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.knockbackresistance");
	public final ConfigurableValue<Boolean> ABILITY_MORE_DROPS_ENABLED = ConfigurableValue.register(this, "ability_more_drops_enabled", true)
			.name("More Drops Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.moredrops").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_MORE_DROPS_HEARTS = ConfigurableValue.register(this, "ability_more_drops_hearts", 3, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.moredrops");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_MORE_DROPS_TYPE = ConfigurableValue.register(this, "ability_more_drops_type", Ability.AbilityType.GREEN)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.moredrops");
	public final ConfigurableValue<Integer> ABILITY_MORE_DROPS_FORTUNE_LEVEL_ADD = ConfigurableValue.register(this, "ability_more_drops_fortune_level_add", 1)
			.bounded(0, null)
			.name("Fortune Levels Added")
			.description("How many Fortune levels are added to tools.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.moredrops");
	public final ConfigurableValue<Integer> ABILITY_MORE_DROPS_LOOTING_LEVEL_ADD = ConfigurableValue.register(this, "ability_more_drops_looting_level_add", 1)
			.bounded(0, null)
			.name("Looting Levels Added")
			.description("How many Looting levels are added to tools.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.moredrops");
	public final ConfigurableValue<Boolean> ABILITY_PARRY_ENABLED = ConfigurableValue.register(this, "ability_parry_enabled", true)
			.name("Parry Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.parry").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_PARRY_HEARTS = ConfigurableValue.register(this, "ability_parry_hearts", 2, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.parry");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_PARRY_TYPE = ConfigurableValue.register(this, "ability_parry_type", Ability.AbilityType.DARK_RED)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.parry");
	public final ConfigurableValue<Integer> ABILITY_PARRY_RECHARGE_TICKS = ConfigurableValue.register(this, "ability_parry_recharge_ticks", 9 * 20)
			.bounded(0, null)
			.name("Recharge Ticks")
			.description("How many ticks the ability takes to recharge.")
			.setNew(true)
			.group("season.abilities.parry");
	public final ConfigurableValue<Integer> ABILITY_PARRY_STUNNED_TICKS = ConfigurableValue.register(this, "ability_parry_stunned_ticks", 2 * 20)
			.bounded(0, null)
			.name("Stunned Ticks")
			.description("How long the attacker is stunned for.")
			.setNew(true)
			.group("season.abilities.parry");
	public final ConfigurableValue<Boolean> ABILITY_PROJECTILE_PROTECTION_ENABLED = ConfigurableValue.register(this, "ability_projectile_protection_enabled", true)
			.name("Projectile Protection Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.projectileprotection").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_PROJECTILE_PROTECTION_HEARTS = ConfigurableValue.register(this, "ability_projectile_protection_hearts", 2, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.projectileprotection");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_PROJECTILE_PROTECTION_TYPE = ConfigurableValue.register(this, "ability_projectile_protection_type", Ability.AbilityType.GREEN)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.projectileprotection");
	public final ConfigurableValue<Double> ABILITY_PROJECTILE_PROTECTION_PERCENTAGE = ConfigurableValue.register(this, "ability_projectile_protection_percentage", 0.5, ConfigTypes.PERCENTAGE)
			.name("Damage Reduction Percentage")
			.description("Controls by how much the damage is reduced.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.projectileprotection");
	public final ConfigurableValue<Boolean> ABILITY_RESISTANCE_ENABLED = ConfigurableValue.register(this, "ability_resistance_enabled", true)
			.name("Resistance Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.resistance").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_RESISTANCE_HEARTS = ConfigurableValue.register(this, "ability_resistance_hearts", 1, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.resistance");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_RESISTANCE_TYPE = ConfigurableValue.register(this, "ability_resistance_type", Ability.AbilityType.GREEN)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.resistance");
	public final ConfigurableValue<Integer> ABILITY_RESISTANCE_AMPLIFIER = ConfigurableValue.register(this, "ability_resistance_amplifier", 0)
			.bounded(0, 255)
			.name("Effect Amplifier")
			.description("The amplifier of the Resistance effect.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.resistance");
	public final ConfigurableValue<Boolean> ABILITY_RIDE_RAVAGER_ENABLED = ConfigurableValue.register(this, "ability_ride_ravager_enabled", true)
			.name("Ride Ravager Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.rideravager").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_RIDE_RAVAGER_HEARTS = ConfigurableValue.register(this, "ability_ride_ravager_hearts", 3, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.rideravager");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_RIDE_RAVAGER_TYPE = ConfigurableValue.register(this, "ability_ride_ravager_type", Ability.AbilityType.DARK_RED)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.rideravager");
	public final ConfigurableValue<Integer> ABILITY_RIDE_RAVAGER_RECHARGE_TICKS = ConfigurableValue.register(this, "ability_ride_ravager_recharge_ticks", 50 * 20)
			.bounded(0, null)
			.name("Cooldown Ticks")
			.description("How many ticks the ability takes to recharge.")
			.setNew(true)
			.group("season.abilities.rideravager");
	public final ConfigurableValue<Double> ABILITY_RIDE_RAVAGER_SPEED = ConfigurableValue.register(this, "ability_ride_ravager_speed", 0.225)
			.bounded(0.0, null)
			.name("Ravager Speed")
			.description("The base movement speed of the ravager.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.rideravager");
	public final ConfigurableValue<Boolean> ABILITY_RIDE_RAVAGER_DROP_NATURAL_BLOCKS = ConfigurableValue.register(this, "ability_ride_ravager_drop_natural_blocks", false)
			.name("Drop Natural Blocks")
			.description("Controls whether naturally occurring blocks drop when the ravager is in mining mode.")
			.setNew(true)
			.group("season.abilities.rideravager");
	public final ConfigurableValue<Boolean> ABILITY_SATURATION_ENABLED = ConfigurableValue.register(this, "ability_saturation_enabled", true)
			.name("Saturation Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.saturation").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_SATURATION_HEARTS = ConfigurableValue.register(this, "ability_saturation_hearts", 1, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.saturation");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_SATURATION_TYPE = ConfigurableValue.register(this, "ability_saturation_type", Ability.AbilityType.GREEN)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.saturation");
	public final ConfigurableValue<Boolean> ABILITY_SECOND_WIND_ENABLED = ConfigurableValue.register(this, "ability_second_wind_enabled", true)
			.name("Second Wind Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.secondwind").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_SECOND_WIND_HEARTS = ConfigurableValue.register(this, "ability_second_wind_hearts", 3, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.secondwind");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_SECOND_WIND_TYPE = ConfigurableValue.register(this, "ability_second_wind_type", Ability.AbilityType.YELLOW)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.secondwind");
	public final ConfigurableValue<Integer> ABILITY_SECOND_WIND_TRIGGER_HEALTH = ConfigurableValue.register(this, "ability_second_wind_trigger_health", 10, ConfigTypes.PLAYER_HEALTH)
			.bounded(1, 1024)
			.name("Trigger Health")
			.description("Controls at which point the ability triggers.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.secondwind");
	public final ConfigurableValue<Integer> ABILITY_SECOND_WIND_TARGET_HEALTH = ConfigurableValue.register(this, "ability_second_wind_target_health", 24, ConfigTypes.PLAYER_HEALTH)
			.bounded(1, 1024)
			.name("Target Health")
			.description("The health to which the player is healed up to.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.secondwind");
	public final ConfigurableValue<Integer> ABILITY_SECOND_WIND_COOLDOWN_TICKS = ConfigurableValue.register(this, "ability_second_wind_cooldown_ticks", 80 * 20)
			.bounded(0, null)
			.name("Cooldown Ticks")
			.description("How many ticks the ability takes to recharge.")
			.setNew(true)
			.group("season.abilities.secondwind");
	public final ConfigurableValue<Boolean> ABILITY_SHIELD_BASH_ENABLED = ConfigurableValue.register(this, "ability_shield_bash_enabled", true)
			.name("Shield Bash Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.shieldbash").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_SHIELD_BASH_HEARTS = ConfigurableValue.register(this, "ability_shield_bash_hearts", 3, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.shieldbash");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_SHIELD_BASH_TYPE = ConfigurableValue.register(this, "ability_shield_bash_type", Ability.AbilityType.YELLOW)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.shieldbash");
	public final ConfigurableValue<Integer> ABILITY_SHIELD_BASH_COOLDOWN_TICKS = ConfigurableValue.register(this, "ability_shield_bash_cooldown_ticks", 10 * 20)
			.bounded(0, null)
			.name("Cooldown Ticks")
			.description("How many ticks the ability takes to recharge.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.shieldbash");
	public final ConfigurableValue<Integer> ABILITY_SHIELD_BASH_STICKY_FEET_DURATION = ConfigurableValue.register(this, "ability_shield_bash_sticky_feet_duration", 6 * 20)
			.bounded(0, null)
			.name("Sticky Feet Duration")
			.description("How many ticks the effect will last, in ticks.")
			.setNew(true)
			.group("season.abilities.shieldbash");
	public final ConfigurableValue<Double> ABILITY_SHIELD_BASH_PUSH_POWER = ConfigurableValue.register(this, "ability_shield_bash_push_power", 1.2)
			.bounded(0.0, 10.0)
			.name("Push Power")
			.description("How hard the bashed players are pushed away.")
			.setNew(true)
			.group("season.abilities.shieldbash");
	public final ConfigurableValue<Boolean> ABILITY_SMALLER_ENABLED = ConfigurableValue.register(this, "ability_smaller_enabled", true)
			.name("Smaller Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.smaller").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_SMALLER_HEARTS = ConfigurableValue.register(this, "ability_smaller_hearts", 3, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.smaller");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_SMALLER_TYPE = ConfigurableValue.register(this, "ability_smaller_type", Ability.AbilityType.GREEN)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.smaller");
	public final ConfigurableValue<Double> ABILITY_SMALLER_SCALE = ConfigurableValue.register(this, "ability_smaller_scale", 0.9)
			.bounded(0.0625, 16.0)
			.name("Scale")
			.description("The size of players with this ability.")
			.setNew(true)
			.group("season.abilities.smaller");
	public final ConfigurableValue<Boolean> ABILITY_SMOKE_SCREEN_ENABLED = ConfigurableValue.register(this, "ability_smoke_screen_enabled", true)
			.name("Smoke Screen Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.smokescreen").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_SMOKE_SCREEN_HEARTS = ConfigurableValue.register(this, "ability_smoke_screen_hearts", 1, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.smokescreen");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_SMOKE_SCREEN_TYPE = ConfigurableValue.register(this, "ability_smoke_screen_type", Ability.AbilityType.DARK_RED)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.smokescreen");
	public final ConfigurableValue<Integer> ABILITY_SMOKE_SCREEN_RECHARGE_TICKS = ConfigurableValue.register(this, "ability_smoke_screen_recharge_ticks", 14 * 20)
			.bounded(0, null)
			.name("Recharge Ticks")
			.description("How many ticks the ability takes to recharge.")
			.setNew(true)
			.group("season.abilities.smokescreen");
	public final ConfigurableValue<Double> ABILITY_SMOKE_SCREEN_RADIUS = ConfigurableValue.register(this, "ability_smoke_screen_radius", 6.0)
			.bounded(0.0, null)
			.name("Radius")
			.description("How many blocks away players are affected.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.smokescreen");
	public final ConfigurableValue<Integer> ABILITY_SMOKE_SCREEN_SMOKE_TICKS = ConfigurableValue.register(this, "ability_smoke_screen_smoke_ticks", 5 * 20)
			.bounded(1, null)
			.name("Smoke Ticks")
			.description("How long the smoke cloud lasts, in ticks.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.smokescreen");
	public final ConfigurableValue<Boolean> ABILITY_SNAIL_PROTECT_ENABLED = ConfigurableValue.register(this, "ability_snail_protect_enabled", true)
			.name("Snail Protect Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.snailprotect").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_SNAIL_PROTECT_HEARTS = ConfigurableValue.register(this, "ability_snail_protect_hearts", 1, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.snailprotect");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_SNAIL_PROTECT_TYPE = ConfigurableValue.register(this, "ability_snail_protect_type", Ability.AbilityType.RED)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.snailprotect");
	public final ConfigurableValue<Integer> ABILITY_SNAIL_PROTECT_HEAL_SECONDS = ConfigurableValue.register(this, "ability_snail_protect_heal_seconds", 60, ConfigTypes.SECONDS)
			.bounded(1, null)
			.name("Heal Time")
			.description("How long the snail needs to heal after it dies, in seconds.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.snailprotect");
	public final ConfigurableValue<Double> ABILITY_SNAIL_PROTECT_DAMAGE = ConfigurableValue.register(this, "ability_snail_protect_damage", 1.0) // 3.0 in the original series
			.bounded(0.0, null)
			.name("Damage")
			.description("How much damage the snail deals to the attacker, in hearts.")
			.setNew(true)
			.group("season.abilities.snailprotect");
	public final ConfigurableValue<Integer> ABILITY_SNAIL_PROTECT_PICKUP_COOLDOWN = ConfigurableValue.register(this, "ability_snail_protect_pickup_cooldown", 20)
			.bounded(0, null)
			.name("Pickup Cooldown")
			.description("How long a snail needs to be in the world before they can be picked up by the owner, in ticks.")
			.setNew(true)
			.group("season.abilities.snailprotect");
	public final ConfigurableValue<Boolean> ABILITY_SPEED_ENABLED = ConfigurableValue.register(this, "ability_speed_enabled", true)
			.name("Speed Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.speed").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_SPEED_HEARTS = ConfigurableValue.register(this, "ability_speed_hearts", 3, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.speed");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_SPEED_TYPE = ConfigurableValue.register(this, "ability_speed_type", Ability.AbilityType.GREEN)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.speed");
	public final ConfigurableValue<Integer> ABILITY_SPEED_AMPLIFIER = ConfigurableValue.register(this, "ability_speed_amplifier", 0)
			.bounded(0, 255)
			.name("Effect Amplifier")
			.description("The amplifier of the Speed effect.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.speed");
	public final ConfigurableValue<Boolean> ABILITY_SUMMON_ENABLED = ConfigurableValue.register(this, "ability_summon_enabled", true)
			.name("Summon Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.summon").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_SUMMON_HEARTS = ConfigurableValue.register(this, "ability_summon_hearts", 10, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.summon");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_SUMMON_TYPE = ConfigurableValue.register(this, "ability_summon_type", Ability.AbilityType.RED)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.summon");
	public final ConfigurableValue<Boolean> ABILITY_SUMMON_VEXES_ENABLED = ConfigurableValue.register(this, "ability_summon_vexes_enabled", true)
			.name("Summon Vexes Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.summonvexes").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_SUMMON_VEXES_HEARTS = ConfigurableValue.register(this, "ability_summon_vexes_hearts", 2, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.summonvexes");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_SUMMON_VEXES_TYPE = ConfigurableValue.register(this, "ability_summon_vexes_type", Ability.AbilityType.DARK_RED)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.summonvexes");
	public final ConfigurableValue<Integer> ABILITY_SUMMON_VEXES_RECHARGE_TICKS = ConfigurableValue.register(this, "ability_summon_vexes_recharge_ticks", 40 * 20)
			.bounded(0, null)
			.name("Recharge Ticks")
			.description("How many ticks the ability takes to recharge.")
			.setNew(true)
			.group("season.abilities.summonvexes");
	public final ConfigurableValue<Boolean> ABILITY_THROW_AXES_ENABLED = ConfigurableValue.register(this, "ability_throw_axes_enabled", true)
			.name("Throw Axes Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.throwaxes").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_THROW_AXES_HEARTS = ConfigurableValue.register(this, "ability_throw_axes_hearts", 2, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.throwaxes");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_THROW_AXES_TYPE = ConfigurableValue.register(this, "ability_throw_axes_type", Ability.AbilityType.RED)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.throwaxes");
	public final ConfigurableValue<Double> ABILITY_THROW_AXES_THROW_RANGE = ConfigurableValue.register(this, "ability_throw_axes_throw_range", 25.0)
			.bounded(0.0, null)
			.name("Throw Range")
			.description("How many blocks a thrown weapon flies before it returns to its thrower.")
			.setNew(true)
			.group("season.abilities.throwaxes");
	public final ConfigurableValue<Double> ABILITY_THROW_AXES_THROW_CHARGE_TIME = ConfigurableValue.register(this, "ability_throw_axes_throw_charge_time", 0.5)
			.bounded(0.0, null)
			.name("Throw Charge Time")
			.description("How many seconds you have to hold right click before you can throw the weapon with left click.")
			.setNew(true)
			.group("season.abilities.throwaxes");
	public final ConfigurableValue<Integer> ABILITY_THROW_AXES_COOLDOWN_TICKS = ConfigurableValue.register(this, "ability_throw_axes_cooldown_ticks", 5 * 20)
			.bounded(0, null)
			.name("Cooldown Ticks")
			.description("How many ticks the cooldown lasts after a thrown weapon comes back.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.throwaxes");
	public final ConfigurableValue<Boolean> ABILITY_THROW_END_CRYSTALS_ENABLED = ConfigurableValue.register(this, "ability_throw_end_crystals_enabled", true)
			.name("Throw End Crystals Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.throwendcrystals").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_THROW_END_CRYSTALS_HEARTS = ConfigurableValue.register(this, "ability_throw_end_crystals_hearts", 1, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.throwendcrystals");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_THROW_END_CRYSTALS_TYPE = ConfigurableValue.register(this, "ability_throw_end_crystals_type", Ability.AbilityType.DARK_RED)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.throwendcrystals");
	public final ConfigurableValue<Integer> ABILITY_THROW_END_CRYSTALS_RECHARGE_TICKS = ConfigurableValue.register(this, "ability_throw_end_crystals_recharge_ticks", 18 * 20)
			.bounded(0, null)
			.name("Recharge Ticks")
			.description("How many ticks the ability takes to recharge.")
			.setNew(true)
			.group("season.abilities.throwendcrystals");
	public final ConfigurableValue<Boolean> ABILITY_THROW_END_CRYSTALS_REQUIRE_EMPTY_HAND = ConfigurableValue.register(this, "ability_throw_end_crystals_require_empty_hand", false)
			.name("Require Empty Hand")
			.description("Controls whether you need an empty hand to throw the crystals.")
			.setNew(true)
			.group("season.abilities.throwendcrystals");
	public final ConfigurableValue<Double> ABILITY_THROW_END_CRYSTALS_MAX_PLAYER_DAMAGE = ConfigurableValue.register(this, "ability_throw_end_crystals_max_player_damage", 6.0)
			.bounded(0.0, null)
			.name("Max Player Damage")
			.description("The most damage a thrown crystal can deal to a player, in hearts.")
			.setNew(true)
			.group("season.abilities.throwendcrystals");
	public final ConfigurableValue<Boolean> ABILITY_THROW_SWORDS_ENABLED = ConfigurableValue.register(this, "ability_throw_swords_enabled", true)
			.name("Throw Swords Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.throwswords").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_THROW_SWORDS_HEARTS = ConfigurableValue.register(this, "ability_throw_swords_hearts", 2, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.throwswords");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_THROW_SWORDS_TYPE = ConfigurableValue.register(this, "ability_throw_swords_type", Ability.AbilityType.RED)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.throwswords");
	public final ConfigurableValue<Double> ABILITY_THROW_SWORDS_THROW_RANGE = ConfigurableValue.register(this, "ability_throw_swords_throw_range", 25.0)
			.bounded(0.0, null)
			.name("Throw Range")
			.description("How many blocks a thrown weapon flies before it returns to its thrower.")
			.setNew(true)
			.group("season.abilities.throwswords");
	public final ConfigurableValue<Double> ABILITY_THROW_SWORDS_THROW_CHARGE_TIME = ConfigurableValue.register(this, "ability_throw_swords_throw_charge_time", 0.5)
			.bounded(0.0, null)
			.name("Throw Charge Time")
			.description("How many seconds you have to hold right click before you can throw the weapon with left click.")
			.setNew(true)
			.group("season.abilities.throwswords");
	public final ConfigurableValue<Integer> ABILITY_THROW_SWORDS_COOLDOWN_TICKS = ConfigurableValue.register(this, "ability_throw_swords_cooldown_ticks", 5 * 20)
			.bounded(0, null)
			.name("Cooldown Ticks")
			.description("How many ticks the cooldown lasts after a thrown weapon comes back.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.throwswords");
	public final ConfigurableValue<Boolean> ABILITY_TRIDENT_ENABLED = ConfigurableValue.register(this, "ability_trident_enabled", true)
			.name("Trident Enabled")
			.description("Controls whether this ability is enabled.")
			.setNew(true)
			.group("season.abilities.trident").groupHeader(true);
	public final ConfigurableValue<Integer> ABILITY_TRIDENT_HEARTS = ConfigurableValue.register(this, "ability_trident_hearts", 1, ConfigTypes.PLAYER_HEARTS)
			.bounded(-10, 10)
			.name("Ability Hearts")
			.description("Controls how many hearts this ability will add/subtract.")
			.group("season.abilities.trident");
	public final ConfigurableValue<Ability.AbilityType> ABILITY_TRIDENT_TYPE = ConfigurableValue.register(this, "ability_trident_type", Ability.AbilityType.RED)
			.name("Ability Type")
			.description("Controls the type of this ability, which decides on which deaths it can show up.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.trident");
	public final ConfigurableValue<Integer> ABILITY_TRIDENT_COOLDOWN_TICKS = ConfigurableValue.register(this, "ability_trident_cooldown_ticks", 10 * 20)
			.bounded(0, null)
			.name("Cooldown Ticks")
			.description("How many ticks the ability takes to recharge.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.trident");
	public final ConfigurableValue<Double> ABILITY_TRIDENT_PULL_RANGE = ConfigurableValue.register(this, "ability_trident_pull_range", 25.0)
			.bounded(0.0, null)
			.name("Pull Range")
			.description("How far the trident can be before it snaps.")
			.setNew(true)
			.serverShared()
			.group("season.abilities.trident");


	protected FinalLifeConfig() {
		super(Seasons.FINAL_LIFE);
		removeEntry(NO_SEASON_SPECIFIC);
		BLACKLIST_ITEMS.defaultValue(BLACKLISTED_ITEMS);
		BLACKLIST_BLOCKS.defaultValue(BLACKLISTED_BLOCKS);
		BLACKLIST_CLAMPED_ENCHANTS_LEVEL_1.defaultValue(CLAMPED_ENCHANTMENTS);
		BLACKLIST_RECIPES.defaultValue(List.of("enchanting_table"));
		DEFAULT_LIVES.defaultValue(6);
		DISABLE_HELMET_RENDERING.defaultValue(true);
		ENABLE_START_TELEPORT.defaultValue(true);
		FINAL_LIFE_BOOGEYMAN_HIDE_ARMOR.onChange((oldValue, newValue) -> {
			if (isActive()) PlayerUtils.resendVisibleEquipment();
		});
		FINAL_LIFE_BOOGEYMAN_NAME_COLOR.onChange((oldValue, newValue) -> { if (isActive()) Season.reloadPlayerTeams = true; });
		IN_BETWEEN_WINDOWS.onChange((oldValue, newValue) -> { if (isActive()) InBetweenFileSync.onReload(); });
		IN_BETWEEN_TRIVIA.onChange((oldValue, newValue) -> { if (isActive()) InBetweenFileSync.onReload(); });
		TRIVIA_DEATH_NUMBERS.onChange((oldValue, newValue) -> { if (isActive()) InBetweenFileSync.onReload(); });
	}

	public static FinalLifeConfig get() {
		return getActive(FinalLifeConfig.class, FinalLifeConfig::new);
	}

	@Override
	public void onDynamicEntryUpdate(ServerPlayer player, ConfigGuiEntry entry) {
		super.onDynamicEntryUpdate(player, entry);
		String typeId = entry.type.id();
		String key = entry.key;
		if (typeId.equals(LifeSeriesConfigTypes.MODIFIABLE_TEXT.id()) && !entry.args.isEmpty()) {
			if (Objects.equals(key, ModifiableText.FINALLIFE_BOOGEYMAN_USERNAME.getConfigKey())) {
				if (currentSeason instanceof FinalLife finalLife) {
					finalLife.finalLifeBoogeymanManager.reloadDisguises();
				}
			}
		}
	}
}
