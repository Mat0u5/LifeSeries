package net.mat0u5.lifeseries.network.packets.simple;

import net.mat0u5.matlib.network.packets.simple.instances.*;

public class SimplePackets {

    public static final SimpleStringListPacket LIMITED_LIFE_TIMER = new SimpleStringListPacket("LIMITED_LIFE_TIMER");
    public static final SimpleStringListPacket SEASON_INFO = new SimpleStringListPacket("SEASON_INFO");
    public static final SimpleStringListPacket MORPH = new SimpleStringListPacket("MORPH");
    public static final SimpleStringListPacket HUNGER_NON_EDIBLE = new SimpleStringListPacket("HUNGER_NON_EDIBLE");
    public static final SimpleStringListPacket SKYCOLOR = new SimpleStringListPacket("SKYCOLOR");
    public static final SimpleStringListPacket FOGCOLOR = new SimpleStringListPacket("FOGCOLOR");
    public static final SimpleStringListPacket CLOUDCOLOR = new SimpleStringListPacket("CLOUDCOLOR");
    public static final SimpleStringListPacket PLAYER_INVISIBLE = new SimpleStringListPacket("PLAYER_INVISIBLE");
    public static final SimpleStringListPacket SET_LIVES = new SimpleStringListPacket("SET_LIVES");
    public static final SimpleStringListPacket SET_TEAM = new SimpleStringListPacket("SET_TEAM");
    public static final SimpleStringListPacket SET_SOULMATES = new SimpleStringListPacket("SET_SOULMATES");
    public static final SimpleStringListPacket CONFIG_SECRET_TASK = new SimpleStringListPacket("CONFIG_SECRET_TASK");
    public static final SimpleStringListPacket CONFIG_TRIVIA = new SimpleStringListPacket("CONFIG_TRIVIA");
    public static final SimpleStringListPacket ACTIVE_WILDCARDS = new SimpleStringListPacket("ACTIVE_WILDCARDS");
    public static final SimpleStringListPacket LIFESKINS_PLAYER = new SimpleStringListPacket("LIFESKINS_PLAYER");
    public static final SimpleStringListPacket LVL1_CLAMPED_ENCHANTS = new SimpleStringListPacket("LVL1_CLAMPED_ENCHANTS");
    public static final SimpleStringListPacket PREBUILT_SNAILSKINS = new SimpleStringListPacket("PREBUILT_SNAILSKINS");
    public static final SimpleStringListPacket NICELIFE_TRIVIA_NONSLEEPING = new SimpleStringListPacket("NICELIFE_TRIVIA_NONSLEEPING");
    public static final SimpleStringListPacket NICELIFE_LIVE_VOTING = new SimpleStringListPacket("NICELIFE_LIVE_VOTING");
    public static final SimpleStringListPacket SOUND_BEHAVIORS = new SimpleStringListPacket("SOUND_BEHAVIORS");
    public static final SimpleStringListPacket IN_BETWEEN_WINDOWS = new SimpleStringListPacket("IN_BETWEEN_WINDOWS");
    public static final SimpleStringListPacket IN_BETWEEN_MEMORY_FILES = new SimpleStringListPacket("IN_BETWEEN_MEMORY_FILES");
    public static final SimpleStringListPacket IN_BETWEEN_MEMORY_FILE_REQUEST = new SimpleStringListPacket("IN_BETWEEN_MEMORY_FILE_REQUEST");
    public static final SimpleStringListPacket IN_BETWEEN_TRIVIA = new SimpleStringListPacket("IN_BETWEEN_TRIVIA");
    public static final SimpleStringListPacket IN_BETWEEN_SOUNDS = new SimpleStringListPacket("IN_BETWEEN_SOUNDS");
    public static final SimpleStringListPacket IN_BETWEEN_CHOICE_LABELS = new SimpleStringListPacket("IN_BETWEEN_CHOICE_LABELS");
    public static final SimpleStringListPacket IN_BETWEEN_CREDITS = new SimpleStringListPacket("IN_BETWEEN_CREDITS");
    public static final SimpleStringListPacket ACTIVE_ABILITIES = new SimpleStringListPacket("ACTIVE_ABILITIES");
    public static final SimpleStringListPacket HEALTH_VISION = new SimpleStringListPacket("HEALTH_VISION");
    public static final SimpleStringListPacket SECOND_WIND = new SimpleStringListPacket("SECOND_WIND");
    public static final SimpleStringListPacket SHIELD_BASH_COOLDOWN = new SimpleStringListPacket("SHIELD_BASH_COOLDOWN");
    public static final SimpleStringListPacket ABILITY_CHARGES = new SimpleStringListPacket("ABILITY_CHARGES");
    public static final SimpleStringListPacket SHOULDER_SNAILS_INFO = new SimpleStringListPacket("SHOULDER_SNAILS_INFO");
    public static final SimpleStringListPacket SMOKE_SCREEN_MUFFLED = new SimpleStringListPacket("SMOKE_SCREEN_MUFFLED");
    public static final SimpleStringListPacket TRIDENT_LEADS = new SimpleStringListPacket("TRIDENT_LEADS");
    public static final SimpleStringListPacket TRIDENT_SPIN = new SimpleStringListPacket("TRIDENT_SPIN");
    public static final SimpleStringListPacket TRIDENT_COOLDOWN = new SimpleStringListPacket("TRIDENT_COOLDOWN");
    public static final SimpleStringListPacket THROW_WEAPON_COOLDOWN = new SimpleStringListPacket("THROW_WEAPON_COOLDOWN");
    public static final SimpleStringListPacket PARRY = new SimpleStringListPacket("PARRY");

