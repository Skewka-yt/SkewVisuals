package com.skew.visuals.manager;

import com.skew.visuals.SkewVisualsClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.LiteralText;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FriendManager {
    public static final List<String> VIP_TEAM = Arrays.asList("SKEW_YT", "Km1t1ion_YT", "syxar1k");
    private static final Set<String> onlineCache = new HashSet<>();

    public static boolean isFriendOrVip(String name) {
        if (name == null) return false;
        for (String vip : VIP_TEAM) {
            if (vip.equalsIgnoreCase(name)) return true;
        }
        for (String f : SkewVisualsClient.CONFIG.friends) {
            if (f.equalsIgnoreCase(name)) return true;
        }
        return false;
    }

    public static void addFriend(String name) {
        if (name == null || name.trim().isEmpty()) return;
        String clean = name.trim();
        if (!SkewVisualsClient.CONFIG.friends.contains(clean)) {
            SkewVisualsClient.CONFIG.friends.add(clean);
            SkewVisualsClient.CONFIG.save();
        }
    }

    public static void removeFriend(String name) {
        SkewVisualsClient.CONFIG.friends.removeIf(f -> f.equalsIgnoreCase(name));
        SkewVisualsClient.CONFIG.save();
    }

    public static boolean isPlayerOnline(String name) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.getNetworkHandler() == null) return false;
        for (PlayerListEntry entry : mc.getNetworkHandler().getPlayerList()) {
            if (entry.getProfile().getName().equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    public static void tickNotifications() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.getNetworkHandler() == null) {
            onlineCache.clear();
            return;
        }
        if (!SkewVisualsClient.CONFIG.friendNotifications) return;

        for (String friend : SkewVisualsClient.CONFIG.friends) {
            boolean nowOnline = isPlayerOnline(friend);
            if (nowOnline && !onlineCache.contains(friend.toLowerCase())) {
                onlineCache.add(friend.toLowerCase());
                String msg = SkewVisualsClient.CONFIG.russian
                        ? "§d[Skew Visuals] §fДруг §a" + friend + " §fсейчас в сети!"
                        : "§d[Skew Visuals] §fFriend §a" + friend + " §fis online!";
                mc.player.sendMessage(new LiteralText(msg), false);
            } else if (!nowOnline && onlineCache.contains(friend.toLowerCase())) {
                onlineCache.remove(friend.toLowerCase());
            }
        }
    }
}