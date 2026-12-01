package com.skew.visuals.manager;

import com.skew.visuals.SkewVisualsClient;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class CosmeticManager {
    private static final Set<String> TEAM_NAMES = new HashSet<>(Arrays.asList(
            "SKEW_YT", "Km1t1ion_YT", "syxar1k"
    ));

    // Защищённый реестр 1-of-1 эксклюзивов (привязка по лицензионному UUID)
    private static final Set<UUID> PARTNER_EXCLUSIVE_UUIDS = new HashSet<>();

    public static boolean isTeamMember(String playerName) {
        if (playerName == null) return false;
        for (String name : TEAM_NAMES) {
            if (name.equalsIgnoreCase(playerName)) return true;
        }
        return false;
    }

    public static boolean isFriend(String playerName) {
        if (playerName == null) return false;
        for (String friend : SkewVisualsClient.CONFIG.friends) {
            if (friend.equalsIgnoreCase(playerName)) return true;
        }
        return false;
    }

    public static boolean hasExclusiveAccess(UUID uuid) {
        return uuid != null && PARTNER_EXCLUSIVE_UUIDS.contains(uuid);
    }

    public static boolean shouldRenderHat(String playerName, boolean isSelf) {
        if (isSelf) return SkewVisualsClient.CONFIG.chinaHat;
        return isTeamMember(playerName) || isFriend(playerName);
    }

    public static String getBadge(String playerName, UUID uuid) {
        if (hasExclusiveAccess(uuid)) return "§d[1 OF 1] ";
        if ("SKEW_YT".equalsIgnoreCase(playerName)) return "§5[DEV] ";
        if (isTeamMember(playerName)) return "§b[BETA] ";
        if (isFriend(playerName)) return "§a[FRIEND] ";
        return "";
    }
}