    public static final SimpleStringPacket CURRENT_SEASON = new SimpleStringPacket("CURRENT_SEASON");
    public static final SimpleStringPacket SESSION_STATUS = new SimpleStringPacket("SESSION_STATUS");
    public static final SimpleStringPacket SELECT_SEASON = new SimpleStringPacket("SELECT_SEASON");
    public static final SimpleStringPacket SHOW_TOTEM = new SimpleStringPacket("SHOW_TOTEM");
    public static final SimpleStringPacket SELECTED_WILDCARD = new SimpleStringPacket("SELECTED_WILDCARD");
    public static final SimpleStringPacket SET_SEASON = new SimpleStringPacket("SET_SEASON");
    public static final SimpleStringPacket SUBMIT_VOTE = new SimpleStringPacket("SUBMIT_VOTE");
    public static final SimpleStringPacket TEAM_NAME = new SimpleStringPacket("TEAM_NAME");
    public static final SimpleStringPacket TEAM_COLOR = new SimpleStringPacket("TEAM_COLOR");
    public static final SimpleStringPacket TRIVIA_GUI_TYPE = new SimpleStringPacket("TRIVIA_GUI_TYPE");
    public static final SimpleStringPacket IN_BETWEEN_TRANSITION = new SimpleStringPacket("IN_BETWEEN_TRANSITION");
    public static final SimpleStringPacket ABILITY_GAIN_MESSAGE = new SimpleStringPacket("ABILITY_GAIN_MESSAGE");

