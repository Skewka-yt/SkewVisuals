package com.skew.visuals.manager;

import com.skew.visuals.SkewVisualsClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;

import java.util.HashSet;
import java.util.Set;

public class FriendManager {
    private static final Set<String> ONLINE_FRIENDS = new HashSet<>();

    public static void tick(Minecraft client) {
        if (client.getConnection() == null || client.player == null) return;
        Set<String> currentOnline = new HashSet<>();
        for (PlayerInfo entry : client.getConnection().getOnlinePlayers()) {
            String name = entry.getProfile().name();
            for (String friend : SkewVisualsClient.CONFIG.friends) {
                if (friend.equalsIgnoreCase(name)) {
                    currentOnline.add(friend.toLowerCase());
                    if (!ONLINE_FRIENDS.contains(friend.toLowerCase())) {
                        client.player.displayClientMessage(Component.literal("§b[Skew Visuals] §aДруг " + name + " зашёл на сервер!"), false);
                    }
                }
            }
        }
        ONLINE_FRIENDS.clear();
        ONLINE_FRIENDS.addAll(currentOnline);
    }

    public static boolean isOnline(String name) {
        return name != null && ONLINE_FRIENDS.contains(name.toLowerCase());
    }
}
