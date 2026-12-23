package net.mat0u5.lifeseries.seasons.season.finallife;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.command.manager.CustomCommand;
import net.mat0u5.lifeseries.config.modifiable.ModifiableText;
import net.mat0u5.lifeseries.seasons.season.Seasons;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.InBetweenManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Ability;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.AbilityManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.SummonAbility;
import net.mat0u5.lifeseries.seasons.subin.SubInManager;
import net.mat0u5.lifeseries.utils.player.PlayerUtils;
import net.mat0u5.matlib.utils.other.TextUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class FinalLifeCommands extends CustomCommand {
	@Override
	public boolean isAllowed() {
		return LifeSeries.isSeason(Seasons.FINAL_LIFE);
	}
	@Override
	public Component getBannedText() {
		return Component.nullToEmpty("This command is only available when playing Final Life.");
	}

	public List<String> getAdminCommands() {
		return List.of("inbetween", "ability", "snail textures");
	}

	@Override
	public void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(
				literal("inbetween")
						.requires(requireAdmin())
						.then(literal("enter")
								.executes(context -> enterInBetween(context.getSource()))
								.then(argument("player", EntityArgument.players())
										.executes(context -> enterInBetween(context.getSource(), EntityArgument.getPlayers(context, "player")))
								)
						)
						.then(literal("exit")
								.executes(context -> exitInBetween(context.getSource()))
								.then(argument("player", EntityArgument.players())
										.executes(context -> exitInBetween(context.getSource(), EntityArgument.getPlayers(context, "player")))
								)
						)
						.then(literal("deaths")
								.executes(context -> getDeaths(context.getSource()))
								.then(literal("get")
										.executes(context -> getDeaths(context.getSource()))
										.then(argument("player", EntityArgument.player())
												.executes(context -> getDeaths(context.getSource(), EntityArgument.getPlayer(context, "player")))
										)
								)
								.then(literal("set")
										.then(argument("player", EntityArgument.player())
												.then(argument("amount", integerArg(0))
														.executes(context -> setDeaths(context.getSource(), EntityArgument.getPlayer(context, "player"), IntegerArgumentType.getInteger(context, "amount")))
												)
										)
								)
						)
		);
		dispatcher.register(
				literal("ability")
						.requires(requireAdmin())
						.then(literal("get")
								.executes(context -> getAbilities(context.getSource()))
								.then(argument("player", EntityArgument.player())
										.executes(context -> getAbilities(context.getSource(), EntityArgument.getPlayer(context, "player")))
								)
						)
						.then(literal("add")
								.then(argument("player", EntityArgument.players())
										.then(argument("ability", stringArg())
												.suggests(suggestList(FinalLifeCommands::getAbilityNamesSuggestion))
												.executes(context -> addAbility(context.getSource(), EntityArgument.getPlayers(context, "player"), StringArgumentType.getString(context, "ability")))
										)
								)
						)
						.then(literal("remove")
								.then(argument("player", EntityArgument.players())
										.then(argument("ability", stringArg())
												.suggests(suggestList(FinalLifeCommands::getAbilityNamesSuggestion))
												.executes(context -> removeAbility(context.getSource(), EntityArgument.getPlayers(context, "player"), StringArgumentType.getString(context, "ability")))
										)
								)
						)
						.then(literal("clear")
								.then(argument("player", EntityArgument.players())
										.executes(context -> clearAbilities(context.getSource(), EntityArgument.getPlayers(context, "player")))
								)
						)
						.then(literal("options")
								.then(literal("summon")
										.then(literal("add")
												.then(argument("player", stringArg())
														.suggests(suggestList(() -> PlayerUtils.getAllPlayers().stream().map(ServerPlayer::getScoreboardName).toList()))
														.executes(context -> addWaitingPlayer(context.getSource(), StringArgumentType.getString(context, "player"), null))
														.then(argument("animation", stringArg())
																.suggests(suggestList(() -> Arrays.stream(SummonAbility.SummonType.values()).map(type -> type.name().toLowerCase(Locale.ROOT)).toList()))
																.executes(context -> addWaitingPlayer(context.getSource(), StringArgumentType.getString(context, "player"), StringArgumentType.getString(context, "animation")))
														)
												)
										)
										.then(literal("remove")
												.then(argument("player", stringArg())
														.suggests(suggestList(() -> SummonAbility.getAllAwaitingSummon().stream().map(SubInManager::getNameFromUUID).toList()))
														.executes(context -> removeWaitingPlayer(context.getSource(), StringArgumentType.getString(context, "player")))
												)
										)
										.then(literal("list")
												.executes(context -> listWaitingPlayers(context.getSource()))
										)
										.then(literal("clear")
												.executes(context -> clearWaitingPlayers(context.getSource()))
										)
								)
						)
		);
	}

	public int enterInBetween(CommandSourceStack source) {
		List<ServerPlayer> players = new ArrayList<>();
		ServerPlayer self = source.getPlayer();
		if (self != null) players.add(self);
		return enterInBetween(source, players);
	}

	public int exitInBetween(CommandSourceStack source) {
		List<ServerPlayer> players = new ArrayList<>();
		ServerPlayer self = source.getPlayer();
		if (self != null) players.add(self);
		return exitInBetween(source, players);
	}

	public int enterInBetween(CommandSourceStack source, Collection<ServerPlayer> targets) {
		if (checkBanned(source)) return -1;
		int entered = 0;
		for (ServerPlayer player : targets) {
			if (InBetweenManager.enterInBetween(player)) entered++;
		}
		sendCommandFeedback(source, ModifiableText.FINALLIFE_INBETWEEN_COMMAND_ENTER.get(entered, TextUtils.pluralize("player", entered)));
		return entered;
	}

	public int exitInBetween(CommandSourceStack source, Collection<ServerPlayer> targets) {
		if (checkBanned(source)) return -1;
		int exited = 0;
		for (ServerPlayer player : targets) {
			if (!InBetweenManager.isInInBetween(player) && !InBetweenManager.hasInBetweenInstance(player)) continue;
			InBetweenManager.exitInBetween(player, null);
			exited++;
		}
		sendCommandFeedback(source, ModifiableText.FINALLIFE_INBETWEEN_COMMAND_EXIT.get(exited, TextUtils.pluralize("player", exited)));
		return exited;
	}

	public int getDeaths(CommandSourceStack source) {
		ServerPlayer self = source.getPlayer();
		if (self == null) return -1;
		return getDeaths(source, self);
	}

	public int getDeaths(CommandSourceStack source, ServerPlayer player) {
		if (checkBanned(source)) return -1;
		int deaths = InBetweenManager.getDeaths(player);
		sendCommandFeedbackQuiet(source, ModifiableText.FINALLIFE_INBETWEEN_COMMAND_DEATHS_GET.get(player, deaths, TextUtils.pluralize("death", deaths)));
		return deaths;
	}

	public int setDeaths(CommandSourceStack source, ServerPlayer player, int amount) {
		if (checkBanned(source)) return -1;
		InBetweenManager.setDeaths(player, amount);
		sendCommandFeedback(source, ModifiableText.FINALLIFE_INBETWEEN_COMMAND_DEATHS_SET.get(player, amount));
		return 1;
	}

	private static List<String> getAbilityNamesSuggestion() {
		List<String> names = new ArrayList<>();
		for (Abilities ability : Abilities.values()) {
			if (ability != Abilities.EMPTY) names.add(ability.name().toLowerCase(Locale.ROOT));
		}
		return names;
	}

	@Nullable
	private static Abilities parseAbility(CommandSourceStack source, String name) {
		for (Abilities ability : Abilities.values()) {
			if (ability != Abilities.EMPTY && ability.name().equalsIgnoreCase(name)) return ability;
		}
		sendCommandFailure(source, ModifiableText.FINALLIFE_ABILITIES_COMMAND_UNKNOWN.get(name));
		return null;
	}

	public int getAbilities(CommandSourceStack source) {
		ServerPlayer self = source.getPlayer();
		if (self == null) return -1;
		return getAbilities(source, self);
	}

	public int getAbilities(CommandSourceStack source, ServerPlayer player) {
		if (checkBanned(source)) return -1;
		List<Ability> abilities = AbilityManager.getPlayerAbilities(player);
		if (abilities.isEmpty()) {
			sendCommandFeedbackQuiet(source, ModifiableText.FINALLIFE_ABILITIES_COMMAND_GET_NONE.get(player));
			return 1;
		}
		List<String> titles = new ArrayList<>();
		for (Ability ability : abilities) {
			titles.add(ability.ability().title() + (ability.ability().isEnabled() ? "" : " (disabled)"));
		}
		sendCommandFeedbackQuiet(source, ModifiableText.FINALLIFE_ABILITIES_COMMAND_GET.get(player, String.join(", ", titles)));
		return 1;
	}

	public int addAbility(CommandSourceStack source, Collection<ServerPlayer> targets, String name) {
		if (checkBanned(source)) return -1;
		Abilities ability = parseAbility(source, name);
		if (ability == null) return -1;
		if (!ability.isEnabled()) {
			sendCommandFailure(source, ModifiableText.FINALLIFE_ABILITIES_COMMAND_DISABLED.get(ability.title()));
			return -1;
		}
		if (targets.size() == 1) {
			ServerPlayer player = targets.iterator().next();
			if (AbilityManager.hasAbility(player, ability)) {
				sendCommandFailure(source, ModifiableText.FINALLIFE_ABILITIES_COMMAND_ADD_ALREADY.get(player, ability.title()));
				return -1;
			}
		}

		int added = 0;
		for (ServerPlayer player : targets) {
			if (AbilityManager.hasAbility(player, ability)) continue;
			AbilityManager.addAbility(player, ability, false);
			added++;
		}
		if (targets.size() == 1) {
			sendCommandFeedback(source, ModifiableText.FINALLIFE_ABILITIES_COMMAND_ADD_SINGLE.get(targets.iterator().next(), ability.title()));
		}
		else {
			sendCommandFeedback(source, ModifiableText.FINALLIFE_ABILITIES_COMMAND_ADD_MULTIPLE.get(added, ability.title()));
		}
		return 1;
	}

	public int removeAbility(CommandSourceStack source, Collection<ServerPlayer> targets, String name) {
		if (checkBanned(source)) return -1;
		Abilities ability = parseAbility(source, name);
		if (ability == null) return -1;
		if (targets.size() == 1) {
			ServerPlayer player = targets.iterator().next();
			if (!AbilityManager.hasStoredAbility(player, ability)) {
				sendCommandFailure(source, ModifiableText.FINALLIFE_ABILITIES_COMMAND_REMOVE_MISSING.get(player, ability.title()));
				return -1;
			}
		}

		int removed = 0;
		for (ServerPlayer player : targets) {
			if (!AbilityManager.hasStoredAbility(player, ability)) continue;
			AbilityManager.removeAbility(player, ability);
			removed++;
		}
		if (targets.size() == 1) {
			sendCommandFeedback(source, ModifiableText.FINALLIFE_ABILITIES_COMMAND_REMOVE_SINGLE.get(ability.title(), targets.iterator().next()));
		}
		else {
			sendCommandFeedback(source, ModifiableText.FINALLIFE_ABILITIES_COMMAND_REMOVE_MULTIPLE.get(ability.title(), removed));
		}
		return 1;
	}

	public int clearAbilities(CommandSourceStack source, Collection<ServerPlayer> targets) {
		if (checkBanned(source)) return -1;
		if (targets.size() == 1) {
			ServerPlayer player = targets.iterator().next();
			if (AbilityManager.getPlayerAbilities(player).isEmpty()) {
				sendCommandFailure(source, ModifiableText.FINALLIFE_ABILITIES_COMMAND_GET_NONE.get(player));
				return -1;
			}
		}

		int cleared = 0;
		for (ServerPlayer player : targets) {
			if (AbilityManager.getPlayerAbilities(player).isEmpty()) continue;
			AbilityManager.clearAbilities(player);
			cleared++;
		}
		if (targets.size() == 1) {
			sendCommandFeedback(source, ModifiableText.FINALLIFE_ABILITIES_COMMAND_CLEAR_SINGLE.get(targets.iterator().next()));
		}
		else {
			sendCommandFeedback(source, ModifiableText.FINALLIFE_ABILITIES_COMMAND_CLEAR_MULTIPLE.get(cleared));
		}
		return 1;
	}

	@Nullable
	private static UUID parsePlayer(CommandSourceStack source, String name) {
		UUID uuid = SubInManager.getUUIDFromNameOrUUID(name);
		if (uuid == null) {
			sendCommandFailure(source, ModifiableText.FINALLIFE_ABILITIES_SUMMON_UNKNOWN.get(name));
		}
		return uuid;
	}

	public int addWaitingPlayer(CommandSourceStack source, String name, @Nullable String animation) {
		if (checkBanned(source)) return -1;
		UUID uuid = parsePlayer(source, name);
		if (uuid == null) return -1;

		SummonAbility.SummonType forcedType = null;
		if (animation != null) {
			try {
				forcedType = SummonAbility.SummonType.valueOf(animation.toUpperCase(Locale.ROOT));
			}
			catch (Exception ignored) {
				sendCommandFailure(source, ModifiableText.FINALLIFE_ABILITIES_SUMMON_COMMAND_UNKNOWN_ANIMATION.get(animation));
				return -1;
			}
		}
		if ((SummonAbility.waitingPlayers.contains(uuid) && forcedType == null) || SummonAbility.isSummoned(SubInManager.subOrSubout(uuid))) {
			sendCommandFailure(source, ModifiableText.FINALLIFE_ABILITIES_SUMMON_COMMAND_ADD_ALREADY.get(name));
			return -1;
		}
		SummonAbility.addWaitingPlayer(uuid, forcedType);
		if (forcedType == null) {
			sendCommandFeedbackQuiet(source, ModifiableText.FINALLIFE_ABILITIES_SUMMON_COMMAND_ADD.get(name));
		}
		else {
			sendCommandFeedbackQuiet(source, ModifiableText.FINALLIFE_ABILITIES_SUMMON_COMMAND_ADD_ANIMATION.get(name, forcedType.name().toLowerCase(Locale.ROOT)));
		}
		return 1;
	}

	public int removeWaitingPlayer(CommandSourceStack source, String name) {
		if (checkBanned(source)) return -1;
		UUID uuid = parsePlayer(source, name);
		if (uuid == null) return -1;

		if (!SummonAbility.getAllAwaitingSummon().contains(uuid)) {
			sendCommandFailure(source, ModifiableText.FINALLIFE_ABILITIES_SUMMON_COMMAND_REMOVE_MISSING.get(name));
			return -1;
		}
		SummonAbility.removeWaitingPlayer(uuid);
		sendCommandFeedbackQuiet(source, ModifiableText.FINALLIFE_ABILITIES_SUMMON_COMMAND_REMOVE.get(name));
		return 1;
	}

	public int listWaitingPlayers(CommandSourceStack source) {
		if (checkBanned(source)) return -1;
		List<UUID> waitingPlayers = SummonAbility.getAllAwaitingSummon();
		if (waitingPlayers.isEmpty()) {
			sendCommandFailure(source, ModifiableText.FINALLIFE_ABILITIES_SUMMON_COMMAND_NONE.get());
			return -1;
		}

		List<String> names = waitingPlayers.stream().map(uuid -> {
			SummonAbility.SummonType forcedType = SummonAbility.forcedTypes.get(uuid);
			return SubInManager.getNameFromUUID(uuid) + (forcedType == null ? "" : " (" + forcedType.name().toLowerCase(Locale.ROOT) + ")");
		}).toList();
		sendCommandFeedbackQuiet(source, ModifiableText.FINALLIFE_ABILITIES_SUMMON_COMMAND_LIST.get(String.join(", ", names)));
		return 1;
	}

	public int clearWaitingPlayers(CommandSourceStack source) {
		if (checkBanned(source)) return -1;
		List<UUID> waitingPlayers = SummonAbility.getAllAwaitingSummon();
		if (waitingPlayers.isEmpty()) {
			sendCommandFailure(source, ModifiableText.FINALLIFE_ABILITIES_SUMMON_COMMAND_NONE.get());
			return -1;
		}

		waitingPlayers.forEach(SummonAbility::removeWaitingPlayer);
		sendCommandFeedbackQuiet(source, ModifiableText.FINALLIFE_ABILITIES_SUMMON_COMMAND_CLEAR.get());
		return 1;
	}
}