    public static final SimpleBooleanPacket PREVENT_GLIDING = new SimpleBooleanPacket("PREVENT_GLIDING");
    public static final SimpleBooleanPacket TABLIST_SHOW_EXACT = new SimpleBooleanPacket("TABLIST_SHOW_EXACT");
    public static final SimpleBooleanPacket FIX_SIZECHANGING_BUGS = new SimpleBooleanPacket("FIX_SIZECHANGING_BUGS");
    public static final SimpleBooleanPacket ANIMAL_DISGUISE_ARMOR = new SimpleBooleanPacket("ANIMAL_DISGUISE_ARMOR");
    public static final SimpleBooleanPacket ANIMAL_DISGUISE_HANDS = new SimpleBooleanPacket("ANIMAL_DISGUISE_HANDS");
    public static final SimpleBooleanPacket SNOWY_NETHER = new SimpleBooleanPacket("SNOWY_NETHER");
    public static final SimpleBooleanPacket EMPTY_SCREEN = new SimpleBooleanPacket("EMPTY_SCREEN");
    public static final SimpleBooleanPacket HIDE_SLEEP_DARKNESS = new SimpleBooleanPacket("HIDE_SLEEP_DARKNESS");
    public static final SimpleBooleanPacket MIC_MUTED = new SimpleBooleanPacket("MIC_MUTED");
    public static final SimpleBooleanPacket ADMIN_INFO = new SimpleBooleanPacket("ADMIN_INFO");
    public static final SimpleBooleanPacket TRIPLE_JUMP = new SimpleBooleanPacket("TRIPLE_JUMP");
    public static final SimpleBooleanPacket MOD_DISABLED = new SimpleBooleanPacket("MOD_DISABLED");
    public static final SimpleBooleanPacket POWER_INVISIBILITY_PARTICLES = new SimpleBooleanPacket("POWER_INVISIBILITY_PARTICLES");
    public static final SimpleBooleanPacket NICELIFE_LIVE_VOTING_ENABLED = new SimpleBooleanPacket("NICELIFE_LIVE_VOTING_ENABLED");
    public static final SimpleBooleanPacket LIMITED_LIFE_ACTIONBAR_TIME = new SimpleBooleanPacket("LIMITED_LIFE_ACTIONBAR_TIME");
    public static final SimpleBooleanPacket NICELIFE_DISABLE_SNOW = new SimpleBooleanPacket("NICELIFE_DISABLE_SNOW");
    public static final SimpleBooleanPacket SERVER_MINIMAL_ARMOR = new SimpleBooleanPacket("SERVER_MINIMAL_ARMOR");
    public static final SimpleBooleanPacket BOOGEYMAN_HEARTBEAT = new SimpleBooleanPacket("BOOGEYMAN_HEARTBEAT");

    public static final SimpleDoublePacket PLAYER_MIN_MSPT = new SimpleDoublePacket("PLAYER_MIN_MSPT");
    public static final SimpleDoublePacket SIZESHIFTING_CHANGE = new SimpleDoublePacket("SIZESHIFTING_CHANGE");
    public static final SimpleDoublePacket IN_BETWEEN_PATH_YAW = new SimpleDoublePacket("IN_BETWEEN_PATH_YAW");

    public static final SimpleLongPacket CURSE_SLIDING = new SimpleLongPacket("CURSE_SLIDING");
    public static final SimpleLongPacket SUPERPOWER_COOLDOWN = new SimpleLongPacket("SUPERPOWER_COOLDOWN");
    public static final SimpleLongPacket SHOW_VIGNETTE = new SimpleLongPacket("SHOW_VIGNETTE");
    public static final SimpleLongPacket MIMICRY_COOLDOWN = new SimpleLongPacket("MIMICRY_COOLDOWN");
    public static final SimpleLongPacket TIME_DILATION = new SimpleLongPacket("TIME_DILATION");
    public static final SimpleLongPacket SESSION_TIMER = new SimpleLongPacket("SESSION_TIMER");

