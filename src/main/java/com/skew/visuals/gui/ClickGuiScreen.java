package com.skew.visuals.gui;

import com.skew.visuals.SkewVisualsClient;
import com.skew.visuals.config.VisualConfig;
import com.skew.visuals.manager.FriendManager;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;

import java.awt.Color;

public class ClickGuiScreen extends Screen {
    private int currentTab = 0;
    private TextFieldWidget friendInput;

    public ClickGuiScreen() {
        super(new LiteralText("Skew Visuals"));
    }

    private String tr(String ru, String en) {
        return SkewVisualsClient.CONFIG.russian ? ru : en;
    }

    private String boolTxt(boolean val) {
        return val ? "§aON" : "§cOFF";
    }

    @Override
    protected void init() {
        this.buttons.clear();
        this.children.clear();

        int guiW = 380;
        int guiH = 240;
        int x = (this.width - guiW) / 2;
        int y = (this.height - guiH) / 2;

        String[] tabs = {
                tr("Бой (Combat)", "Combat"),
                tr("Игрок (Player)", "Player"),
                tr("Руки (Hands)", "Hands"),
                tr("Мир / HUD", "World & HUD"),
                tr("Друзья", "Friends"),
                tr("Настройки / Team", "Settings & Team")
        };

        for (int i = 0; i < tabs.length; i++) {
            final int idx = i;
            this.addButton(new ButtonWidget(x + 8, y + 34 + i * 31, 102, 24,
                    new LiteralText((currentTab == idx ? "§d> " : "§7") + tabs[i]),
                    b -> { currentTab = idx; this.init(); }));
        }

        VisualConfig c = SkewVisualsClient.CONFIG;
        int cx = x + 122;
        int cy = y + 34;
        int bw = 245;

        if (currentTab == 0) {
            this.addButton(new ButtonWidget(cx, cy, bw, 20,
                    new LiteralText(tr("Кастомный прицел: ", "Custom Crosshair: ") + boolTxt(c.customCrosshair)),
                    b -> { c.customCrosshair = !c.customCrosshair; c.save(); this.init(); }));

            String[] styles = {"Cross", "Dot", "Circle", "Verity Smile"};
            this.addButton(new ButtonWidget(cx, cy + 25, bw, 20,
                    new LiteralText(tr("Форма прицела: §d", "Crosshair Style: §d") + styles[c.crosshairStyle % styles.length]),
                    b -> { c.crosshairStyle = (c.crosshairStyle + 1) % styles.length; c.save(); this.init(); }));

            this.addButton(new ButtonWidget(cx, cy + 50, bw, 20,
                    new LiteralText(tr("Частицы удара: ", "Hit Particles: ") + boolTxt(c.hitParticles)),
                    b -> { c.hitParticles = !c.hitParticles; c.save(); this.init(); }));

            String[] pTypes = {"Hearts", "Fire Sparks", "Stars", "Totem"};
            this.addButton(new ButtonWidget(cx, cy + 75, bw, 20,
                    new LiteralText(tr("Тип частиц: §d", "Particle Type: §d") + pTypes[c.particleType % pTypes.length]),
                    b -> { c.particleType = (c.particleType + 1) % pTypes.length; c.save(); this.init(); }));

            this.addButton(new ButtonWidget(cx, cy + 100, bw, 20,
                    new LiteralText("Target HUD: " + boolTxt(c.targetHud)),
                    b -> { c.targetHud = !c.targetHud; c.save(); this.init(); }));

            this.addButton(new ButtonWidget(cx, cy + 125, bw, 20,
                    new LiteralText(tr("Убрать тряску урона: ", "No Hurt Cam: ") + boolTxt(c.noHurtCam)),
                    b -> { c.noHurtCam = !c.noHurtCam; c.save(); this.init(); }));
        }
        else if (currentTab == 1) {
            this.addButton(new ButtonWidget(cx, cy, bw, 20,
                    new LiteralText("China Hat (Неон шляпа): " + boolTxt(c.chinaHat)),
                    b -> { c.chinaHat = !c.chinaHat; c.save(); this.init(); }));

            this.addButton(new ButtonWidget(cx, cy + 26, bw, 20,
                    new LiteralText("Jump Circles (Круги прыжка): " + boolTxt(c.jumpCircles)),
                    b -> { c.jumpCircles = !c.jumpCircles; c.save(); this.init(); }));

            this.addButton(new ButtonWidget(cx, cy + 52, bw, 20,
                    new LiteralText("Player Trail (Шлейф): " + boolTxt(c.playerTrail)),
                    b -> { c.playerTrail = !c.playerTrail; c.save(); this.init(); }));

        } else if (currentTab == 2) {
            this.addButton(new ButtonWidget(cx, cy, bw, 20,
                    new LiteralText("ViewModel (Позиция рук): " + boolTxt(c.viewModel)),
                    b -> { c.viewModel = !c.viewModel; c.save(); this.init(); }));

            this.addButton(new ButtonWidget(cx, cy + 25, bw, 20,
                    new LiteralText(tr("Размер правой руки: §d", "Right Hand Scale: §d") + String.format("%.2f", c.rightScale)),
                    b -> { c.rightScale = c.rightScale >= 1.2f ? 0.6f : c.rightScale + 0.15f; c.save(); this.init(); }));

            this.addButton(new ButtonWidget(cx, cy + 50, bw, 20,
                    new LiteralText(tr("Размер левой руки (Тотем): §d", "Left Hand Scale: §d") + String.format("%.2f", c.leftScale)),
                    b -> { c.leftScale = c.leftScale >= 1.15f ? 0.55f : c.leftScale + 0.15f; c.save(); this.init(); }));

            this.addButton(new ButtonWidget(cx, cy + 75, bw, 20,
                    new LiteralText(tr("Низкий огонь (Low Fire): ", "Low Fire: ") + boolTxt(c.lowFire)),
                    b -> { c.lowFire = !c.lowFire; c.save(); this.init(); }));

            this.addButton(new ButtonWidget(cx, cy + 100, bw, 20,
                    new LiteralText(tr("Фиолетовый огонь: ", "Cyber Purple Fire: ") + boolTxt(c.customFireColor)),
                    b -> { c.customFireColor = !c.customFireColor; c.save(); this.init(); }));

        } else if (currentTab == 3) {
            this.addButton(new ButtonWidget(cx, cy, bw, 20,
                    new LiteralText(tr("Цветной туман: ", "Custom Fog: ") + boolTxt(c.customFog)),
                    b -> { c.customFog = !c.customFog; c.save(); this.init(); }));

            this.addButton(new ButtonWidget(cx, cy + 25, bw, 20,
                    new LiteralText("Fullbright (Яркость): " + boolTxt(c.fullbright)),
                    b -> { c.fullbright = !c.fullbright; c.save(); this.init(); }));

            this.addButton(new ButtonWidget(cx, cy + 50, bw, 20,
                    new LiteralText("Keystrokes (WASD + CPS): " + boolTxt(c.keystrokes)),
                    b -> { c.keystrokes = !c.keystrokes; c.save(); this.init(); }));

            this.addButton(new ButtonWidget(cx, cy + 75, bw, 20,
                    new LiteralText("Watermark (Лого сверху): " + boolTxt(c.watermark)),
                    b -> { c.watermark = !c.watermark; c.save(); this.init(); }));

        } else if (currentTab == 4) {
            friendInput = new TextFieldWidget(this.textRenderer, cx, cy, 165, 20, new LiteralText("Nickname"));
            friendInput.setMaxLength(16);
            this.children.add(friendInput);

            this.addButton(new ButtonWidget(cx + 170, cy, 75, 20,
                    new LiteralText(tr("§a+ Добавить", "§a+ Add")),
                    b -> { FriendManager.addFriend(friendInput.getText()); this.init(); }));

            this.addButton(new ButtonWidget(cx, cy + 25, bw, 20,
                    new LiteralText(tr("Уведомления о входе: ", "Join Alerts: ") + boolTxt(c.friendNotifications)),
                    b -> { c.friendNotifications = !c.friendNotifications; c.save(); this.init(); }));

            int fy = cy + 52;
            for (int i = 0; i < Math.min(c.friends.size(), 5); i++) {
                String fName = c.friends.get(i);
                boolean online = FriendManager.isPlayerOnline(fName);
                String status = online ? "§a[ONLINE]" : "§7[OFFLINE]";
                this.addButton(new ButtonWidget(cx, fy + i * 22, bw, 19,
                        new LiteralText(status + " §f" + fName + "  §c[X]"),
                        b -> { FriendManager.removeFriend(fName); this.init(); }));
            }

        } else if (currentTab == 5) {
            this.addButton(new ButtonWidget(cx, cy, bw, 20,
                    new LiteralText(tr("Язык / Language: §dРусский", "Language: §dEnglish")),
                    b -> { c.russian = !c.russian; c.save(); this.init(); }));

            this.addButton(new ButtonWidget(cx, cy + 25, bw, 20,
                    new LiteralText(tr("RGB-подсветка рамки: ", "RGB Border Glow: ") + boolTxt(c.rgbBorder)),
                    b -> { c.rgbBorder = !c.rgbBorder; c.save(); this.init(); }));
        }
    }
    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        this.renderBackground(matrices);

