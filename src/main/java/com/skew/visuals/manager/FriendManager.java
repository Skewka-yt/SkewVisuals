package com.skew.visuals.manager;

import com.skew.visuals.SkewVisualsClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.LiteralText;

import java.util.HashSet;
import java.util.Set;

public class FriendManager {
    private static final Set<String> ONLINE_FRIENDS = new HashSet<>();

    public static void tick(MinecraftClient client) {
        if (client.getNetworkHandler() == null || client.player == null) return;
        Set<String> currentOnline = new HashSet<>();
        for (PlayerListEntry entry : client.getNetworkHandler().getPlayerList()) {
            String name = entry.getProfile().getName();
            for (String friend : SkewVisualsClient.CONFIG.friends) {
                if (friend.equalsIgnoreCase(name)) {
                    currentOnline.add(friend.toLowerCase());
                    if (!ONLINE_FRIENDS.contains(friend.toLowerCase())) {
                        client.player.sendMessage(new LiteralText("§b[Skew Visuals] §aДруг " + name + " зашёл на сервер!"), false);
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
