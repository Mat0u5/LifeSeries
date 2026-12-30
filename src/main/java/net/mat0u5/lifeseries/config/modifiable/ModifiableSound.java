package net.mat0u5.lifeseries.config.modifiable;

import net.mat0u5.lifeseries.seasons.season.Seasons;
import net.mat0u5.lifeseries.utils.other.IdentifierHelper;
import net.mat0u5.lifeseries.utils.player.PlayerUtils;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Locale;
import java.util.Optional;

import static net.mat0u5.lifeseries.LifeSeries.currentSeason;

public enum ModifiableSound {
	//~ if >= 26.4 'SoundEvents.ANVIL_PLACE' -> 'SoundEvents.ANVIL.placeSound().orElseThrow()' {
	ADVANCEDDEATH_ANVIL(SoundEvents.ANVIL.placeSound().orElseThrow())
	//~}
	,ADVANCEDDEATH_WITHER(SoundEvents.WITHER_SHOOT)
	,DEATH_FINAL(SoundEvents.LIGHTNING_BOLT_THUNDER)
	,LIVES_ROLL(SoundEvents.UI_BUTTON_CLICK)
	,LIVES_ROLL_ASSIGN(SoundEvents.END_PORTAL_SPAWN)
	,LIVES_RECEIVE(SoundEvents.AMETHYST_BLOCK_CHIME)
	,SPREAD_PLAYERS_DISTRIBUTE(SoundEvents.ENDERMAN_TELEPORT)

	,BOOGEYMAN_CURE(IdentifierHelper.lifeseries("lastlife_boogeyman_cure"))
	,BOOGEYMAN_FAIL(IdentifierHelper.lifeseries("lastlife_boogeyman_fail"))
	,BOOGEYMAN_NOTICE_5MIN(SoundEvents.LIGHTNING_BOLT_THUNDER)
	,BOOGEYMAN_NOTICE_1MIN(SoundEvents.LIGHTNING_BOLT_THUNDER)
	,BOOGEYMAN_NOTICE_CHOOSE(SoundEvents.LIGHTNING_BOLT_THUNDER)
	,BOOGEYMAN_NOTICE_PREPARE(SoundEvents.LIGHTNING_BOLT_THUNDER)
	,BOOGEYMAN_ROLL_3(SoundEvents.UI_BUTTON_CLICK)
	,BOOGEYMAN_ROLL_2(SoundEvents.UI_BUTTON_CLICK)
	,BOOGEYMAN_ROLL_1(SoundEvents.UI_BUTTON_CLICK)
	,BOOGEYMAN_ROLL(IdentifierHelper.lifeseries("lastlife_boogeyman_wait"))
	,BOOGEYMAN_YES(IdentifierHelper.lifeseries("lastlife_boogeyman_yes"))
	,BOOGEYMAN_NO(IdentifierHelper.lifeseries("lastlife_boogeyman_no"))


	,DOUBLELIFE_SOULMATE_WAIT(Seasons.DOUBLE_LIFE, IdentifierHelper.lifeseries("doublelife_soulmate_wait"))
	,DOUBLELIFE_SOULMATE_CHOSEN(Seasons.DOUBLE_LIFE, IdentifierHelper.lifeseries("doublelife_soulmate_chosen"))
	,DOUBLELIFE_SOULMATE_ROLL_3(Seasons.DOUBLE_LIFE, SoundEvents.UI_BUTTON_CLICK)
	,DOUBLELIFE_SOULMATE_ROLL_2(Seasons.DOUBLE_LIFE, SoundEvents.UI_BUTTON_CLICK)
	,DOUBLELIFE_SOULMATE_ROLL_1(Seasons.DOUBLE_LIFE, SoundEvents.UI_BUTTON_CLICK)

	,SECRETLIFE_TASK_SUCCEED(Seasons.SECRET_LIFE, IdentifierHelper.lifeseries("secretlife_task_succeed"))
	,SECRETLIFE_TASK_FAIL(Seasons.SECRET_LIFE, IdentifierHelper.lifeseries("secretlife_task_fail"))
	,SECRETLIFE_TASK_REROLL(Seasons.SECRET_LIFE, IdentifierHelper.lifeseries("secretlife_task_reroll"))
	,SECRETLIFE_TASK_REROLL_TEXT(Seasons.SECRET_LIFE, SoundEvents.UI_BUTTON_CLICK)
	,SECRETLIFE_TASK_TOTEM(Seasons.SECRET_LIFE, IdentifierHelper.lifeseries("secretlife_task_totem"))
	,SECRETLIFE_GIFT_HEART(Seasons.SECRET_LIFE, IdentifierHelper.lifeseries("secretlife_life"))
	,SECRETLIFE_TASK_ROLL_3(Seasons.SECRET_LIFE, SoundEvents.UI_BUTTON_CLICK)
	,SECRETLIFE_TASK_ROLL_2(Seasons.SECRET_LIFE, SoundEvents.UI_BUTTON_CLICK)
	,SECRETLIFE_TASK_ROLL_1(Seasons.SECRET_LIFE, SoundEvents.UI_BUTTON_CLICK)
	,SECRETLIFE_TASK(Seasons.SECRET_LIFE, IdentifierHelper.lifeseries("secretlife_task"))
	,SECRETLIFE_ITEM_SPAWN(Seasons.SECRET_LIFE, SoundEvents.ITEM_PICKUP)
	//? if < 1.21 {
	/*,SECRETLIFE_ITEM_SPAWN_START(Seasons.SECRET_LIFE, SoundEvents.ITEM_FRAME_REMOVE_ITEM)
	*///?} else {
	,SECRETLIFE_ITEM_SPAWN_START(Seasons.SECRET_LIFE, SoundEvents.TRIAL_SPAWNER_EJECT_ITEM)
	//?}

