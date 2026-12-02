package com.kaleblangley.ring_of_the_hundred_curses.client.advancement;

import com.kaleblangley.ring_of_the_hundred_curses.network.CurseAdvancementPacket;
import com.kaleblangley.ring_of_the_hundred_curses.network.ModNetwork;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/** Sends client-only curse checks to the server once per curse and connection. */
public final class CurseAdvancementClient {
    private static final Set<String> REQUESTED = new HashSet<>();
    /** 玩家已经触发过的诅咒，由服务端同步。 */
    private static final Set<String> TRIGGERED = new HashSet<>();
    private static int triggeredVersion;

    private CurseAdvancementClient() {
    }

    public static void request(String curseId) {
        if (REQUESTED.add(curseId)) {
            ModNetwork.CHANNEL.sendToServer(new CurseAdvancementPacket(curseId));
        }
    }

    public static void receiveTriggered(Collection<String> curseIds) {
        TRIGGERED.clear();
        TRIGGERED.addAll(curseIds);
        triggeredVersion++;
    }

    public static boolean isTriggered(String curseId) {
        return TRIGGERED.contains(curseId);
    }

    /** 触发状态的版本号，状态变化时会自增，用于刷新缓存。 */
    public static int triggeredVersion() {
        return triggeredVersion;
    }

    public static void reset() {
        REQUESTED.clear();
        TRIGGERED.clear();
        triggeredVersion++;
    }
}
