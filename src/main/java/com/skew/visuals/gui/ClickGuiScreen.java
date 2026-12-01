
package com.skew.visuals.gui;

import com.skew.visuals.SkewVisualsClient;
import com.skew.visuals.manager.FriendManager;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.util.NetworkUtils;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;

import java.awt.Color;

public class ClickGuiScreen extends Screen {
    private int currentTab = 0;
    private TextFieldWidget friendField;
    private String coopStatus = "";

    public ClickGuiScreen() {
        super(new LiteralText("Skew Visuals v1.1"));
    }

    private String t(String ru, String en) {
        return SkewVisualsClient.CONFIG.russian ? ru : en;
    }

    @Override
    protected void init() {
        this.buttons.clear();
        this.children.clear();

        int w = 440;
        int h = 255;
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;

        String[] tabs = {
                t("Бой (Combat)", "Combat"),
                t("Игрок (Player)", "Player"),
                t("Руки (Hands)", "Hands"),
                t("Мир / HUD", "World & HUD"),
                t("Друзья (Friends)", "Friends"),
                t("Настройки / Team", "Settings & Team")
        };

        for (int i = 0; i < tabs.length; i++) {
            final int tabIdx = i;
            addButton(new ButtonWidget(x + 10, y + 32 + i * 26, 118, 22,
                    new LiteralText((currentTab == i ? "§b> " : "§7") + tabs[i]),
                    btn -> {
                        currentTab = tabIdx;
                        this.init();
                    }));
        }

        addButton(new ButtonWidget(x + 10, y + h - 30, 118, 20,
                new LiteralText(t("§dОткрыть мир", "§dHost Co-op")),
                btn -> {
                    if (this.client != null && this.client.isInSingleplayer() && this.client.getServer() != null) {
                        int port = NetworkUtils.findLocalPort();
                        if (this.client.getServer().openToLan(this.client.getServer().getDefaultGameMode(), false, port)) {
                            coopStatus = t("§aМир открыт! Порт: " + port, "§aWorld Open! Port: " + port);
                        }
                    } else {
                        coopStatus = t("§eЗайдите в одиночный мир", "§eJoin Singleplayer first");
                    }
                }));

        int cx = x + 140;
        int cy = y + 32;
        int bw = 138;

        if (currentTab == 0) {
            String[] styles = {"Dot", "ThinCross", "Diamond", "Brackets", "Circle", "Arrow", "Smile", "Custom"};
            addToggle(cx, cy, bw, t("Прицел", "Crosshair"), SkewVisualsClient.CONFIG.customCrosshair, v -> SkewVisualsClient.CONFIG.customCrosshair = v);
            addButton(new ButtonWidget(cx + bw + 6, cy, bw, 20,
                    new LiteralText(t("Стиль: ", "Style: ") + styles[SkewVisualsClient.CONFIG.crosshairStyle % styles.length]),
                    b -> { SkewVisualsClient.CONFIG.crosshairStyle = (SkewVisualsClient.CONFIG.crosshairStyle + 1) % styles.length; SkewVisualsClient.CONFIG.save(); this.init(); }));

            addButton(new ButtonWidget(cx, cy + 24, bw, 20,
                    new LiteralText(String.format(t("Размер: %.2fx", "Scale: %.2fx"), SkewVisualsClient.CONFIG.crosshairScale)),
                    b -> {
                        SkewVisualsClient.CONFIG.crosshairScale += 0.15f;
                        if (SkewVisualsClient.CONFIG.crosshairScale > 1.8f) SkewVisualsClient.CONFIG.crosshairScale = 0.55f;
                        SkewVisualsClient.CONFIG.save();
                        this.init();
                    }));

            addButton(new ButtonWidget(cx + bw + 6, cy + 24, bw, 20,
                    new LiteralText(t("§dРедактор прицела", "§dDraw Crosshair")),
                    b -> { if (this.client != null) this.client.openScreen(new CrosshairEditorScreen(this)); }));

            String[] pTypes = {"Hearts", "Fire", "Stars", "Totem"};
            addToggle(cx, cy + 48, bw, t("Частицы удара", "Hit Particles"), SkewVisualsClient.CONFIG.hitParticles, v -> SkewVisualsClient.CONFIG.hitParticles = v);
            addButton(new ButtonWidget(cx + bw + 6, cy + 48, bw, 20,
                    new LiteralText(t("Тип: ", "Type: ") + pTypes[SkewVisualsClient.CONFIG.hitParticleType % 4]),
                    b -> { SkewVisualsClient.CONFIG.hitParticleType = (SkewVisualsClient.CONFIG.hitParticleType + 1) % 4; SkewVisualsClient.CONFIG.save(); this.init(); }));

            addToggle(cx, cy + 72, bw, t("Цвет удара", "Hit Color"), SkewVisualsClient.CONFIG.hitColor, v -> SkewVisualsClient.CONFIG.hitColor = v);
            addToggle(cx + bw + 6, cy + 72, bw, t("Эффект убийства", "Kill Effect"), SkewVisualsClient.CONFIG.killEffect, v -> SkewVisualsClient.CONFIG.killEffect = v);

            addToggle(cx, cy + 96, bw, "Target HUD", SkewVisualsClient.CONFIG.targetHud, v -> SkewVisualsClient.CONFIG.targetHud = v);
            addToggle(cx + bw + 6, cy + 96, bw, t("Комбо / Дист.", "Combo & Reach"), SkewVisualsClient.CONFIG.comboDisplay, v -> SkewVisualsClient.CONFIG.comboDisplay = v);

            addToggle(cx, cy + 120, bw * 2 + 6, t("Убрать тряску камеры (No Hurt Cam)", "No Hurt Cam"), SkewVisualsClient.CONFIG.noHurtCam, v -> SkewVisualsClient.CONFIG.noHurtCam = v);

        } else if (currentTab == 1) {
            addToggle(cx, cy, bw, "China Hat (F5)", SkewVisualsClient.CONFIG.chinaHat, v -> SkewVisualsClient.CONFIG.chinaHat = v);
            addToggle(cx + bw + 6, cy, bw, "Cyber Halo (F5)", SkewVisualsClient.CONFIG.cyberHalo, v -> SkewVisualsClient.CONFIG.cyberHalo = v);

            addToggle(cx, cy + 24, bw, "Cyber Wings (F5)", SkewVisualsClient.CONFIG.cyberWings, v -> SkewVisualsClient.CONFIG.cyberWings = v);
            addToggle(cx + bw + 6, cy + 24, bw, "Feet Aura (F5)", SkewVisualsClient.CONFIG.feetAura, v -> SkewVisualsClient.CONFIG.feetAura = v);

            addToggle(cx, cy + 48, bw, t("Круги прыжка", "Jump Circles"), SkewVisualsClient.CONFIG.jumpCircles, v -> SkewVisualsClient.CONFIG.jumpCircles = v);
            addToggle(cx + bw + 6, cy + 48, bw, t("Шлейф игрока", "Player Trail"), SkewVisualsClient.CONFIG.playerTrail, v -> SkewVisualsClient.CONFIG.playerTrail = v);

            addToggle(cx, cy + 72, bw * 2 + 6, "Auto-Sprint (Авто-бег)", SkewVisualsClient.CONFIG.autoSprint, v -> SkewVisualsClient.CONFIG.autoSprint = v);
            } else if (currentTab == 2) {
            addToggle(cx, cy, bw * 2 + 6, t("ViewModel (Размер рук)", "ViewModel"), SkewVisualsClient.CONFIG.viewModel, v -> SkewVisualsClient.CONFIG.viewModel = v);
            addButton(new ButtonWidget(cx, cy + 24, bw, 20, new LiteralText(t("Правая +", "Right +")), b -> { SkewVisualsClient.CONFIG.rightScale = Math.min(1.5f, SkewVisualsClient.CONFIG.rightScale + 0.05f); SkewVisualsClient.CONFIG.save(); }));
            addButton(new ButtonWidget(cx + bw + 6, cy + 24, bw, 20, new LiteralText(t("Правая -", "Right -")), b -> { SkewVisualsClient.CONFIG.rightScale = Math.max(0.4f, SkewVisualsClient.CONFIG.rightScale - 0.05f); SkewVisualsClient.CONFIG.save(); }));
            addButton(new ButtonWidget(cx, cy + 48, bw, 20, new LiteralText(t("Левая +", "Left +")), b -> { SkewVisualsClient.CONFIG.leftScale = Math.min(1.5f, SkewVisualsClient.CONFIG.leftScale + 0.05f); SkewVisualsClient.CONFIG.save(); }));
            addButton(new ButtonWidget(cx + bw + 6, cy + 48, bw, 20, new LiteralText(t("Левая -", "Left -")), b -> { SkewVisualsClient.CONFIG.leftScale = Math.max(0.4f, SkewVisualsClient.CONFIG.leftScale - 0.05f); SkewVisualsClient.CONFIG.save(); }));

            addToggle(cx, cy + 72, bw, t("Низкий огонь", "Low Fire"), SkewVisualsClient.CONFIG.lowFire, v -> SkewVisualsClient.CONFIG.lowFire = v);
            addToggle(cx + bw + 6, cy + 72, bw, t("Кибер-огонь", "Cyber Fire"), SkewVisualsClient.CONFIG.customFireColor, v -> SkewVisualsClient.CONFIG.customFireColor = v);

            addToggle(cx, cy + 96, bw, t("Компакт. тотем/щит", "Compact Totem/Shield"), SkewVisualsClient.CONFIG.compactShieldTotem, v -> SkewVisualsClient.CONFIG.compactShieldTotem = v);
            addToggle(cx + bw + 6, cy + 96, bw, t("Убрать тыкву", "No Pumpkin Blur"), SkewVisualsClient.CONFIG.noPumpkinBlur, v -> SkewVisualsClient.CONFIG.noPumpkinBlur = v);

        } else if (currentTab == 3) {
            addToggle(cx, cy, bw, "Totem Counter", SkewVisualsClient.CONFIG.totemCounter, v -> SkewVisualsClient.CONFIG.totemCounter = v);
            addToggle(cx + bw + 6, cy, bw, "Armor HUD", SkewVisualsClient.CONFIG.armorHud, v -> SkewVisualsClient.CONFIG.armorHud = v);

            addToggle(cx, cy + 24, bw, "Potion HUD", SkewVisualsClient.CONFIG.potionHud, v -> SkewVisualsClient.CONFIG.potionHud = v);
            addToggle(cx + bw + 6, cy + 24, bw, "Coords (XYZ)", SkewVisualsClient.CONFIG.coordsHud, v -> SkewVisualsClient.CONFIG.coordsHud = v);

            addToggle(cx, cy + 48, bw, "Keystrokes + CPS", SkewVisualsClient.CONFIG.keystrokes, v -> SkewVisualsClient.CONFIG.keystrokes = v);
            addToggle(cx + bw + 6, cy + 48, bw, "Watermark", SkewVisualsClient.CONFIG.watermark, v -> SkewVisualsClient.CONFIG.watermark = v);

            addToggle(cx, cy + 72, bw, "Fullbright", SkewVisualsClient.CONFIG.fullbright, v -> SkewVisualsClient.CONFIG.fullbright = v);
            addToggle(cx + bw + 6, cy + 72, bw, t("Без дождя", "No Weather"), SkewVisualsClient.CONFIG.noWeather, v -> SkewVisualsClient.CONFIG.noWeather = v);

            String[] times = {"Server", "Night", "Sunset", "Day"};
            addButton(new ButtonWidget(cx, cy + 96, bw, 20,
                    new LiteralText(t("Время: ", "Time: ") + times[SkewVisualsClient.CONFIG.customTimeMode % 4]),
                    b -> { SkewVisualsClient.CONFIG.customTimeMode = (SkewVisualsClient.CONFIG.customTimeMode + 1) % 4; SkewVisualsClient.CONFIG.save(); this.init(); }));

            String[] ratios = {"16:9", "4:3", "16:10", "5:4"};
            addButton(new ButtonWidget(cx + bw + 6, cy + 96, bw, 20,
                    new LiteralText("Aspect: " + ratios[SkewVisualsClient.CONFIG.aspectRatioMode % 4]),
                    b -> { SkewVisualsClient.CONFIG.aspectRatioMode = (SkewVisualsClient.CONFIG.aspectRatioMode + 1) % 4; SkewVisualsClient.CONFIG.save(); this.init(); }));

            addToggle(cx, cy + 120, bw, "Block Overlay", SkewVisualsClient.CONFIG.blockOverlay, v -> SkewVisualsClient.CONFIG.blockOverlay = v);
            addToggle(cx + bw + 6, cy + 120, bw, "Trajectories", SkewVisualsClient.CONFIG.trajectories, v -> SkewVisualsClient.CONFIG.trajectories = v);

            addToggle(cx, cy + 144, bw, t("Цветной туман", "Custom Fog"), SkewVisualsClient.CONFIG.customFog, v -> SkewVisualsClient.CONFIG.customFog = v);
            addButton(new ButtonWidget(cx + bw + 6, cy + 144, bw, 20,
                    new LiteralText(t("§bРедактор HUD", "§bHUD Editor")),
                    b -> { if (this.client != null) this.client.openScreen(new HudEditorScreen(this)); }));

        } else if (currentTab == 4) {
            friendField = new TextFieldWidget(this.textRenderer, cx, cy, 190, 20, new LiteralText("Nick"));
            this.children.add(friendField);
            addButton(new ButtonWidget(cx + 195, cy, 85, 20, new LiteralText(t("Добавить", "Add")), b -> {
                String name = friendField.getText().trim();
                if (!name.isEmpty() && !SkewVisualsClient.CONFIG.friends.contains(name)) {
                    SkewVisualsClient.CONFIG.friends.add(name);
                    SkewVisualsClient.CONFIG.save();
                    this.init();
                }
            }));

            int fy = cy + 28;
            for (int i = 0; i < Math.min(SkewVisualsClient.CONFIG.friends.size(), 6); i++) {
                final String fname = SkewVisualsClient.CONFIG.friends.get(i);
                addButton(new ButtonWidget(cx + 220, fy + i * 22, 60, 18, new LiteralText("§cX"), b -> {
                    SkewVisualsClient.CONFIG.friends.remove(fname);
                    SkewVisualsClient.CONFIG.save();
                    this.init();
                }));
            }
        } else if (currentTab == 5) {
            addButton(new ButtonWidget(cx, cy, bw * 2 + 6, 20,
                    new LiteralText(t("Язык / Language: Русский", "Language: English")),
                    b -> { SkewVisualsClient.CONFIG.russian = !SkewVisualsClient.CONFIG.russian; SkewVisualsClient.CONFIG.save(); this.init(); }));
            addToggle(cx, cy + 24, bw * 2 + 6, t("RGB Перелив рамки", "RGB Border"), SkewVisualsClient.CONFIG.rgbBorder, v -> SkewVisualsClient.CONFIG.rgbBorder = v);

            addButton(new ButtonWidget(cx, cy + 52, 88, 20, new LiteralText("§dAnarchy"), b -> { SkewVisualsClient.CONFIG.applyPreset("Anarchy"); this.init(); }));
            addButton(new ButtonWidget(cx + 94, cy + 52, 88, 20, new LiteralText("§bBedWars"), b -> { SkewVisualsClient.CONFIG.applyPreset("BedWars"); this.init(); }));
            addButton(new ButtonWidget(cx + 188, cy + 52, 92, 20, new LiteralText("§7Default"), b -> { SkewVisualsClient.CONFIG.applyPreset("Default"); this.init(); }));
        }
    }
private interface BoolConsumer { void accept(boolean val); }