	,WILDLIFE_SUPERPOWERS(Seasons.WILD_LIFE, IdentifierHelper.lifeseries("wildlife_superpowers"))
	,WILDLIFE_TRIVIA_INTRO(Seasons.WILD_LIFE, IdentifierHelper.lifeseries("wildlife_trivia_intro"))
	,WILDLIFE_TRIVIA_SUSPENSE(Seasons.WILD_LIFE, IdentifierHelper.lifeseries("wildlife_trivia_suspense"))
	,WILDLIFE_TRIVIA_SUSPENSE_END(Seasons.WILD_LIFE, IdentifierHelper.lifeseries("wildlife_trivia_suspense_end"))
	,WILDLIFE_TRIVIA_ANALYZING(Seasons.WILD_LIFE, IdentifierHelper.lifeseries("wildlife_trivia_analyzing"))
	,WILDLIFE_TRIVIA_CORRECT(Seasons.WILD_LIFE, IdentifierHelper.lifeseries("wildlife_trivia_correct"))
	,WILDLIFE_TRIVIA_INCORRECT(Seasons.WILD_LIFE, IdentifierHelper.lifeseries("wildlife_trivia_incorrect"))
	,WILDLIFE_WILDCARD_DOTS_1(Seasons.WILD_LIFE, SoundEvents.NOTE_BLOCK_DIDGERIDOO)
	,WILDLIFE_WILDCARD_DOTS_2(Seasons.WILD_LIFE, SoundEvents.NOTE_BLOCK_DIDGERIDOO)
	,WILDLIFE_WILDCARD_DOTS_3(Seasons.WILD_LIFE, SoundEvents.NOTE_BLOCK_DIDGERIDOO)
	,WILDLIFE_WILDCARD_TITLE(Seasons.WILD_LIFE, SoundEvents.ZOMBIE_VILLAGER_CURE)
	,WILDLIFE_WILDCARD_MAKEITWILD_1(Seasons.WILD_LIFE, SoundEvents.NOTE_BLOCK_DIDGERIDOO)
	,WILDLIFE_WILDCARD_MAKEITWILD_2(Seasons.WILD_LIFE, SoundEvents.NOTE_BLOCK_DIDGERIDOO)
	,WILDLIFE_WILDCARD_MAKEITWILD_3(Seasons.WILD_LIFE, SoundEvents.ZOMBIE_VILLAGER_CURE)
	,WILDLIFE_WILDCARD_FADE(Seasons.WILD_LIFE, SoundEvents.BEACON_DEACTIVATE)
	,WILDLIFE_HUNGER_NEW_RULES_START(Seasons.WILD_LIFE, SoundEvents.NOTE_BLOCK_PLING)
	,WILDLIFE_HUNGER_NEW_RULES(Seasons.WILD_LIFE, SoundEvents.ELDER_GUARDIAN_CURSE)
	,WILDLIFE_MOBSWAP_SWAP_1(Seasons.WILD_LIFE, SoundEvents.ELDER_GUARDIAN_CURSE)
	,WILDLIFE_MOBSWAP_SWAP_2(Seasons.WILD_LIFE, SoundEvents.ZOMBIE_VILLAGER_CURE)
	,WILDLIFE_MOBSWAP_SPAWN(Seasons.WILD_LIFE, SoundEvents.CHICKEN_EGG)
	,WILDLIFE_TIME_SLOW_DOWN(Seasons.WILD_LIFE, IdentifierHelper.lifeseries("wildlife_time_slow_down"))
	,WILDLIFE_TIME_SPEED_UP(Seasons.WILD_LIFE, IdentifierHelper.lifeseries("wildlife_time_speed_up"))
	,WILDLIFE_TRIVIA_CURSE(Seasons.WILD_LIFE, SoundEvents.ELDER_GUARDIAN_CURSE)
	//? if <= 1.21 {
	/*,WILDLIFE_SUPERPOWERS_ASTRAL_START(Seasons.WILD_LIFE, SoundEvents.EVOKER_PREPARE_ATTACK)
	*///?} else {
	,WILDLIFE_SUPERPOWERS_ASTRAL_START(Seasons.WILD_LIFE, SoundEvents.TRIAL_SPAWNER_OMINOUS_ACTIVATE)
	//?}
	,WILDLIFE_SUPERPOWERS_ASTRAL_END(Seasons.WILD_LIFE, SoundEvents.EVOKER_DEATH)
	,WILDLIFE_SUPERPOWERS_FLIGHT(Seasons.WILD_LIFE, SoundEvents.FIREWORK_ROCKET_LAUNCH)
	,WILDLIFE_SUPERPOWERS_LISTENING_START(Seasons.WILD_LIFE, SoundEvents.PUFFER_FISH_BLOW_UP)
	,WILDLIFE_SUPERPOWERS_LISTENING_END(Seasons.WILD_LIFE, SoundEvents.PUFFER_FISH_BLOW_OUT)
	,WILDLIFE_SUPERPOWERS_MIMICRY(Seasons.WILD_LIFE, SoundEvents.CHICKEN_EGG)
	,WILDLIFE_SUPERPOWERS_PLAYERDISGUISE_COPY(Seasons.WILD_LIFE, SoundEvents.RESPAWN_ANCHOR_CHARGE)
	,WILDLIFE_SUPERPOWERS_PLAYERDISGUISE_START(Seasons.WILD_LIFE, SoundEvents.PUFFER_FISH_BLOW_UP)
	,WILDLIFE_SUPERPOWERS_PLAYERDISGUISE_END(Seasons.WILD_LIFE, SoundEvents.PUFFER_FISH_BLOW_OUT)
	,WILDLIFE_SUPERPOWERS_ANIMALDISGUISE_START(Seasons.WILD_LIFE, SoundEvents.PUFFER_FISH_BLOW_UP)
	,WILDLIFE_SUPERPOWERS_ANIMALDISGUISE_END(Seasons.WILD_LIFE, SoundEvents.PUFFER_FISH_BLOW_OUT)
	,WILDLIFE_SUPERPOWERS_SUPERSPEED_FOOD(Seasons.WILD_LIFE, SoundEvents.GENERIC_EAT)
	,WILDLIFE_SUPERPOWERS_SUPERSPEED_START(Seasons.WILD_LIFE, SoundEvents.BEACON_ACTIVATE)
	,WILDLIFE_SUPERPOWERS_SUPERSPEED_END(Seasons.WILD_LIFE, SoundEvents.BEACON_DEACTIVATE)
	,WILDLIFE_SUPERPOWERS_INVISIBILITY_START(Seasons.WILD_LIFE, SoundEvents.SHULKER_SHOOT)
	,WILDLIFE_SUPERPOWERS_INVISIBILITY_END(Seasons.WILD_LIFE, SoundEvents.CHICKEN_EGG)
	,WILDLIFE_SUPERPOWERS_TRIPLEJUMP_START(Seasons.WILD_LIFE, SoundEvents.SLIME_JUMP)
	,WILDLIFE_SUPERPOWERS_TRIPLEJUMP_END(Seasons.WILD_LIFE, SoundEvents.SLIME_SQUISH)
	,WILDLIFE_SUPERPOWERS_WINDCHARGE_START(Seasons.WILD_LIFE, SoundEvents.ARROW_SHOOT)
	//? if >= 1.21 {
	,WILDLIFE_SUPERPOWERS_WINDCHARGE_END(Seasons.WILD_LIFE, SoundEvents.WIND_CHARGE_BURST)
	//?}
	,WILDLIFE_SUPERPOWERS_NECROMANCY(Seasons.WILD_LIFE, SoundEvents.WARDEN_EMERGE)
	,WILDLIFE_SUPERPOWERS_SHADOWPLAY(Seasons.WILD_LIFE, SoundEvents.SHULKER_SHOOT)
	,WILDLIFE_TRIVIA_BOT_SPAWN(Seasons.WILD_LIFE, SoundEvents.LIGHTNING_BOLT_THUNDER)
	//? if <= 1.20.2 {
	/*,WILDLIFE_SNAIL_TELEPORT(Seasons.WILD_LIFE, SoundEvents.ENDERMAN_TELEPORT)
	,WILDLIFE_TRIVIA_TELEPORT(Seasons.WILD_LIFE, SoundEvents.ENDERMAN_TELEPORT)
	,WILDLIFE_SUPERPOWERS_TELEPORTATION(Seasons.WILD_LIFE, SoundEvents.ENDERMAN_TELEPORT)
	*///?} else {
	,WILDLIFE_SNAIL_TELEPORT(Seasons.WILD_LIFE, SoundEvents.PLAYER_TELEPORT)
	,WILDLIFE_TRIVIA_TELEPORT(Seasons.WILD_LIFE, SoundEvents.PLAYER_TELEPORT)
	,WILDLIFE_SUPERPOWERS_TELEPORTATION(Seasons.WILD_LIFE, SoundEvents.PLAYER_TELEPORT)
	//?}
	,WILDLIFE_TRIVIA_SNAIL_TRANSFORM(Seasons.WILD_LIFE, SoundEvents.GENERIC_EXPLODE)
	,WILDLIFE_SNAIL_ATTACK(Seasons.WILD_LIFE, IdentifierHelper.lifeseries("wildlife_snail_attack"))
	,WILDLIFE_SNAIL_BURN(Seasons.WILD_LIFE, IdentifierHelper.lifeseries("wildlife_snail_burn"))
	,WILDLIFE_SNAIL_DROWN(Seasons.WILD_LIFE, IdentifierHelper.lifeseries("wildlife_snail_drown"))
	,WILDLIFE_SNAIL_FALL(Seasons.WILD_LIFE, IdentifierHelper.lifeseries("wildlife_snail_fall"))
	,WILDLIFE_SNAIL_FLY(Seasons.WILD_LIFE, IdentifierHelper.lifeseries("wildlife_snail_fly"))
	,WILDLIFE_SNAIL_LAVA(Seasons.WILD_LIFE, IdentifierHelper.lifeseries("wildlife_snail_lava"))
	,WILDLIFE_SNAIL_THROW(Seasons.WILD_LIFE, IdentifierHelper.lifeseries("wildlife_snail_throw"))
	,WILDLIFE_SNAIL_PROPELLER(Seasons.WILD_LIFE, IdentifierHelper.lifeseries("wildlife_snail_propeller"))
	,WILDLIFE_SNAIL_WALK(Seasons.WILD_LIFE, IdentifierHelper.lifeseries("wildlife_snail_walk"))