        int guiW = 380;
        int guiH = 240;
        int x = (this.width - guiW) / 2;
        int y = (this.height - guiH) / 2;

        int borderCol = SkewVisualsClient.CONFIG.rgbBorder
                ? Color.HSBtoRGB((System.currentTimeMillis() % 4000L) / 4000f, 0.75f, 1.0f)
                : SkewVisualsClient.CONFIG.accentColor;

        fill(matrices, x - 2, y - 2, x + guiW + 2, y + guiH + 2, borderCol);
        fill(matrices, x, y, x + guiW, y + guiH, 0xEE111118);
        fillGradient(matrices, x, y, x + guiW, y + 26, 0xFF5B21B6, 0xFF1E1B4B);
        fill(matrices, x, y + 26, x + 116, y + guiH, 0xAA0B0B10);

        drawStringWithShadow(matrices, this.textRenderer, "§lSKEW VISUALS §d§lv1.0", x + 10, y + 9, 0xFFFFFFFF);
        drawStringWithShadow(matrices, this.textRenderer, "§7by SKEW_YT", x + guiW - 68, y + 9, 0xFFCCCCCC);

        if (currentTab == 4 && friendInput != null) {
            friendInput.render(matrices, mouseX, mouseY, delta);
        }

        if (currentTab == 5) {
            int cx = x + 124;
            int cy = y + 92;
            fill(matrices, cx, cy, x + guiW - 12, cy + 128, 0x661E1B4B);
            drawStringWithShadow(matrices, this.textRenderer,
                    tr("§d§lКОМАНДА РАЗРАБОТКИ (CREDITS):", "§d§lDEVELOPMENT TEAM (CREDITS):"), cx + 8, cy + 8, 0xFFFFFFFF);
            drawStringWithShadow(matrices, this.textRenderer,
                    tr("§6★ Разработчик (Developer): §f§lSKEW_YT", "§6★ Developer: §f§lSKEW_YT"), cx + 8, cy + 28, 0xFFFFFFFF);
            drawStringWithShadow(matrices, this.textRenderer,
                    tr("§b✦ Бета-тестеры (Beta Testers):", "§b✦ Beta Testers:"), cx + 8, cy + 52, 0xFFFFFFFF);
            drawStringWithShadow(matrices, this.textRenderer, "   §f• §dKm1t1ion_YT", cx + 8, cy + 68, 0xFFFFFFFF);
            drawStringWithShadow(matrices, this.textRenderer, "   §f• §dsyxar1k", cx + 8, cy + 82, 0xFFFFFFFF);
            drawStringWithShadow(matrices, this.textRenderer,
                    tr("§7VIP-косметика активна для всей команды!", "§7VIP cosmetics active for the team!"), cx + 8, cy + 106, 0xFFAAAAAA);
        }

        super.render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}