    private void addToggle(int x, int y, int w, String label, boolean state, BoolConsumer setter) {
        addButton(new ButtonWidget(x, y, w, 20,
                new LiteralText(label + ": " + (state ? "§aON" : "§cOFF")),
                btn -> {
                    boolean next = !state;
                    setter.accept(next);
                    SkewVisualsClient.CONFIG.save();
                    this.init();
                }));
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        this.renderBackground(matrices);
        int w = 440;
        int h = 255;
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;

        int borderCol = SkewVisualsClient.CONFIG.rgbBorder
                ? Color.HSBtoRGB((System.currentTimeMillis() % 4000L) / 4000.0f, 0.8f, 1.0f)
                : SkewVisualsClient.CONFIG.accentColor;

        fill(matrices, x - 2, y - 2, x + w + 2, y + h + 2, borderCol);
        fill(matrices, x, y, x + w, y + h, 0xEE0D0D14);
        fill(matrices, x, y, x + w, y + 24, 0xFF161622);
        fill(matrices, x + 133, y + 28, x + 134, y + h - 8, 0x44FFFFFF);

        drawStringWithShadow(matrices, this.textRenderer, "§b§lSKEW VISUALS §fv1.1", x + 10, y + 8, 0xFFFFFF);
        drawStringWithShadow(matrices, this.textRenderer, "§7by SKEW_YT", x + w - 75, y + 8, 0xAAAAAA);

        if (!coopStatus.isEmpty()) {
            drawStringWithShadow(matrices, this.textRenderer, coopStatus, x + 140, y + h - 18, 0xFFFFFF);
        }

        if (currentTab == 4) {
            if (friendField != null) friendField.render(matrices, mouseX, mouseY, delta);
            int fy = y + 64;
            for (int i = 0; i < Math.min(SkewVisualsClient.CONFIG.friends.size(), 6); i++) {
                String fname = SkewVisualsClient.CONFIG.friends.get(i);
                boolean online = FriendManager.isOnline(fname);
                drawStringWithShadow(matrices, this.textRenderer,
                        (online ? "§a[ONLINE] §f" : "§7[OFFLINE] §f") + fname,
                        x + 145, fy + i * 22, 0xFFFFFF);
            }
        } else if (currentTab == 5) {
            int iy = y + 115;
            fill(matrices, x + 140, iy - 6, x + w - 12, iy + 95, 0x661E1E2E);
            drawStringWithShadow(matrices, this.textRenderer, t("§dКоманда проекта Skew Visuals:", "§dSkew Visuals Team:"), x + 148, iy, 0xFFFFFF);
            drawStringWithShadow(matrices, this.textRenderer, "§5[DEV] §fSKEW_YT §7- Creator & Developer", x + 148, iy + 18, 0xFFFFFF);
            drawStringWithShadow(matrices, this.textRenderer, "§b[BETA] §fKm1t1ion_YT §7- Beta Tester", x + 148, iy + 34, 0xFFFFFF);
            drawStringWithShadow(matrices, this.textRenderer, "§b[BETA] §fsyxar1k §7- Beta Tester", x + 148, iy + 50, 0xFFFFFF);
            drawStringWithShadow(matrices, this.textRenderer, t("§7Привязка к железу: §aОтключена (Свободный доступ)", "§7HWID Lock: §aDisabled (Free Access)"), x + 148, iy + 72, 0xAAAAAA);
        }

        super.render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