	,PASTLIFE_SOCIETY(IdentifierHelper.lifeseries("pastlife_society"))
	,PASTLIFE_SOCIETY_END_MEMBER(IdentifierHelper.lifeseries("pastlife_society_end_member"))

	,NICELIFE_SANTABOT_INTRO(Seasons.NICE_LIFE, IdentifierHelper.lifeseries("nicelife_santabot_intro"))
	,NICELIFE_SANTABOT_SUSPENSE(Seasons.NICE_LIFE, IdentifierHelper.lifeseries("nicelife_santabot_suspense"))
	,NICELIFE_SANTABOT_SUSPENSE_END(Seasons.NICE_LIFE, IdentifierHelper.lifeseries("nicelife_santabot_suspense_end"))
	,NICELIFE_SANTABOT_TURN(Seasons.NICE_LIFE, IdentifierHelper.lifeseries("nicelife_santabot_turn"))
	,NICELIFE_SANTABOT_AWAY(Seasons.NICE_LIFE, IdentifierHelper.lifeseries("nicelife_santabot_away"))
	,NICELIFE_SANTABOT_ANALYZING(Seasons.NICE_LIFE, IdentifierHelper.lifeseries("nicelife_santabot_analyzing"))
	,NICELIFE_SANTABOT_VOTE(Seasons.NICE_LIFE, IdentifierHelper.lifeseries("nicelife_santabot_vote"))
	,NICELIFE_NICELIST_INFO(Seasons.NICE_LIFE, SoundEvents.NOTE_BLOCK_BELL)
	,NICELIFE_NICELIST_VOTE(Seasons.NICE_LIFE, SoundEvents.NOTE_BLOCK_BELL)
	,NICELIFE_NAUGHTYLIST_INFO(Seasons.NICE_LIFE, SoundEvents.NOTE_BLOCK_BELL)
	,NICELIFE_MIDNIGHT_CHIMES(Seasons.NICE_LIFE, IdentifierHelper.lifeseries("nicelife_midnight_chimes"))
	,NICELIFE_RED_WINTER(Seasons.NICE_LIFE, IdentifierHelper.lifeseries("nicelife_red_winter"))
	,NICELIFE_SANTABOT_INTRODUCTION_LONG(Seasons.NICE_LIFE, IdentifierHelper.lifeseries("nicelife_santabot_introduction_long"))
	,NICELIFE_SANTABOT_INTRODUCTION_SHORT(Seasons.NICE_LIFE, IdentifierHelper.lifeseries("nicelife_santabot_introduction_short"))
	,NICELIFE_SANTABOT_CORRECT(Seasons.NICE_LIFE, IdentifierHelper.lifeseries("nicelife_santabot_correct"))
	,NICELIFE_SANTABOT_INCORRECT(Seasons.NICE_LIFE, IdentifierHelper.lifeseries("nicelife_santabot_incorrect"))
	,NICELIFE_SANTABOT_INCORRECT_ALL_WRONG(Seasons.NICE_LIFE, IdentifierHelper.lifeseries("nicelife_santabot_incorrect_all_wrong"))
	,NICELIFE_VOTE_RESULT(Seasons.NICE_LIFE, IdentifierHelper.lifeseries("nicelife_vote_result"))
	,NICELIFE_NAUGHTYLIST(Seasons.NICE_LIFE, IdentifierHelper.lifeseries("nicelife_naughtylist"))
	,NICELIFE_NAUGHTYLIST_CLEAR(Seasons.NICE_LIFE, SoundEvents.CHICKEN_EGG)
	,NICELIFE_NICELIST_START(Seasons.NICE_LIFE, IdentifierHelper.lifeseries("nicelife_nicelist_start"))
	,NICELIFE_NICELIST_PERSON(Seasons.NICE_LIFE, IdentifierHelper.lifeseries("nicelife_nicelist_person"))
	,NICELIFE_NICELIST_COUNTDOWN_3(Seasons.NICE_LIFE, IdentifierHelper.lifeseries("nicelife_nicelist_countdown_3"))
	,NICELIFE_NICELIST_COUNTDOWN_2(Seasons.NICE_LIFE, IdentifierHelper.lifeseries("nicelife_nicelist_countdown_2"))
	,NICELIFE_NICELIST_COUNTDOWN_1(Seasons.NICE_LIFE, IdentifierHelper.lifeseries("nicelife_nicelist_countdown_1"))
	,NICELIFE_NICELIST_END(Seasons.NICE_LIFE, IdentifierHelper.lifeseries("nicelife_nicelist_end"))
	,NICELIFE_NICELIST_VOTE_FAIL(Seasons.NICE_LIFE, IdentifierHelper.lifeseries("nicelife_naughtylist"))
	,NICELIFE_NICELIST_WINNER(Seasons.NICE_LIFE, SoundEvents.FIREWORK_ROCKET_LAUNCH)
	,NICELIFE_SNOWMAN_HIT(IdentifierHelper.lifeseries("nicelife_snowman_hit"))
	,NICELIFE_SNOWMAN_GROWL(IdentifierHelper.lifeseries("nicelife_snowman_growl"))

