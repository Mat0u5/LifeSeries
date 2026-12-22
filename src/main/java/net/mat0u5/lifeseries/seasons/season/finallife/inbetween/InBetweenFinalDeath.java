package net.mat0u5.lifeseries.seasons.season.finallife.inbetween;

import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.config.modifiable.ModifiableText;
import net.mat0u5.lifeseries.network.packets.simple.SimplePackets;
import net.mat0u5.lifeseries.seasons.season.finallife.FinalLife;
import net.mat0u5.lifeseries.seasons.season.finallife.boogeyman.FinalLifeBoogeymanManager;
import net.mat0u5.lifeseries.utils.world.DatapackIntegration;
import net.mat0u5.matlib.utils.other.TextUtils;
import net.mat0u5.matlib.utils.world.LevelUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundClearTitlesPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.*;

import static net.mat0u5.lifeseries.LifeSeries.currentSeason;
import static net.mat0u5.matlib.MatLib.server;

public class InBetweenFinalDeath {
	public static final int PATH_PARTICLES_END = 60;
	public static final int PARTICLES_START = 140;
	public static final int BLACK_SCREEN = 240;
	public static final int CREDITS_START = 300;
	public static final int CREDITS_END_SOUND = CREDITS_START + 492;
	public static final int EXIT = CREDITS_START + 780;

	private record DeathPos(ResourceKey<Level> dimension, Vec3 pos, float yaw, float pitch) {}
	private static final Map<UUID, DeathPos> finalDeaths = new HashMap<>();

	public static void onFinalDeath(ServerPlayer player) {
		if (!InBetweenManager.ENABLED.get() || FinalLifeBoogeymanManager.isFinalLifeBoogeyman(player)) return;
		finalDeaths.put(player.getUUID(), new DeathPos(player.level().dimension(), player.position(), player.getYRot(), player.getXRot()));
	}

	public static boolean hasFinalDied(ServerPlayer player) {
		return finalDeaths.containsKey(player.getUUID());
	}

	public static void onEntered(ServerPlayer player) {
		player.connection.send(new ClientboundClearTitlesPacket(true));
		ModifiableSound.FINALLIFE_FINAL_DEATH.play(player);
		SimplePackets.IN_BETWEEN_CREDITS.sendToClient(getCredits(), player);
	}

	public static void tick(ServerPlayer player, InBetweenInstance instance) {
		if (instance.age == CREDITS_START) {
			ModifiableSound.FINALLIFE_CREDITS.play(player);
			SimplePackets.IN_BETWEEN_CREDITS.sendToClient(getCredits(), player);
		}
		if (instance.age == CREDITS_END_SOUND) ModifiableSound.FINALLIFE_CREDITS_END.play(player);
		if (instance.age >= EXIT) exit(player);
	}

	public static void exit(ServerPlayer player) {
		DeathPos death = finalDeaths.remove(player.getUUID());
		InBetweenManager.startEnterTransition(player);
		InBetweenManager.discardInstance(player);
		DatapackIntegration.EVENT_FINALLIFE_DEATH_CREDITS_END_TELEPORT.trigger(new DatapackIntegration.Events.MacroEntry("Player", player.getScoreboardName()));
		if (DatapackIntegration.EVENT_FINALLIFE_DEATH_CREDITS_END_TELEPORT.isCanceled()) return;

		ServerLevel level = death == null || server == null ? null : server.getLevel(death.dimension());
		if (level == null) {
			InBetweenManager.exitInBetween(player, null);
			return;
		}
		LevelUtils.teleport(player, level, death.pos(), death.yaw(), death.pitch());
	}

	private static List<String> getCredits() {
		if (!(currentSeason instanceof FinalLife finalLife)) {
			return List.of("", "");
		}

		FinalLifeBoogeymanManager bm = finalLife.finalLifeBoogeymanManager;
		List<UUID> boogeymen = bm.isEnabled() ? bm.getBoogeymen() : List.of();
		Component asText = boogeymen.size() <= 1 ? ModifiableText.FINALLIFE_CREDITS_BOOGEYMAN_AS.get(bm.getBoogeymanUsername()) : ModifiableText.FINALLIFE_CREDITS_BOOGEYMEN_AS.get();
		List<Component> credits = new ArrayList<>(List.of(ModifiableText.FINALLIFE_CREDITS_FEATURING.get(), asText));
		if (boogeymen.isEmpty()) credits.add(ModifiableText.FINALLIFE_CREDITS_NO_BOOGEYMAN.get());
		for (int i = 0; i < boogeymen.size(); i++) {
			String name = FinalLifeBoogeymanManager.getRealName(boogeymen.get(i));
			credits.add(ModifiableText.FINALLIFE_CREDITS_BOOGEYMAN.get(i < boogeymen.size() - 1 ? name + "," : name));
		}
		return credits.stream().map(TextUtils::textToLegacyString).toList();
	}
}
