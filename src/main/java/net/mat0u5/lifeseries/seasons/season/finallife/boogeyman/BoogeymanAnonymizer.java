package net.mat0u5.lifeseries.seasons.season.finallife.boogeyman;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.util.AttributeKey;
import net.mat0u5.lifeseries.mixin.ConnectionAccessor;
import net.mat0u5.lifeseries.mixin.PlayerListS2CPacketAccessor;
import net.mat0u5.lifeseries.utils.player.PlayerUtils;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketListener;
import net.minecraft.network.chat.OutgoingChatMessage;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerStatusPacketListenerImpl;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static net.mat0u5.matlib.MatLib.server;

//? if <= 1.20 {
/*import net.minecraft.server.network.ServerGamePacketListenerImpl;
*///?} else {
import net.mat0u5.lifeseries.utils.other.OtherUtils;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
//?}

public class BoogeymanAnonymizer {
	private static final AttributeKey<List<Rule>> RULES = AttributeKey.valueOf("lifeseries_boogeyman_rules");
	private static final UUID NOBODY = new UUID(0, 0);
	private static final Map<UUID, UUID> fakeUUIDs = new HashMap<>();
	private static final Set<UUID> hidden = new HashSet<>();
	private static final Set<UUID> listed = new HashSet<>();
	private static String fakeName = FinalLifeBoogeymanManager.DEFAULT_USERNAME;
	private static volatile List<Rule> currentRules = List.of();
	private static volatile LogTokens logTokens = null;
	public static final ThreadLocal<UUID> voiceReceiver = new ThreadLocal<>();

	public static boolean setHidden(ServerPlayer player, boolean hide) {
		if (hidden.contains(player.getUUID()) == hide) return false;
		Packet<?> info = new ClientboundPlayerInfoRemovePacket(List.of(player.getUUID()));
		Packet<?> entity = new ClientboundRemoveEntitiesPacket(player.getId());
		for (ServerPlayer other : PlayerUtils.getAllPlayers()) {
			if (other == player) continue;
			other.connection.send(info);
			other.connection.send(entity);
		}
		if (hide) {
			hidden.add(player.getUUID());
		}
		else {
			hidden.remove(player.getUUID());
		}
		publish();
		return true;
	}

	public static boolean hidesFrom(@Nullable Entity viewer, Entity target) {
		return viewer instanceof ServerPlayer && target instanceof ServerPlayer && viewer != target && hidden.contains(target.getUUID());
	}

	public static void update(Collection<UUID> boogeymen, String boogeymanName) {
		listed.clear();
		listed.addAll(boogeymen);
		fakeName = boogeymanName;
		hidden.removeIf(uuid -> !listed.contains(uuid) && PlayerUtils.getPlayer(uuid) == null);
		if (server != null) {
			for (UUID uuid : listed) {
				String realName = FinalLifeBoogeymanManager.getRealName(uuid);
				if (server.getScoreboard().getPlayersTeam(realName) != null) {
					server.getScoreboard().removePlayerFromTeam(realName);
				}
			}
		}
		publish();
	}

	private static void publish() {
		List<Rule> rules = hidden.stream().flatMap(uuid -> Rule.of(uuid, fakeUUIDs.computeIfAbsent(uuid, u -> UUID.randomUUID())).stream()).toList();
		currentRules = rules;
		publishLogTokens();
		if (server == null || server.getConnection() == null) return;
		List<Connection> connections = server.getConnection().getConnections();
		synchronized (connections) {
			for (Connection connection : connections) {
				Channel channel = ((ConnectionAccessor) connection).ls$getChannel();
				if (channel != null) channel.eventLoop().execute(() -> channel.attr(RULES).set(rules));
			}
		}
	}

	private static void publishLogTokens() {
		Set<UUID> uuids = new HashSet<>(listed);
		uuids.addAll(hidden);
		Map<String, String> replacements = new HashMap<>();
		List<String> patterns = new ArrayList<>();
		for (UUID uuid : uuids) {
			UUID fake = fakeUUIDs.computeIfAbsent(uuid, u -> UUID.randomUUID());
			replacements.put(uuid.toString(), fake.toString());
			replacements.put(undashed(uuid), undashed(fake));
			patterns.add("(?i:" + uuid + "|" + undashed(uuid) + ")");
			String name = FinalLifeBoogeymanManager.getRealName(uuid);
			if (name.length() >= 3 && !name.equals(fakeName) && !name.equals(uuid.toString())) {
				patterns.add("(?<![A-Za-z0-9_])" + Pattern.quote(name) + "(?![A-Za-z0-9_])");
			}
		}
		logTokens = patterns.isEmpty() ? null : new LogTokens(Pattern.compile(String.join("|", patterns)), replacements, fakeName);
	}

	public static boolean hasLogTokens() {
		return logTokens != null;
	}

	public static String sanitizeLog(String message) {
		LogTokens tokens = logTokens;
		if (tokens == null || message == null) return message;
		return tokens.pattern.matcher(message).replaceAll(match -> Matcher.quoteReplacement(tokens.replacements.getOrDefault(match.group().toLowerCase(Locale.ROOT), tokens.fakeName)));
	}

	public static OutgoingChatMessage disguiseChat(ServerPlayer receiver, OutgoingChatMessage message) {
		if (!(message instanceof OutgoingChatMessage.Player playerMessage)) return message;
		UUID sender = playerMessage.message().link().sender();
		if (sender.equals(receiver.getUUID()) || !hidden.contains(sender)) return message;
		return new OutgoingChatMessage.Disguised(playerMessage.content());
	}