	,FINALLIFE_BOOGEYMAN_JOIN(Seasons.FINAL_LIFE, SoundEvents.LIGHTNING_BOLT_THUNDER)
	,FINALLIFE_BOOGEYMAN_HEARTBEAT(Seasons.FINAL_LIFE, SoundEvents.WARDEN_HEARTBEAT)
	,FINALLIFE_INBETWEEN_ENTER(Seasons.FINAL_LIFE, IdentifierHelper.lifeseries("finallife_inbetween_enter"))
	,FINALLIFE_INBETWEEN_EXIT(Seasons.FINAL_LIFE, IdentifierHelper.lifeseries("finallife_inbetween_exit"))
	,FINALLIFE_DIMENSION_LEAVE(Seasons.FINAL_LIFE, SoundEvents.PORTAL_TRIGGER)
	,FINALLIFE_DIMENSION_LEAVE_CANCEL(Seasons.FINAL_LIFE, SoundEvents.BEACON_DEACTIVATE)
	,FINALLIFE_FINAL_DEATH(Seasons.FINAL_LIFE, IdentifierHelper.lifeseries("finallife_final_death"))
	,FINALLIFE_CREDITS(Seasons.FINAL_LIFE, IdentifierHelper.lifeseries("finallife_credits"))
	,FINALLIFE_CREDITS_END(Seasons.FINAL_LIFE, IdentifierHelper.lifeseries("finallife_credits_end"))
	,FINALLIFE_TRIVIA_INTRO(Seasons.FINAL_LIFE, IdentifierHelper.lifeseries("finallife_trivia_intro"))
	,FINALLIFE_TRIVIA_SUSPENSE(Seasons.FINAL_LIFE, IdentifierHelper.lifeseries("wildlife_trivia_suspense"))
	,FINALLIFE_TRIVIA_SUSPENSE_END(Seasons.FINAL_LIFE, IdentifierHelper.lifeseries("wildlife_trivia_suspense_end"))
	,FINALLIFE_TRIVIA_CORRECT(Seasons.FINAL_LIFE, IdentifierHelper.lifeseries("wildlife_trivia_correct"))
	,FINALLIFE_TRIVIA_INCORRECT(Seasons.FINAL_LIFE, IdentifierHelper.lifeseries("wildlife_trivia_incorrect"))
	//? if <= 1.20.2 {
	/*,FINALLIFE_TRIVIA_TELEPORT(Seasons.FINAL_LIFE, SoundEvents.ENDERMAN_TELEPORT)
	*///?} else {
	,FINALLIFE_TRIVIA_TELEPORT(Seasons.FINAL_LIFE, SoundEvents.PLAYER_TELEPORT)
	//?}
	,FINALLIFE_ABILITY_GAIN(Seasons.FINAL_LIFE, SoundEvents.EXPERIENCE_ORB_PICKUP)
	,FINALLIFE_ABILITY_LOSE(Seasons.FINAL_LIFE, SoundEvents.NOTE_BLOCK_DIDGERIDOO)
	,FINALLIFE_SECOND_WIND_HEARTBEAT(Seasons.FINAL_LIFE, SoundEvents.WARDEN_HEARTBEAT)
	,FINALLIFE_SHIELD_BASH(Seasons.FINAL_LIFE, SoundEvents.GENERIC_EXPLODE)
	,FINALLIFE_STICKY_FEET(Seasons.FINAL_LIFE, SoundEvents.HONEY_BLOCK_SLIDE)
	,FINALLIFE_GRAPPLING_CROSSBOW_SHOOT(Seasons.FINAL_LIFE, SoundEvents.CROSSBOW_SHOOT)
	,FINALLIFE_GRAPPLING_CROSSBOW_HOOK(Seasons.FINAL_LIFE, SoundEvents.TRIDENT_HIT_GROUND)
	,FINALLIFE_GRAPPLING_CROSSBOW_PULL(Seasons.FINAL_LIFE, SoundEvents.CROSSBOW_LOADING_END)
	,FINALLIFE_TRIDENT_PULL(Seasons.FINAL_LIFE, SoundEvents.TRIDENT_RIPTIDE_1)
	,FINALLIFE_TRIDENT_SPIN(Seasons.FINAL_LIFE, SoundEvents.TRIDENT_RIPTIDE_1)
	//? if <= 1.21.5 {
	/*,FINALLIFE_TRIDENT_SNAP(Seasons.FINAL_LIFE, SoundEvents.LEASH_KNOT_BREAK)
	*///?} else {
	,FINALLIFE_TRIDENT_SNAP(Seasons.FINAL_LIFE, SoundEvents.LEAD_BREAK)
	//?}
	,FINALLIFE_ABILITY_NO_FOOD(Seasons.FINAL_LIFE, SoundEvents.GENERIC_EAT)
	//~ if >= 1.21 'SoundEvents.BAT_TAKEOFF' -> 'SoundEvents.WIND_CHARGE_BURST' {
	,FINALLIFE_AIR_JUMP(Seasons.FINAL_LIFE, SoundEvents.WIND_CHARGE_BURST)
	,FINALLIFE_DASH(Seasons.FINAL_LIFE, SoundEvents.WIND_CHARGE_BURST)
	//~}
	,FINALLIFE_ABILITY_SUMMON(Seasons.FINAL_LIFE, SoundEvents.WARDEN_EMERGE)
	,FINALLIFE_ABILITY_SUMMON_SUN(Seasons.FINAL_LIFE, IdentifierHelper.lifeseries("finallife_summon_sun"))
	,FINALLIFE_ABILITY_SUMMON_CHERRY(Seasons.FINAL_LIFE, IdentifierHelper.lifeseries("finallife_summon_cherry"))
	,FINALLIFE_SNAIL_PROTECT_BLOCK(Seasons.FINAL_LIFE, SoundEvents.SHIELD_BLOCK)
	,FINALLIFE_SNAIL_PROTECT_HIT(Seasons.FINAL_LIFE, SoundEvents.PLAYER_ATTACK_KNOCKBACK)
	,FINALLIFE_SNAIL_PROTECT_RETURN(Seasons.FINAL_LIFE, SoundEvents.ITEM_PICKUP)
	,FINALLIFE_SNAIL_PROTECT_READY(Seasons.FINAL_LIFE, IdentifierHelper.lifeseries("wildlife_snail_attack"))
	,FINALLIFE_SNAIL_PROTECT_ATTACK(Seasons.FINAL_LIFE, IdentifierHelper.lifeseries("wildlife_snail_attack"))
	,FINALLIFE_SNAIL_PROTECT_BURN(Seasons.FINAL_LIFE, IdentifierHelper.lifeseries("wildlife_snail_burn"))
	,FINALLIFE_SNAIL_PROTECT_DROWN(Seasons.FINAL_LIFE, IdentifierHelper.lifeseries("wildlife_snail_drown"))
	,FINALLIFE_SNAIL_PROTECT_FALL(Seasons.FINAL_LIFE, IdentifierHelper.lifeseries("wildlife_snail_fall"))
	,FINALLIFE_SNAIL_PROTECT_FLY(Seasons.FINAL_LIFE, IdentifierHelper.lifeseries("wildlife_snail_fly"))
	,FINALLIFE_SNAIL_PROTECT_LAVA(Seasons.FINAL_LIFE, IdentifierHelper.lifeseries("wildlife_snail_lava"))
	,FINALLIFE_SNAIL_PROTECT_PROPELLER(Seasons.FINAL_LIFE, IdentifierHelper.lifeseries("wildlife_snail_propeller"))
	,FINALLIFE_SNAIL_PROTECT_WALK(Seasons.FINAL_LIFE, IdentifierHelper.lifeseries("wildlife_snail_walk"))
	,FINALLIFE_SNAIL_PROTECT_HURT(Seasons.FINAL_LIFE, SoundEvents.HOSTILE_HURT)
	,FINALLIFE_SNAIL_PROTECT_DEATH(Seasons.FINAL_LIFE, SoundEvents.HOSTILE_DEATH)
	//? if <= 1.20.2 {
	/*,FINALLIFE_SNAIL_PROTECT_TELEPORT(Seasons.FINAL_LIFE, SoundEvents.ENDERMAN_TELEPORT)
	*///?} else {
	,FINALLIFE_SNAIL_PROTECT_TELEPORT(Seasons.FINAL_LIFE, SoundEvents.PLAYER_TELEPORT)
	//?}
	//? if <= 1.20.2 {
	/*,FINALLIFE_INVISIBILITY_START(Seasons.FINAL_LIFE, SoundEvents.ENDERMAN_TELEPORT)
	*///?} else {
	,FINALLIFE_INVISIBILITY_START(Seasons.FINAL_LIFE, SoundEvents.PLAYER_TELEPORT)
	//?}
	,FINALLIFE_INVISIBILITY_WARNING(Seasons.FINAL_LIFE, SoundEvents.BEACON_POWER_SELECT)
	//? if < 1.21 {
	/*,FINALLIFE_INVISIBILITY_END(Seasons.FINAL_LIFE, SoundEvents.ILLUSIONER_MIRROR_MOVE)
	*///?} else {
	,FINALLIFE_INVISIBILITY_END(Seasons.FINAL_LIFE, SoundEvents.VAULT_OPEN_SHUTTER)
	//?}
	//? if <= 1.20.3 {
	/*,FINALLIFE_GROUND_POUND(Seasons.FINAL_LIFE, SoundEvents.GENERIC_EXPLODE)
	*///?} else {
	,FINALLIFE_GROUND_POUND(Seasons.FINAL_LIFE, SoundEvents.MACE_SMASH_GROUND)
	//?}
	,FINALLIFE_THROW_END_CRYSTALS(Seasons.FINAL_LIFE, SoundEvents.END_PORTAL_FRAME_FILL)
	,FINALLIFE_SMOKE_SCREEN(Seasons.FINAL_LIFE, SoundEvents.GENERIC_EXTINGUISH_FIRE)
	,FINALLIFE_PARRY_START(Seasons.FINAL_LIFE, IdentifierHelper.lifeseries("finallife_parry"))
	,FINALLIFE_PARRY_HIT(Seasons.FINAL_LIFE, SoundEvents.SHIELD_BLOCK)
	,FINALLIFE_SUMMON_VEXES(Seasons.FINAL_LIFE, SoundEvents.EVOKER_PREPARE_SUMMON)
	,FINALLIFE_RIDE_RAVAGER_MOUNT(Seasons.FINAL_LIFE, SoundEvents.HORSE_SADDLE)
	,FINALLIFE_RIDE_RAVAGER_DESPAWN(Seasons.FINAL_LIFE, SoundEvents.ITEM_PICKUP)
	,FINALLIFE_RIDE_RAVAGER_MINING_MODE(Seasons.FINAL_LIFE, IdentifierHelper.lifeseries("finallife_ravager_mine"))
	,FINALLIFE_RIDE_RAVAGER_NORMAL_MODE(Seasons.FINAL_LIFE, IdentifierHelper.lifeseries("finallife_ravager_normal"))
	,FINALLIFE_RIDE_RAVAGER_LAND(Seasons.FINAL_LIFE, SoundEvents.RAVAGER_STEP)
	,FINALLIFE_RIDE_RAVAGER_AMBIENT(Seasons.FINAL_LIFE, SoundEvents.RAVAGER_AMBIENT)
	,FINALLIFE_RIDE_RAVAGER_HURT(Seasons.FINAL_LIFE, SoundEvents.RAVAGER_HURT)
	,FINALLIFE_RIDE_RAVAGER_DEATH(Seasons.FINAL_LIFE, SoundEvents.RAVAGER_DEATH)
	,FINALLIFE_RIDE_RAVAGER_STEP(Seasons.FINAL_LIFE, SoundEvents.RAVAGER_STEP)
	,FINALLIFE_ABILITY_THROWABLE_WEAPON_THROW(Seasons.FINAL_LIFE, SoundEvents.TRIDENT_THROW)
	,FINALLIFE_ABILITY_THROWABLE_WEAPON_HIT(Seasons.FINAL_LIFE, SoundEvents.PLAYER_ATTACK_STRONG)
	,FINALLIFE_ABILITY_THROWABLE_WEAPON_BREAK(Seasons.FINAL_LIFE, SoundEvents.ITEM_BREAK)
	,FINALLIFE_ABILITY_THROWABLE_WEAPON_AIR(Seasons.FINAL_LIFE, IdentifierHelper.lifeseries("finallife_fly_woosh"))
	,FINALLIFE_ABILITY_THROWABLE_WEAPON_CHARGING(Seasons.FINAL_LIFE, IdentifierHelper.lifeseries("finallife_throw_pull"))
	;

