package com.skew.visuals.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

public class VisualConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), "skewvisuals.json");

    // Language & Theme
    public boolean russian = true;
    public int accentColor = 0xFF8B5CF6; // Neon Purple
    public boolean rgbBorder = true;

    // Combat
    public boolean customCrosshair = true;
    public int crosshairStyle = 0; // 0: Cross, 1: Dot, 2: Circle, 3: Verity Smile
    public float crosshairSize = 5.0f;
    public float crosshairGap = 2.0f;
    public boolean hitParticles = true;
    public int particleType = 0; // 0: Hearts, 1: Sparks, 2: Stars, 3: Totem
    public boolean targetHud = true;
    public boolean noHurtCam = true;

    // Player
    public boolean chinaHat = true;
    public boolean jumpCircles = true;
    public boolean playerTrail = true;

    // Hands & View
    public boolean viewModel = true;
    public float rightX = 0.0f, rightY = 0.0f, rightZ = 0.0f, rightScale = 1.0f;
    public float leftX = 0.0f, leftY = 0.0f, leftZ = 0.0f, leftScale = 0.85f;
    public boolean lowFire = true;
    public boolean customFireColor = false;

    // World & HUD
    public boolean customFog = false;
    public float fogRed = 0.55f, fogGreen = 0.35f, fogBlue = 0.95f;
    public boolean fullbright = false;
    public boolean keystrokes = true;
    public boolean watermark = true;

    // Friends
    public List<String> friends = new ArrayList<>();
    public boolean friendNotifications = true;

    public static VisualConfig load() {
        if (FILE.exists()) {
            try (FileReader reader = new FileReader(FILE)) {
                VisualConfig cfg = GSON.fromJson(reader, VisualConfig.class);
                if (cfg != null) return cfg;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        VisualConfig def = new VisualConfig();
        def.save();
        return def;
    }

    public void save() {
        try (FileWriter writer = new FileWriter(FILE)) {
            GSON.toJson(this, writer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}