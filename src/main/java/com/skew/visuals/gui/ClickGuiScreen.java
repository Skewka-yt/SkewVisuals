package com.skew.visuals.gui;

import com.skew.visuals.SkewVisualsClient;
import com.skew.visuals.manager.FriendManager;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;

import java.awt.Color;

public class ClickGuiScreen extends Screen {
    private int currentTab = 0;
    private TextFieldWidget friendField;
    private String coopStatus = "";

    public ClickGuiScreen() {
        super(Text.literal("Skew Visuals v1.1"));
    }

    private String t(String ru, String en) {
        return SkewVisualsClient.CONFIG.russian ? ru : en;
    }

    private void addBtn(int x, int y, int w, int h, String txt, ButtonWidget.PressAction action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(txt), action).dimensions(x, y, w, h).build());
    }

    @Override
    protected void init() {
        this.clearChildren();

        int w = 440;
        int h = 255;
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;

        String[] tabs = {
                t("Бой", "Combat"), t("Игрок", "Player"), t("Руки", "Hands"),
                t("Мир и HUD", "World & HUD"), t("Друзья", "Friends"), t("Настройки", "Settings")
        };

        for (int i = 0; tabs.length > i; i++) {
            final int tabIdx = i;
            addBtn(x + 10, y + 32 + i * 26, 118, 22, (currentTab == i ? "§b> " : "§7") + tabs[i],
                    btn -> { currentTab = tabIdx; this.init(); });
        }

        addBtn(x + 10, y + h - 30, 118, 20, t("§dОткрыть мир", "§dHost Co-op"), btn -> {
            if (this.client != null && this.client.isInSingleplayer() && this.client.getServer() != null) {
                int port = 25565;
                if (this.client.getServer().openToLan(this.client.getServer().getDefaultGameMode(), false, port)) {
                    coopStatus = t("§aМир открыт! Порт: " + port, "§aWorld Open! Port: " + port);
                }
            } else {
                coopStatus = t("§eЗайдите в одиночный мир", "§eJoin Singleplayer first");
            }
        });

        int cx = x + 140;
        int cy = y + 32;
        int bw = 138;

        if (currentTab == 0) {
            String[] styles = {
                    t("Точка", "Dot"), t("Крест", "ThinCross"), t("Ромб", "Diamond"), t("Скобки", "Brackets"),
                    t("Круг", "Circle"), t("Стрелка", "Arrow"), t("Смайл", "Smile"), t("Свой", "Custom")
            };
            addToggle(cx, cy, bw, t("Прицел", "Crosshair"), SkewVisualsClient.CONFIG.customCrosshair, v -> SkewVisualsClient.CONFIG.customCrosshair = v);
            addBtn(cx + bw + 6, cy, bw, 20, t("Вид: ", "Style: ") + styles[SkewVisualsClient.CONFIG.crosshairStyle % styles.length],
                    b -> { SkewVisualsClient.CONFIG.crosshairStyle = (SkewVisualsClient.CONFIG.crosshairStyle + 1) % styles.length; SkewVisualsClient.CONFIG.save(); this.init(); });

            addBtn(cx, cy + 24, bw, 20, String.format(t("Размер: %.2fx", "Scale: %.2fx"), SkewVisualsClient.CONFIG.crosshairScale),
                    b -> {
                        SkewVisualsClient.CONFIG.crosshairScale += 0.15f;
                        if (SkewVisualsClient.CONFIG.crosshairScale > 1.8f) SkewVisualsClient.CONFIG.crosshairScale = 0.55f;
                        SkewVisualsClient.CONFIG.save();
                        this.init();
                    });

            addBtn(cx + bw + 6, cy + 24, bw, 20, t("§dРедактор прицела", "§dDraw Crosshair"),
                    b -> { if (this.client != null) this.client.setScreen(new CrosshairEditorScreen(this)); });

            String[] pTypes = {t("Сердца", "Hearts"), t("Огонь", "Fire"), t("Звёзды", "Stars"), t("Тотем", "Totem")};
            addToggle(cx, cy + 48, bw, t("Частицы удара", "Hit Particles"), SkewVisualsClient.CONFIG.hitParticles, v -> SkewVisualsClient.CONFIG.hitParticles = v);
            addBtn(cx + bw + 6, cy + 48, bw, 20, t("Тип: ", "Type: ") + pTypes[SkewVisualsClient.CONFIG.hitParticleType % 4],
                    b -> { SkewVisualsClient.CONFIG.hitParticleType = (SkewVisualsClient.CONFIG.hitParticleType + 1) % 4; SkewVisualsClient.CONFIG.save(); this.init(); });

            addToggle(cx, cy + 72, bw, t("Цвет удара", "Hit Color"), SkewVisualsClient.CONFIG.hitColor, v -> SkewVisualsClient.CONFIG.hitColor = v);
            addToggle(cx + bw + 6, cy + 72, bw, t("Эффект убийства", "Kill Effect"), SkewVisualsClient.CONFIG.killEffect, v -> SkewVisualsClient.CONFIG.killEffect = v);

            addToggle(cx, cy + 96, bw, t("Панель цели", "Target HUD"), SkewVisualsClient.CONFIG.targetHud, v -> SkewVisualsClient.CONFIG.targetHud = v);
            addToggle(cx + bw + 6, cy + 96, bw, t("Комбо и дист.", "Combo & Reach"), SkewVisualsClient.CONFIG.comboDisplay, v -> SkewVisualsClient.CONFIG.comboDisplay = v);

            addToggle(cx, cy + 120, bw * 2 + 6, t("Без тряски камеры", "No Hurt Cam"), SkewVisualsClient.CONFIG.noHurtCam, v -> SkewVisualsClient.CONFIG.noHurtCam = v);

        } else if (currentTab == 1) {
            addToggle(cx, cy, bw, t("Китайская шляпа", "China Hat"), SkewVisualsClient.CONFIG.chinaHat, v -> SkewVisualsClient.CONFIG.chinaHat = v);
            addToggle(cx + bw + 6, cy, bw, t("Неоновый нимб", "Cyber Halo"), SkewVisualsClient.CONFIG.cyberHalo, v -> SkewVisualsClient.CONFIG.cyberHalo = v);
            addToggle(cx, cy + 24, bw, t("Кибер-крылья", "Cyber Wings"), SkewVisualsClient.CONFIG.cyberWings, v -> SkewVisualsClient.CONFIG.cyberWings = v);
            addToggle(cx + bw + 6, cy + 24, bw, t("Аура под ногами", "Feet Aura"), SkewVisualsClient.CONFIG.feetAura, v -> SkewVisualsClient.CONFIG.feetAura = v);
            addToggle(cx, cy + 48, bw, t("Круги прыжка", "Jump Circles"), SkewVisualsClient.CONFIG.jumpCircles, v -> SkewVisualsClient.CONFIG.jumpCircles = v);
            addToggle(cx + bw + 6, cy + 48, bw, t("Шлейф игрока", "Player Trail"), SkewVisualsClient.CONFIG.playerTrail, v -> SkewVisualsClient.CONFIG.playerTrail = v);
            addToggle(cx, cy + 72, bw * 2 + 6, t("Авто-бег", "Auto-Sprint"), SkewVisualsClient.CONFIG.autoSprint, v -> SkewVisualsClient.CONFIG.autoSprint = v);
            } else if (currentTab == 2) {
            addToggle(cx, cy, bw * 2 + 6, t("Размер рук (ViewModel)", "ViewModel"), SkewVisualsClient.CONFIG.viewModel, v -> SkewVisualsClient.CONFIG.viewModel = v);
            addBtn(cx, cy + 24, bw, 20, t("Правая +", "Right +"), b -> { SkewVisualsClient.CONFIG.rightScale = Math.min(1.5f, SkewVisualsClient.CONFIG.rightScale + 0.05f); SkewVisualsClient.CONFIG.save(); });
            addBtn(cx + bw + 6, cy + 24, bw, 20, t("Правая -", "Right -"), b -> { SkewVisualsClient.CONFIG.rightScale = Math.max(0.4f, SkewVisualsClient.CONFIG.rightScale - 0.05f); SkewVisualsClient.CONFIG.save(); });
            addBtn(cx, cy + 48, bw, 20, t("Левая +", "Left +"), b -> { SkewVisualsClient.CONFIG.leftScale = Math.min(1.5f, SkewVisualsClient.CONFIG.leftScale + 0.05f); SkewVisualsClient.CONFIG.save(); });
            addBtn(cx + bw + 6, cy + 48, bw, 20, t("Левая -", "Left -"), b -> { SkewVisualsClient.CONFIG.leftScale = Math.max(0.4f, SkewVisualsClient.CONFIG.leftScale - 0.05f); SkewVisualsClient.CONFIG.save(); });
            addToggle(cx, cy + 72, bw, t("Низкий огонь", "Low Fire"), SkewVisualsClient.CONFIG.lowFire, v -> SkewVisualsClient.CONFIG.lowFire = v);
            addToggle(cx + bw + 6, cy + 72, bw, t("Кибер-огонь", "Cyber Fire"), SkewVisualsClient.CONFIG.customFireColor, v -> SkewVisualsClient.CONFIG.customFireColor = v);
            addToggle(cx, cy + 96, bw, t("Компакт. щит/тотем", "Compact Shield/Totem"), SkewVisualsClient.CONFIG.compactShieldTotem, v -> SkewVisualsClient.CONFIG.compactShieldTotem = v);
            addToggle(cx + bw + 6, cy + 96, bw, t("Без тыквы", "No Pumpkin Blur"), SkewVisualsClient.CONFIG.noPumpkinBlur, v -> SkewVisualsClient.CONFIG.noPumpkinBlur = v);

        } else if (currentTab == 3) {
            addToggle(cx, cy, bw, t("Счётчик тотемов", "Totem Counter"), SkewVisualsClient.CONFIG.totemCounter, v -> SkewVisualsClient.CONFIG.totemCounter = v);
            addToggle(cx + bw + 6, cy, bw, t("Прочность брони", "Armor HUD"), SkewVisualsClient.CONFIG.armorHud, v -> SkewVisualsClient.CONFIG.armorHud = v);
            addToggle(cx, cy + 24, bw, t("Таймеры зелий", "Potion HUD"), SkewVisualsClient.CONFIG.potionHud, v -> SkewVisualsClient.CONFIG.potionHud = v);
            addToggle(cx + bw + 6, cy + 24, bw, t("Координаты XYZ", "Coords XYZ"), SkewVisualsClient.CONFIG.coordsHud, v -> SkewVisualsClient.CONFIG.coordsHud = v);
            addToggle(cx, cy + 48, bw, t("Клавиши и CPS", "Keystrokes + CPS"), SkewVisualsClient.CONFIG.keystrokes, v -> SkewVisualsClient.CONFIG.keystrokes = v);
            addToggle(cx + bw + 6, cy + 48, bw, t("Водяной знак", "Watermark"), SkewVisualsClient.CONFIG.watermark, v -> SkewVisualsClient.CONFIG.watermark = v);
            addToggle(cx, cy + 72, bw, t("Яркость (Fullbright)", "Fullbright"), SkewVisualsClient.CONFIG.fullbright, v -> SkewVisualsClient.CONFIG.fullbright = v);
            addToggle(cx + bw + 6, cy + 72, bw, t("Без дождя", "No Weather"), SkewVisualsClient.CONFIG.noWeather, v -> SkewVisualsClient.CONFIG.noWeather = v);

            String[] times = {t("Сервер", "Server"), t("Ночь", "Night"), t("Закат", "Sunset"), t("День", "Day")};
            addBtn(cx, cy + 96, bw, 20, t("Время: ", "Time: ") + times[SkewVisualsClient.CONFIG.customTimeMode % 4],
                    b -> { SkewVisualsClient.CONFIG.customTimeMode = (SkewVisualsClient.CONFIG.customTimeMode + 1) % 4; SkewVisualsClient.CONFIG.save(); this.init(); });

            String[] ratios = {"16:9", "4:3", "16:10", "5:4"};
            addBtn(cx + bw + 6, cy + 96, bw, 20, t("Экран: ", "Aspect: ") + ratios[SkewVisualsClient.CONFIG.aspectRatioMode % 4],
                    b -> { SkewVisualsClient.CONFIG.aspectRatioMode = (SkewVisualsClient.CONFIG.aspectRatioMode + 1) % 4; SkewVisualsClient.CONFIG.save(); this.init(); });

            addToggle(cx, cy + 120, bw, t("Подсветка блока", "Block Overlay"), SkewVisualsClient.CONFIG.blockOverlay, v -> SkewVisualsClient.CONFIG.blockOverlay = v);
            addToggle(cx + bw + 6, cy + 120, bw, t("Траектории броска", "Trajectories"), SkewVisualsClient.CONFIG.trajectories, v -> SkewVisualsClient.CONFIG.trajectories = v);
            addToggle(cx, cy + 144, bw, t("Цветной туман", "Custom Fog"), SkewVisualsClient.CONFIG.customFog, v -> SkewVisualsClient.CONFIG.customFog = v);
            addBtn(cx + bw + 6, cy + 144, bw, 20, t("§bРедактор HUD", "§bHUD Editor"),
                    b -> { if (this.client != null) this.client.setScreen(new HudEditorScreen(this)); });

        } else if (currentTab == 4) {
            friendField = new TextFieldWidget(this.textRenderer, cx, cy, 190, 20, Text.literal("Nick"));
            addDrawableChild(friendField);
            addBtn(cx + 195, cy, 85, 20, t("Добавить", "Add"), b -> {
                String name = friendField.getText().trim();
                if (!name.isEmpty() && !SkewVisualsClient.CONFIG.friends.contains(name)) {
                    SkewVisualsClient.CONFIG.friends.add(name);
                    SkewVisualsClient.CONFIG.save();
                    this.init();
                }
            });
            int fy = cy + 28;
            for (int i = 0; Math.min(SkewVisualsClient.CONFIG.friends.size(), 6) > i; i++) {
                final String fname = SkewVisualsClient.CONFIG.friends.get(i);
                addBtn(cx + 220, fy + i * 22, 60, 18, "§cX", b -> {
                    SkewVisualsClient.CONFIG.friends.remove(fname);
                    SkewVisualsClient.CONFIG.save();
                    this.init();
                });
            }
        } else if (currentTab == 5) {
            addBtn(cx, cy, bw * 2 + 6, 20, t("Язык / Language: Русский", "Language: English"),
                    b -> { SkewVisualsClient.CONFIG.russian = !SkewVisualsClient.CONFIG.russian; SkewVisualsClient.CONFIG.save(); this.init(); });
            addToggle(cx, cy + 24, bw * 2 + 6, t("RGB Перелив рамки", "RGB Border"), SkewVisualsClient.CONFIG.rgbBorder, v -> SkewVisualsClient.CONFIG.rgbBorder = v);
            addBtn(cx, cy + 52, 88, 20, "§dАнархия", b -> { SkewVisualsClient.CONFIG.applyPreset("Anarchy"); this.init(); });
            addBtn(cx + 94, cy + 52, 88, 20, "§bBedWars", b -> { SkewVisualsClient.CONFIG.applyPreset("BedWars"); this.init(); });
            addBtn(cx + 188, cy + 52, 92, 20, "§7Стандарт", b -> { SkewVisualsClient.CONFIG.applyPreset("Default"); this.init(); });
        }
    }

    private interface BoolConsumer { void accept(boolean val); }

    private void addToggle(int x, int y, int w, String label, boolean state, BoolConsumer setter) {
        addBtn(x, y, w, 20, label + ": " + (state ? "§aВКЛ" : "§cВЫКЛ"), btn -> {
            setter.accept(!state);
            SkewVisualsClient.CONFIG.save();
            this.init();
        });
    }

  @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        this.renderBackground(matrices);
        int w = 440, h = 255;
        int x = (this.width - w) / 2, y = (this.height - h) / 2;

        int borderCol = SkewVisualsClient.CONFIG.rgbBorder
                ? Color.HSBtoRGB((System.currentTimeMillis() % 4000L) / 4000.0f, 0.8f, 1.0f)
                : SkewVisualsClient.CONFIG.accentColor;

        DrawableHelper.fill(matrices, x - 2, y - 2, x + w + 2, y + h + 2, borderCol);
        DrawableHelper.fill(matrices, x, y, x + w, y + h, 0xEE0D0D14);
        DrawableHelper.fill(matrices, x, y, x + w, y + 24, 0xFF161622);
        DrawableHelper.fill(matrices, x + 133, y + 28, x + 134, y + h - 8, 0x44FFFFFF);

        DrawableHelper.drawTextWithShadow(matrices, this.textRenderer, "§b§lSKEW VISUALS §fv1.1", x + 10, y + 8, 0xFFFFFF);
        DrawableHelper.drawTextWithShadow(matrices, this.textRenderer, "§7by SKEW_YT", x + w - 75, y + 8, 0xAAAAAA);

        if (!coopStatus.isEmpty()) DrawableHelper.drawTextWithShadow(matrices, this.textRenderer, coopStatus, x + 140, y + h - 18, 0xFFFFFF);

        if (currentTab == 4) {
            int fy = y + 64;
            for (int i = 0; Math.min(SkewVisualsClient.CONFIG.friends.size(), 6) > i; i++) {
                String fname = SkewVisualsClient.CONFIG.friends.get(i);
                boolean online = FriendManager.isOnline(fname);
                DrawableHelper.drawTextWithShadow(matrices, this.textRenderer, (online ? "§a[В СЕТИ] §f" : "§7[ОФФЛАЙН] §f") + fname, x + 145, fy + i * 22, 0xFFFFFF);
            }
        } else if (currentTab == 5) {
            int iy = y + 114;
            DrawableHelper.fill(matrices, x + 139, iy - 7, x + w - 11, iy + 97, borderCol);
            DrawableHelper.fill(matrices, x + 140, iy - 6, x + w - 12, iy + 96, 0xFF13131F);
            DrawableHelper.fill(matrices, x + 140, iy - 6, x + w - 12, iy + 12, 0xFF1E1E30);
            DrawableHelper.drawTextWithShadow(matrices, this.textRenderer, t("§b§lКОМАНДА ПРОЕКТА SKEW VISUALS", "§b§lSKEW VISUALS TEAM"), x + 148, iy - 1, 0xFFFFFF);
            DrawableHelper.drawTextWithShadow(matrices, this.textRenderer, "§5[DEV] §fSKEW_YT §8- §7" + t("Создатель и разработчик", "Creator & Developer"), x + 148, iy + 20, 0xFFFFFF);
            DrawableHelper.drawTextWithShadow(matrices, this.textRenderer, "§b[BETA] §fKm1t1ion_YT §8- §7" + t("Бета-тестер", "Beta Tester"), x + 148, iy + 36, 0xFFFFFF);
            DrawableHelper.drawTextWithShadow(matrices, this.textRenderer, "§b[BETA] §fsyxar1k §8- §7" + t("Бета-тестер", "Beta Tester"), x + 148, iy + 52, 0xFFFFFF);
            DrawableHelper.fill(matrices, x + 146, iy + 68, x + w - 18, iy + 69, 0x33FFFFFF);
            DrawableHelper.drawTextWithShadow(matrices, this.textRenderer, t("§7Привязка к ПК: §aОтключена (Свободный доступ)", "§7HWID Lock: §aDisabled (Free Access)"), x + 148, iy + 76, 0xAAAAAA);
        }

        super.render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