	public static Packet<?> filterPacket(ChannelHandlerContext ctx, Packet<?> packet) {
		if (!(packet instanceof ClientboundPlayerInfoUpdatePacket info) || !info.actions().contains(ClientboundPlayerInfoUpdatePacket.Action.INITIALIZE_CHAT)) return packet;
		List<Rule> rules = getRules(ctx);
		UUID owner = getOwner(ctx);
		if (rules.isEmpty() || owner == null) return packet;
		List<ClientboundPlayerInfoUpdatePacket.Entry> entries = info.entries().stream()
				.map(entry -> entry.chatSession() != null && !entry.profileId().equals(owner) && rules.stream().anyMatch(rule -> rule.uuid.equals(entry.profileId())) ? withoutChatSession(entry) : entry)
				.toList();
		if (entries.equals(info.entries())) return packet;
		ClientboundPlayerInfoUpdatePacket copy = new ClientboundPlayerInfoUpdatePacket(info.actions(), List.of());
		((PlayerListS2CPacketAccessor) copy).setEntries(entries);
		return copy;
	}

	private static ClientboundPlayerInfoUpdatePacket.Entry withoutChatSession(ClientboundPlayerInfoUpdatePacket.Entry entry) {
		//? if <= 1.21 {
		/*return new ClientboundPlayerInfoUpdatePacket.Entry(entry.profileId(), entry.profile(), entry.listed(), entry.latency(), entry.gameMode(), entry.displayName(), null);
		*///?} else if <= 1.21.2 {
		/*return new ClientboundPlayerInfoUpdatePacket.Entry(entry.profileId(), entry.profile(), entry.listed(), entry.latency(), entry.gameMode(), entry.displayName(), entry.listOrder(), null);
		*///?} else {
		return new ClientboundPlayerInfoUpdatePacket.Entry(entry.profileId(), entry.profile(), entry.listed(), entry.latency(), entry.gameMode(), entry.displayName(), entry.showHat(), entry.listOrder(), null);
		//?}
	}

	public static void rewriteOutgoing(ChannelHandlerContext ctx, ByteBuf buf) {
		UUID owner = getOwner(ctx);
		if (owner != null) replace(buf, getRules(ctx), owner, false);
	}

	public static void rewriteIncoming(ChannelHandlerContext ctx, ByteBuf buf) {
		UUID owner = getOwner(ctx);
		if (owner != null) replace(buf, getRules(ctx), owner, true);
	}

	public static byte[] rewriteVoice(byte[] bytes) {
		UUID receiver = voiceReceiver.get();
		if (receiver != null) replace(Unpooled.wrappedBuffer(bytes), currentRules, receiver, false);
		return bytes;
	}

	private static List<Rule> getRules(ChannelHandlerContext ctx) {
		List<Rule> rules = ctx.channel().attr(RULES).get();
		return rules != null ? rules : currentRules;
	}

	@Nullable
	private static UUID getOwner(ChannelHandlerContext ctx) {
		Connection connection = ctx.pipeline().get(Connection.class);
		if (connection == null) return null;
		PacketListener listener = connection.getPacketListener();
		//? if <= 1.20 {
		/*if (listener instanceof ServerGamePacketListenerImpl game) return game.player.getUUID();
		*///?} else {
		if (listener instanceof ServerCommonPacketListenerImpl common) return OtherUtils.profileId(common.getOwner());
		//?}
		if (listener instanceof ServerStatusPacketListenerImpl) return NOBODY;
		return null;
	}

	private static void replace(ByteBuf buf, List<Rule> rules, UUID owner, boolean incoming) {
		if (rules.isEmpty() || buf.isReadOnly()) return;
		int end = buf.writerIndex();
		for (int i = buf.readerIndex(); i < end; i++) {
			for (Rule rule : rules) {
				byte[] from = incoming ? rule.fake : rule.real;
				if (!matches(buf, i, end, from) || rule.uuid.equals(owner)) continue;
				buf.setBytes(i, incoming ? rule.real : rule.fake);
				i += from.length - 1;
				break;
			}
		}
	}

	private static boolean matches(ByteBuf buf, int index, int end, byte[] pattern) {
		if (index + pattern.length > end) return false;
		for (int i = 0; i < pattern.length; i++) {
			if (buf.getByte(index + i) != pattern[i]) return false;
		}
		return true;
	}

	private static String undashed(UUID uuid) {
		return uuid.toString().replace("-", "");
	}

	private record Rule(UUID uuid, byte[] real, byte[] fake) {
		static List<Rule> of(UUID real, UUID fake) {
			return List.of(
					new Rule(real, bytes(real), bytes(fake)),
					new Rule(real, real.toString().getBytes(StandardCharsets.US_ASCII), fake.toString().getBytes(StandardCharsets.US_ASCII)),
					new Rule(real, undashed(real).getBytes(StandardCharsets.US_ASCII), undashed(fake).getBytes(StandardCharsets.US_ASCII))
			);
		}

		private static byte[] bytes(UUID uuid) {
			return ByteBuffer.allocate(16).putLong(uuid.getMostSignificantBits()).putLong(uuid.getLeastSignificantBits()).array();
		}
	}

	private record LogTokens(Pattern pattern, Map<String, String> replacements, String fakeName) {}
}
