package net.mat0u5.lifeseries.client.compatibilities;

import de.maxhenkel.voicechat.voice.client.ClientManager;
import de.maxhenkel.voicechat.voice.client.ClientPlayerStateManager;

public class VoicechatClient {
    public static boolean shouldBeMuted = false;
    private static boolean unmuteAfterServerMute = false;

    public static void checkMute() {
        if (shouldBeMuted && !isMuted()) {
            setMuted(true);
        }
    }

    public static void setServerMuted(boolean muted) {
        if (muted) {
            if (isMuted()) return;
            unmuteAfterServerMute = true;
            setMuted(true);
        }
        else if (unmuteAfterServerMute) {
            unmuteAfterServerMute = false;
            setMuted(false);
        }
    }

    public static boolean isMuted() {
        ClientPlayerStateManager playerStates = ClientManager.getPlayerStateManager();
        return playerStates.isMuted();
    }

    public static void setMuted(boolean muted) {
        ClientPlayerStateManager playerStates = ClientManager.getPlayerStateManager();
        playerStates.setMuted(muted);
    }
}
