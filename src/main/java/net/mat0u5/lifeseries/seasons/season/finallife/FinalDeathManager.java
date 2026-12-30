package net.mat0u5.lifeseries.seasons.season.finallife;

import net.mat0u5.lifeseries.network.LifeSeriesNetworkHandlerServer;
import net.mat0u5.lifeseries.seasons.season.Season;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.InBetweenManager;
import net.mat0u5.lifeseries.seasons.season.nicelife.NiceLife;
import net.mat0u5.lifeseries.utils.interfaces.IPlayer;
import net.mat0u5.lifeseries.utils.player.PlayerUtils;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.border.WorldBorder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static net.mat0u5.lifeseries.LifeSeries.livesManager;
//? if <= 1.21.6
//import static net.mat0u5.matlib.MatLib.server;

public class FinalDeathManager {
	public static final ConfigRef<Boolean> ENABLED = ConfigRef.of(() -> FinalLifeConfig.get().FINAL_DEATH_AUTOMATIC);
	private static final int COLOR_TICKS = 20 * 20;
	private static final int SHRINK_TICKS = 60 * 20;
	private final Map<WorldBorder, SavedBorder> savedBorders = new HashMap<>();
	private WorldBorder shrinkingBorder = null;
	private UUID winner = null;
	private int ticks = 0;
	private double startSize = 0;
	private boolean finished = false;

	private record SavedBorder(double x, double z, double size) {}

	public void onPlayerDeath(ServerPlayer player, boolean wasAlive) {
		if (winner != null || !wasAlive || !ENABLED.get()) return;
		List<ServerPlayer> alive = livesManager.getAlivePlayers();
		if (alive.size() != 1 || alive.get(0) == player) return;
		winner = alive.get(0).getUUID();
		ticks = 0;
		startSize = getBorder(alive.get(0)).getSize();
		finished = false;
	}

	public void tick() {
		if (winner == null) return;
		List<ServerPlayer> others = livesManager.getAlivePlayers();
		others.removeIf(player -> player.getUUID().equals(winner));
		if (!ENABLED.get() || !others.isEmpty()) {
			stop();
			return;
		}
		ServerPlayer player = PlayerUtils.getPlayer(winner);
		if (finished) {
			if (player != null && InBetweenManager.isInInBetween(player)) restoreBorders();
			return;
		}
		if (player == null || InBetweenManager.isInInBetween(player) || livesManager.isDead(player)) {
			finished = player != null && livesManager.isDead(player);
			pauseShrinking();
			return;
		}

		ticks++;
		if (ticks <= COLOR_TICKS) {
			setColors(ticks / (double) COLOR_TICKS);
		}
		ServerLevel level = ((IPlayer) player).ls$getServerLevel();
		WorldBorder border = getBorder(player);
		savedBorders.putIfAbsent(border, new SavedBorder(border.getCenterX(), border.getCenterZ(), border.getSize()));
		//? if <= 1.21.6 {
		/*double scale = level.dimensionType().coordinateScale();
		border.setCenter(player.getX() * scale, player.getZ() * scale);
		*///?} else {
		border.setCenter(player.getX(), player.getZ());
		//?}
		if (ticks < SHRINK_TICKS) {
			if (border != shrinkingBorder) {
				pauseShrinking();
				shrinkingBorder = border;
				double size = Mth.lerp(ticks / (double) SHRINK_TICKS, startSize, 1);
				//? if <= 1.21.9 {
				/*border.lerpSizeBetween(size, 1, (SHRINK_TICKS - ticks) * 50L);
				*///?} else {
				border.lerpSizeBetween(size, 1, SHRINK_TICKS - ticks, level.getGameTime());
				//?}
			}
			return;
		}

		finished = true;
		shrinkingBorder = null;
		border.setSize(1);
		livesManager.setPlayerLives(player, 1); // In case they have more lives
		//? if <= 1.21 {
		/*player.kill();
		*///?} else {
		player.kill(level);
		//?}
	}

	public void stop() {
		restoreBorders();
		if (winner != null && ticks > 0) {
			setColors(0);
		}
		winner = null;
	}

	private void restoreBorders() {
		savedBorders.forEach((border, saved) -> {
			border.setCenter(saved.x(), saved.z());
			border.setSize(saved.size());
		});
		savedBorders.clear();
		shrinkingBorder = null;
	}

	private void pauseShrinking() {
		if (shrinkingBorder != null) {
			shrinkingBorder.setSize(shrinkingBorder.getSize());
		}
		shrinkingBorder = null;
	}

	private static WorldBorder getBorder(ServerPlayer player) {
		//? if <= 1.21.6 {
		/*return server.overworld().getWorldBorder();
		*///?} else {
		return ((IPlayer) player).ls$getServerLevel().getWorldBorder();
		//?}
	}

	private static void setColors(double progress) {
		Season.skyColor = progress == 0 ? null : NiceLife.RED_WINTER_SKY.scale(progress);
		Season.fogColor = progress == 0 ? null : NiceLife.RED_WINTER_FOG.scale(progress);
		Season.cloudColor = progress == 0 ? null : progress < 1 ? Season.fogColor : NiceLife.RED_WINTER_CLOUDS;
		Season.skyColorSetMode = false;
		Season.fogColorSetMode = false;
		Season.cloudColorSetMode = progress >= 1;
		LifeSeriesNetworkHandlerServer.sendColorPackets(PlayerUtils.getAllPlayers());
	}
}
