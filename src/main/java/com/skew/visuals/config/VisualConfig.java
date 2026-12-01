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

    public boolean russian = true;
    public int accentColor = 0xFF8A2BE2;
    public boolean rgbBorder = true;

    // Combat & Crosshair
    public boolean customCrosshair = true;
    public int crosshairStyle = 0; // 0:Dot, 1:ThinCross, 2:Diamond, 3:Brackets, 4:MiniCircle, 5:Arrow, 6:VeritySmile, 7:Custom
    public float crosshairScale = 1.0f;
    public int crosshairColor = 0xFF00F5D4;
    public boolean crosshairRgb = true;
    public int[] customCrosshairGrid = new int[121]; // 11x11 pixels

    public boolean hitParticles = true;
    public int hitParticleType = 0; // 0:Hearts, 1:Fire, 2:Stars, 3:Totem
    public boolean hitColor = true;
    public boolean killEffect = true;
    public boolean targetHud = true;
    public boolean noHurtCam = true;
    public boolean comboDisplay = true;

    // HUD & Positions
    public boolean watermark = true;
    public int watermarkX = 6, watermarkY = 6;
    public boolean keystrokes = true;
    public int keystrokesX = 8, keystrokesY = 30;
    public boolean armorHud = true;
    public int armorX = 8, armorY = 115;
    public boolean potionHud = true;
    public int potionX = 8, potionY = 140;
    public boolean totemCounter = true;
    public boolean coordsHud = true;

    // Player & Cosmetics
    public boolean chinaHat = true;
    public boolean cyberHalo = false;
    public boolean cyberWings = false;
    public boolean feetAura = false;
    public boolean jumpCircles = true;
    public boolean playerTrail = true;
    public boolean autoSprint = true;

    // Hands & World
    public boolean viewModel = true;
    public float rightX = 0.0f, rightY = 0.0f, rightZ = 0.0f, rightScale = 0.85f;
    public float leftX = 0.0f, leftY = 0.0f, leftZ = 0.0f, leftScale = 0.85f;
    public boolean lowFire = true;
    public boolean customFireColor = true;
    public boolean compactShieldTotem = true;
    public boolean noPumpkinBlur = true;

    public boolean customFog = false;
    public float fogRed = 0.12f, fogGreen = 0.05f, fogBlue = 0.25f;
    public boolean fullbright = true;
    public int customTimeMode = 0; // 0:Server, 1:Night, 2:Sunset, 3:Day
    public boolean noWeather = true;
    public int aspectRatioMode = 0; // 0:16:9, 1:4:3, 2:16:10, 3:5:4
    public boolean blockOverlay = true;
    public boolean trajectories = true;

    public List<String> friends = new ArrayList<>();

    public void applyPreset(String preset) {
        if ("Anarchy".equals(preset)) {
            customCrosshair = true;
            crosshairStyle = 1;
            crosshairScale = 0.85f;
            totemCounter = true;
            armorHud = true;
            potionHud = true;
            coordsHud = true;
            hitColor = true;
            noHurtCam = true;
            noPumpkinBlur = true;
            compactShieldTotem = true;
            lowFire = true;
            autoSprint = true;
            trajectories = true;
        } else if ("BedWars".equals(preset)) {
            customCrosshair = true;
            crosshairStyle = 6;
            crosshairScale = 0.9f;
            totemCounter = false;
            armorHud = true;
            potionHud = false;
            coordsHud = false;
            comboDisplay = true;
            blockOverlay = true;
            trajectories = true;
            autoSprint = true;
        } else {
            crosshairStyle = 0;
            crosshairScale = 1.0f;
            aspectRatioMode = 0;
            customTimeMode = 0;
        }
        save();
    }

    public static VisualConfig load() {
        try {
            if (FILE.exists()) {
                try (FileReader reader = new FileReader(FILE)) {
                    VisualConfig cfg = GSON.fromJson(reader, VisualConfig.class);
                    if (cfg != null) {
                        if (cfg.customCrosshairGrid == null || cfg.customCrosshairGrid.length != 121) {
                            cfg.customCrosshairGrid = new int[121];
                        }
                        return cfg;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        VisualConfig def = new VisualConfig();
        def.save();
        return def;
    }

    public void save() {
        try {
            FILE.getParentFile().mkdirs();
            try (FileWriter writer = new FileWriter(FILE)) {
                GSON.toJson(this, writer);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
