package com.skew.visuals.gui;

import com.skew.visuals.SkewVisualsClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;

public class HudEditorScreen extends Screen {
    private final Screen parent;
    private int dragging = -1;
    private int offX, offY;

    public HudEditorScreen(Screen parent) {
        super(Text.literal("HUD Editor"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        boolean ru = SkewVisualsClient.CONFIG.russian;
        addDrawableChild(ButtonWidget.builder(Text.literal(ru ? "Сохранить и выйти" : "Save & Exit"), b -> {
            SkewVisualsClient.CONFIG.save();
            if (this.client != null) this.client.setScreen(parent);
        }).dimensions(this.width / 2 - 55, this.height - 30, 110, 20).build());
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        this.renderBackground(matrices);
        boolean ru = SkewVisualsClient.CONFIG.russian;
        DrawableHelper.drawCenteredTextWithShadow(matrices, this.textRenderer, ru ? "§bПеретаскивайте элементы мышкой" : "§bDrag HUD elements with mouse", this.width / 2, 10, 0xFFFFFF);

        drawBox(matrices, SkewVisualsClient.CONFIG.watermarkX, SkewVisualsClient.CONFIG.watermarkY, 120, 16, "Watermark");
        drawBox(matrices, SkewVisualsClient.CONFIG.keystrokesX, SkewVisualsClient.CONFIG.keystrokesY, 64, 62, "Keystrokes");
        drawBox(matrices, SkewVisualsClient.CONFIG.armorX, SkewVisualsClient.CONFIG.armorY, 80, 24, "Armor HUD");
        drawBox(matrices, SkewVisualsClient.CONFIG.potionX, SkewVisualsClient.CONFIG.potionY, 90, 30, "Potion HUD");

        super.render(matrices, mouseX, mouseY, delta);
    }

    private void drawBox(MatrixStack matrices, int x, int y, int w, int h, String name) {
        DrawableHelper.fill(matrices, x, y, x + w, y + h, 0x998A2BE2);
        DrawableHelper.drawTextWithShadow(matrices, this.textRenderer, name, x + 4, y + 4, 0xFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
            if (hit(mx, my, SkewVisualsClient.CONFIG.watermarkX, SkewVisualsClient.CONFIG.watermarkY, 120, 16)) {
                dragging = 0; offX = (int) mx - SkewVisualsClient.CONFIG.watermarkX; offY = (int) my - SkewVisualsClient.CONFIG.watermarkY;
            } else if (hit(mx, my, SkewVisualsClient.CONFIG.keystrokesX, SkewVisualsClient.CONFIG.keystrokesY, 64, 62)) {
                dragging = 1; offX = (int) mx - SkewVisualsClient.CONFIG.keystrokesX; offY = (int) my - SkewVisualsClient.CONFIG.keystrokesY;
            } else if (hit(mx, my, SkewVisualsClient.CONFIG.armorX, SkewVisualsClient.CONFIG.armorY, 80, 24)) {
                dragging = 2; offX = (int) mx - SkewVisualsClient.CONFIG.armorX; offY = (int) my - SkewVisualsClient.CONFIG.armorY;
            } else if (hit(mx, my, SkewVisualsClient.CONFIG.potionX, SkewVisualsClient.CONFIG.potionY, 90, 30)) {
                dragging = 3; offX = (int) mx - SkewVisualsClient.CONFIG.potionX; offY = (int) my - SkewVisualsClient.CONFIG.potionY;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging == 0) { SkewVisualsClient.CONFIG.watermarkX = (int) mx - offX; SkewVisualsClient.CONFIG.watermarkY = (int) my - offY; }
        else if (dragging == 1) { SkewVisualsClient.CONFIG.keystrokesX = (int) mx - offX; SkewVisualsClient.CONFIG.keystrokesY = (int) my - offY; }
        else if (dragging == 2) { SkewVisualsClient.CONFIG.armorX = (int) mx - offX; SkewVisualsClient.CONFIG.armorY = (int) my - offY; }
        else if (dragging == 3) { SkewVisualsClient.CONFIG.potionX = (int) mx - offX; SkewVisualsClient.CONFIG.potionY = (int) my - offY; }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = -1;
        return super.mouseReleased(mx, my, button);
    }

    private boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && x + w >= mx && my >= y && y + h >= my;
    }
}
