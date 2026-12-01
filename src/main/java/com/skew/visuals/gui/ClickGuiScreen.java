package com.skew.visuals.gui;

import com.skew.visuals.SkewVisualsClient;
import com.skew.visuals.manager.FriendTracker;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.advancement.AdvancementsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;

import java.awt.Color;

public class ClickGuiScreen extends Screen {
    private int currentTab = 0; // 0:Combat, 1:Player, 2:Hands, 3:World&HUD, 4:Friends, 5:Settings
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

        // Кнопка быстрого открытия мира для друзей (работает с любого лаунчера по LAN/туннелю)
        addButton(new ButtonWidget(x + 10, y + h - 30, 118, 20,
                new LiteralText(t("§dОткрыть мир", "§dHost Co-op")),
                btn -> {
                    if (this.client != null && this.client.isInSingleplayer() && this.client.getServer() != null) {
                        int port = net.minecraft.client.util.NetworkUtils.findLocalPort();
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
            addButton(new ButtonWidget(c