	final String name;
	final Seasons requiredSeason;
	final String defaultSoundId;
	String cachedSoundId;
	OptionalSoundEvent cachedSound = null;

	public static class OptionalSoundEvent {
		final Optional<SoundEvent> soundEvent;

		private OptionalSoundEvent(Optional<SoundEvent> soundEvent) {
			this.soundEvent = soundEvent;
		}

		public static OptionalSoundEvent empty() {
			return new OptionalSoundEvent(Optional.empty());
		}

		public static OptionalSoundEvent of(SoundEvent soundEvent) {
			return new OptionalSoundEvent(Optional.of(soundEvent));
		}

		public Optional<SoundEvent> get() {
			return soundEvent;
		}
	}

	ModifiableSound(Identifier sound) {
		this(null, SoundEvent.createVariableRangeEvent(sound));
	}

	ModifiableSound(SoundEvent sound) {
		this(null, sound);
	}

	ModifiableSound(Seasons season, Identifier sound) {
		this(season, SoundEvent.createVariableRangeEvent(sound));
	}

	ModifiableSound(Holder<SoundEvent> soundRef) {
		this(null, soundRef.value());
	}
	ModifiableSound(Seasons season, Holder<SoundEvent> soundRef) {
		this(season, soundRef.value());
	}

	ModifiableSound(Seasons season, SoundEvent sound) {
		this.requiredSeason = season;
		this.name = this.name().toLowerCase(Locale.ROOT).replace("_",".");
		//~ if >= 1.21.2 '.getLocation()' -> '.location()' {
		String soundId = sound.location().toString();
		//~}
		this.defaultSoundId = soundId;
		this.cachedSoundId = soundId;
		this.cachedSound = OptionalSoundEvent.of(sound);
	}

