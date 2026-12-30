package net.mat0u5.lifeseries.client.features;

import com.mojang.blaze3d.platform.NativeImage;
import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.client.LifeSeriesClient;
import net.mat0u5.lifeseries.network.packets.LifeSkinsTexturePayload;
import net.mat0u5.lifeseries.network.packets.simple.SimplePackets;
import net.mat0u5.lifeseries.utils.other.IdentifierHelper;
import net.mat0u5.lifeseries.utils.other.OtherUtils;
import net.mat0u5.matlib.events.OptionalEventReturn;
import net.mat0u5.matlib.utils.other.TextUtils;
import net.mat0u5.matlib.utils.other.Tuple;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

//? if >= 1.21.9 {
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.core.ClientAsset;
//?}
//? if > 1.20 {
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
//?}

//? if <= 26.3 {
/*import net.minecraft.client.renderer.texture.DynamicTexture;
 *///?} else {
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
//?}

public class LifeSkinsClient {

    //? if <= 1.20 {
    /*public static OptionalEventReturn<Identifier> onGetSkin(PlayerInfo info, Identifier originalReturn) {
    *///?} else {
    public static OptionalEventReturn<PlayerSkin> onGetSkin(PlayerInfo info, PlayerSkin originalReturn) {
    //?}
        if (isDisabled()) return OptionalEventReturn.pass();
        UUID uuid = OtherUtils.profileId(info.getProfile());

        var lifeSkins = LifeSkinsClient.getTexture(uuid);
        if (lifeSkins != null) {
            return OptionalEventReturn.of(lifeSkins);
        }
        return OptionalEventReturn.pass();
    }

    //? if <= 1.20 {
    /*private static final Map<String, Identifier> lifeSkinsTextures = new ConcurrentHashMap<>();
    *///?} else {
    private static final Map<String, Tuple<Identifier, PlayerSkin>> lifeSkinsTextures = new ConcurrentHashMap<>();
    //?}
    private static final Map<UUID, String> currentPlayerSkinIds = new ConcurrentHashMap<>();
    private static final Map<String, LifeSkinsTexturePayload> replayPayloads = new ConcurrentHashMap<>();
    //? if > 26.3
    private static final Map<String, TextureResources> lifeSkinsResources = new ConcurrentHashMap<>();

    public static void handleTexture(String skinName, String teamName, boolean slim, byte[] textureData) {
        String skinId = skinName+"_"+ teamName;
        try {
            Minecraft client = Minecraft.getInstance();

            var textureId = IdentifierHelper.lifeseries("dynamic/lifeskins/" + skinId.toLowerCase(Locale.ROOT));

            NativeImage image = NativeImage.read(new ByteArrayInputStream(textureData));

            //? if <= 1.21.4 {
            /*DynamicTexture texture = new DynamicTexture(image);
             *///?} else if <= 26.3 {
            /*DynamicTexture texture = new DynamicTexture(() -> skinId, image);
            *///?} else {
            TextureResources texture;
            try (image) {
                texture = TextureResources.from2dImage(() -> skinId, image);
            }
            //?}
            removeTexture(skinId);
            //? if <= 26.3 {
            /*client.getTextureManager().register(textureId, texture);
            *///?} else {
            client.getTextureManager().registerProvider(textureId, new ExternalTextureProvider(texture));
            lifeSkinsResources.put(skinId, texture);
            //?}
            replayPayloads.put(skinId, new LifeSkinsTexturePayload(skinName, teamName, slim, textureData));
            LifeSeries.LOGGER.info(TextUtils.formatString("Updated life skins texture '{}'", textureId));

            //? if <= 1.20 {
            /*lifeSkinsTextures.put(skinId, textureId);
            *///?} else if <= 1.21.6 {
            /*PlayerSkin.Model modelType = slim ? PlayerSkin.Model.SLIM : PlayerSkin.Model.WIDE;
            PlayerSkin skin = new PlayerSkin(textureId, "", null, null, modelType, false);
            lifeSkinsTextures.put(skinId, Tuple.of(textureId, skin));
            *///?} else {
            ClientAsset.DownloadedTexture resourceTexture = new ClientAsset.DownloadedTexture(textureId, "");
            PlayerModelType modelType = slim ? PlayerModelType.SLIM : PlayerModelType.WIDE;
            PlayerSkin skin = new PlayerSkin(resourceTexture, null, null, modelType, false);
            lifeSkinsTextures.put(skinId, Tuple.of(textureId, skin));
            //?}
        } catch (IOException e) {
            LifeSeries.LOGGER.error("Error while processing life skins texture '"+skinId+"'");
            e.printStackTrace();
        }
    }

    public static boolean isDisabled() {
        return LifeSeries.modFullyDisabled() && !LifeSeriesClient.isReplay;
    }

    public static void writeReplaySnapshot(Consumer<Packet<? super ClientGamePacketListener>> consumer) {
        //? if > 1.20 {
        replayPayloads.values().forEach(payload -> consumer.accept(new ClientboundCustomPayloadPacket(payload)));
        currentPlayerSkinIds.forEach((uuid, teamName) -> consumer.accept(new ClientboundCustomPayloadPacket(SimplePackets.LIFESKINS_PLAYER.generatePayload(List.of(uuid.toString(), teamName)))));
        //?}
    }

    public static void setCurrentSkinId(UUID uuid, String livesNum) {
        currentPlayerSkinIds.put(uuid, livesNum);
    }

    @Nullable
    //? if <= 1.20 {
    /*public static Identifier getTexture(UUID playerUUID) {
    *///?} else {
    public static PlayerSkin getTexture(UUID playerUUID) {
    //?}
        if (playerUUID == null) return null;
        String playerTeamName = currentPlayerSkinIds.get(playerUUID);
        if (playerTeamName == null) return null;
        //? if <= 1.20 {
        /*return lifeSkinsTextures.get(playerTeamName);
        *///?} else {
        Tuple<Identifier, PlayerSkin> lifeSkin = lifeSkinsTextures.get(playerTeamName);
        if (lifeSkin == null) return null;
        return lifeSkin.y;
        //?}
    }

    public static void reset() {
        clearTextures();
        currentPlayerSkinIds.clear();
    }

    public static void clearTextures() {
        for (String str : new ArrayList<>(lifeSkinsTextures.keySet())) {
            removeTexture(str);
        }
    }

    public static void removeTexture(String skinId) {
        replayPayloads.remove(skinId);
        var textureId = lifeSkinsTextures.remove(skinId);
        if (textureId != null) {
            //? if <= 1.20 {
            /*Minecraft.getInstance().getTextureManager().release(textureId);
            *///?} else {
            Minecraft.getInstance().getTextureManager().release(textureId.x);
            //?}
        }
        //? if > 26.3 {
        TextureResources resources = lifeSkinsResources.remove(skinId);
        if (resources != null) resources.close();
        //?}
    }
}
