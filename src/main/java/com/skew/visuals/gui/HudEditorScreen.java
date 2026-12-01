package com.skew.visuals.gui;

import com.skew.visuals.SkewVisualsClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;

public class HudEditorScreen extends Screen {
    private final Screen parent;
    private int dragging = -1; // 0:Watermark, 1:Keystrokes, 2:Armor, 3:Potion
    private int offX, offY;

    public HudEditorScreen(Screen parent) {
        super(new LiteralText("HUD Editor"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        boolean ru = SkewVisualsClient.CONFIG.russian;
        addButton(new ButtonWidget(this.width / 2 - 50, this.height - 30, 100, 20, new LiteralText(ru ? "Сохранить" : "Save"), b -> {
            SkewVisualsClient.CONFIG.save();
            if (this.client != null) this.client.openScreen(parent);
        }));
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        this.renderBackground(matrices);
        boolean ru = SkewVisualsClient.CONFIG.russian;
        drawCenteredText(matrices, this.textRenderer, ru ? "§bПеретаскивайте блоки HUD мышкой по экрану" : "§bDrag HUD elements anywhere on screen", this.width / 2, 12, 0xFFFFFF);

        drawBox(matrices, SkewVisualsClient.CONFIG.watermarkX, SkewVisualsClient.CONFIG.watermarkY, 125, 16, "Watermark");
        drawBox(matrices, SkewVisualsClient.CONFIG.keystrokesX, SkewVisualsClient.CONFIG.keystrokesY, 64, 62, "Keystrokes");
        drawBox(matrices, SkewVisualsClient.CONFIG.armorX, SkewVisualsClient.CONFIG.armorY, 80, 18, "Armor HUD");
        drawBox(matrices, SkewVisualsClient.CONFIG.potionX, SkewVisualsClient.CONFIG.potionY, 95, 36, "Potion HUD");

        super.render(matrices, mouseX, mouseY, delta);
    }

    private void drawBox(MatrixStack matrices, int x, int y, int w, int h, String label) {
        fill(matrices, x, y, x + w, y + h, 0xAA1E1E2E);
        fill(matrices, x, y, x + w, y + 1, 0xFF00F5D4);
        fill(matrices, x, y + h - 1, x + w, y + h, 0xFF00F5D4);
        drawStringWithShadow(matrices, this.textRenderer, label, x + 4, y + 4, 0xFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        if (hit(mx, my, SkewVisualsClient.CONFIG.watermarkX, SkewVisualsClient.CONFIG.watermarkY, 125, 16)) {
            dragging = 0; offX = (int) mx - SkewVisualsClient.CONFIG.watermarkX; offY = (int) my - SkewVisualsClient.CONFIG.watermarkY;
        } else if (hit(mx, my, SkewVisualsClient.CONFIG.keystrokesX, SkewVisualsClient.CONFIG.keystrokesY, 64, 62)) {
            dragging = 1; offX = (int) mx - SkewVisualsClient.CONFIG.keystrokesX; offY = (int) my - SkewVisualsClient.CONFIG.keystrokesY;
        } else if (hit(mx, my, SkewVisualsClient.CONFIG.armorX, SkewVisualsClient.CONFIG.armorY, 80, 18)) {
            dragging = 2; offX = (int) mx - SkewVisualsClient.CONFIG.armorX; offY = (int) my - SkewVisualsClient.CONFIG.armorY;
        } else if (hit(mx, my, SkewVisualsClient.CONFIG.potionX, SkewVisualsClient.CONFIG.potionY, 95, 36)) {
            dragging = 3; offX = (int) mx - SkewVisualsClient.CONFIG.potionX; offY = (int) my - SkewVisualsClient.CONFIG.potionY;
        }
        return super.mouseClicked(mx, my, btn);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy) {
        if (dragging == 0) { SkewVisualsClient.CONFIG.watermarkX = (int) mx - offX; SkewVisualsClient.CONFIG.watermarkY = (int) my - offY; }
        if (dragging == 1) { SkewVisualsClient.CONFIG.keystrokesX = (int) mx - offX; SkewVisualsClient.CONFIG.keystrokesY = (int) my - offY; }
        if (dragging == 2) { SkewVisualsClient.CONFIG.armorX = (int) mx - offX; SkewVisualsClient.CONFIG.armorY = (int) my - offY; }
        if (dragging == 3) { SkewVisualsClient.CONFIG.potionX = (int) mx - offX; SkewVisualsClient.CONFIG.potionY = (int) my - offY; }
        return super.mouseDragged(mx, my, btn, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int btn) {
        dragging = -1;
        return super.mouseReleased(mx, my, btn);
    }

    private boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }
}