	public Optional<SoundEvent> get() {
		return ModifiableSoundManager.get(this);
	}

	public String getDefaultSoundId() {
		return defaultSoundId;
	}

	public String getCurrentSoundId() {
		if (!ModifiableSoundManager.isRegistered(this)) return defaultSoundId;
		Optional<SoundEvent> opt = get();
		if (opt.isEmpty()) return defaultSoundId;
		//~ if >= 1.21.2 '.getLocation()' -> '.location()' {
		return opt.get().location().toString();
		//~}
	}

	public void broadcast() {
		Optional<SoundEvent> soundEventOptional = this.get();
		if (soundEventOptional.isEmpty()) return;
		PlayerUtils.playSoundToPlayers(PlayerUtils.getAllPlayers(), soundEventOptional.get());
	}

	public void broadcast(float volume, float pitch) {
		Optional<SoundEvent> soundEventOptional = this.get();
		if (soundEventOptional.isEmpty()) return;
		PlayerUtils.playSoundToPlayers(PlayerUtils.getAllPlayers(), soundEventOptional.get(), volume, pitch);
	}

	public void play(ServerPlayer player) {
		Optional<SoundEvent> soundEventOptional = this.get();
		if (soundEventOptional.isEmpty()) return;
		PlayerUtils.playSoundToPlayer(player, soundEventOptional.get());
	}