    public static final SimpleIntegerPacket TRIVIA_ANSWER = new SimpleIntegerPacket("TRIVIA_ANSWER");
    public static final SimpleIntegerPacket SNAIL_AIR = new SimpleIntegerPacket("SNAIL_AIR");
    public static final SimpleIntegerPacket FAKE_THUNDER = new SimpleIntegerPacket("FAKE_THUNDER");
    public static final SimpleIntegerPacket TAB_LIST_LIVES_CUTOFF = new SimpleIntegerPacket("TAB_LIST_LIVES_CUTOFF");
    public static final SimpleIntegerPacket TRIVIA_TIMER = new SimpleIntegerPacket("TRIVIA_TIMER");
    public static final SimpleIntegerPacket VOTING_TIME = new SimpleIntegerPacket("VOTING_TIME");
    public static final SimpleIntegerPacket POWER_TJ_JUMPS = new SimpleIntegerPacket("POWER_TJ_JUMPS");
    public static final SimpleIntegerPacket DASH_GHOSTS = new SimpleIntegerPacket("DASH_GHOSTS");
    public static final SimpleIntegerPacket SUMMON_SUN = new SimpleIntegerPacket("SUMMON_SUN");
    public static final SimpleIntegerPacket TRIGGER_ABILITY = new SimpleIntegerPacket("TRIGGER_ABILITY");

    public static final SimpleEmptyPacket HOLDING_JUMP = new SimpleEmptyPacket("HOLDING_JUMP");
    public static final SimpleEmptyPacket SUPERPOWER_KEY = new SimpleEmptyPacket("SUPERPOWER_KEY");
    public static final SimpleEmptyPacket TRANSCRIPT = new SimpleEmptyPacket("TRANSCRIPT");
    public static final SimpleEmptyPacket JUMP = new SimpleEmptyPacket("JUMP");
    public static final SimpleEmptyPacket RESET_TRIVIA = new SimpleEmptyPacket("RESET_TRIVIA");
    public static final SimpleEmptyPacket SELECT_WILDCARDS = new SimpleEmptyPacket("SELECT_WILDCARDS");
    public static final SimpleEmptyPacket TOGGLE_TIMER = new SimpleEmptyPacket("TOGGLE_TIMER");
    public static final SimpleEmptyPacket PAST_LIFE_CHOOSE_TWIST = new SimpleEmptyPacket("PAST_LIFE_CHOOSE_TWIST");
    public static final SimpleEmptyPacket TRIVIA_ALL_WRONG = new SimpleEmptyPacket("TRIVIA_ALL_WRONG");
    public static final SimpleEmptyPacket STOP_TRIVIA_SOUNDS = new SimpleEmptyPacket("STOP_TRIVIA_SOUNDS");
    public static final SimpleEmptyPacket REMOVE_SLEEP_SCREENS = new SimpleEmptyPacket("REMOVE_SLEEP_SCREENS");
    public static final SimpleEmptyPacket SUPERPOWER_SHOW_COOLDOWN = new SimpleEmptyPacket("SUPERPOWER_SHOW_COOLDOWN");
    public static final SimpleEmptyPacket LIFESKINS_RELOAD_START = new SimpleEmptyPacket("LIFESKINS_RELOAD_START");
    public static final SimpleEmptyPacket IN_BETWEEN_LOADED = new SimpleEmptyPacket("IN_BETWEEN_LOADED");
    public static final SimpleEmptyPacket IN_BETWEEN_CREDITS_EXIT = new SimpleEmptyPacket("IN_BETWEEN_CREDITS_EXIT");
    public static final SimpleEmptyPacket SHIELD_BASH = new SimpleEmptyPacket("SHIELD_BASH");
    public static final SimpleEmptyPacket AIR_JUMP = new SimpleEmptyPacket("AIR_JUMP");
    public static final SimpleEmptyPacket DASH = new SimpleEmptyPacket("DASH");
    public static final SimpleEmptyPacket GRAPPLING_TRIGGER = new SimpleEmptyPacket("GRAPPLING_CLICK");
    public static final SimpleEmptyPacket TRIDENT_SPIN_TRIGGER = new SimpleEmptyPacket("TRIDENT_SPIN_TRIGGER");
    public static final SimpleEmptyPacket TRIDENT_PULL_TRIGGER = new SimpleEmptyPacket("TRIDENT_PULL_TRIGGER");
    public static final SimpleEmptyPacket THROW_WEAPON = new SimpleEmptyPacket("THROW_WEAPON");


    //public static final SimpleLongPacket _______ = new SimpleLongPacket("_______");
}