	public void play(ServerPlayer player, float volume, float pitch) {
		Optional<SoundEvent> soundEventOptional = this.get();
		if (soundEventOptional.isEmpty()) return;
		PlayerUtils.playSoundToPlayer(player, soundEventOptional.get(), volume, pitch);
	}

	public void play(Collection<ServerPlayer> players) {
		Optional<SoundEvent> soundEventOptional = this.get();
		if (soundEventOptional.isEmpty()) return;
		PlayerUtils.playSoundToPlayers(players, soundEventOptional.get());
	}

	public void play(Collection<ServerPlayer> players, float volume, float pitch) {
		Optional<SoundEvent> soundEventOptional = this.get();
		if (soundEventOptional.isEmpty()) return;
		PlayerUtils.playSoundToPlayers(players, soundEventOptional.get(), volume, pitch);
	}

	public void playWithSource(Entity source, SoundSource soundCategory, float volume, float pitch) {
		Optional<SoundEvent> soundEventOptional = this.get();
		if (soundEventOptional.isEmpty()) return;
		PlayerUtils.playSoundWithSourceToPlayers(source, soundEventOptional.get(), soundCategory, volume, pitch);
	}

	public void playWithSource(Collection<ServerPlayer> players, Entity source, SoundSource soundCategory, float volume, float pitch) {
		Optional<SoundEvent> soundEventOptional = this.get();
		if (soundEventOptional.isEmpty()) return;
		PlayerUtils.playSoundWithSourceToPlayers(players, source, soundEventOptional.get(), soundCategory, volume, pitch);
	}

	public void playFromWorld(Level world, final double x, final double y, final double z, final SoundSource source, final float volume, final float pitch) {
		Optional<SoundEvent> soundEventOptional = this.get();
		if (soundEventOptional.isEmpty()) return;
		world.playSound(null, x, y, z, soundEventOptional.get(), source, volume, pitch);
	}

	public void playFromEntity(Entity entity, final float volume, final float pitch) {
		Optional<SoundEvent> soundEventOptional = this.get();
		if (soundEventOptional.isEmpty()) return;
		entity.playSound(soundEventOptional.get(), volume, pitch);
	}

	public void stop(ServerPlayer player) {
		player.connection.send(new ClientboundStopSoundPacket(IdentifierHelper.parse(getCurrentSoundId()), null));
	}

	public static void registerAllSounds() {
		for (ModifiableSound modifiableSound : ModifiableSound.values()) {
			if (modifiableSound.requiredSeason != null && currentSeason != null && currentSeason.getSeason() != modifiableSound.requiredSeason) continue;
			ModifiableSoundManager.register(modifiableSound.name, modifiableSound.defaultSoundId, modifiableSound.cachedSoundId);
		}
	}

	public static ModifiableSound fromName(String name) {
		if (name == null) return null;
		if (name.startsWith("sound.")) name = name.substring(6);
		for (ModifiableSound modifiableSound : ModifiableSound.values()) {
			if (modifiableSound.name.equals(name)) {
				return modifiableSound;
			}
		}
		return null;
	}
}
