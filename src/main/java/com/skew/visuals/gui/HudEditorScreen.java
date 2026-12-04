package com.skew.visuals.gui;

import com.skew.visuals.SkewVisualsClient;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class HudEditorScreen extends Screen {
    private final Screen parent;
    private int dragging = -1;
    private int offX, offY;

    public HudEditorScreen(Screen parent) {
        super(Component.literal("HUD Editor"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        boolean ru = SkewVisualsClient.CONFIG.russian;
        addRenderableWidget(Button.builder(Component.literal(ru ? "Сохранить и выйти" : "Save & Exit"), b -> {
            SkewVisualsClient.CONFIG.save();
            if (this.minecraft != null) this.minecraft.setScreen(parent);
        }).bounds(this.width / 2 - 55, this.height - 30, 110, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        this.extractBackground(g, mouseX, mouseY, delta);
        boolean ru = SkewVisualsClient.CONFIG.russian;
        g.drawCenteredString(this.font, ru ? "§bПеретаскивайте элементы мышкой" : "§bDrag HUD elements with mouse", this.width / 2, 10, 0xFFFFFF);

        drawBox(g, SkewVisualsClient.CONFIG.watermarkX, SkewVisualsClient.CONFIG.watermarkY, 120, 16, "Watermark");
        drawBox(g, SkewVisualsClient.CONFIG.keystrokesX, SkewVisualsClient.CONFIG.keystrokesY, 64, 62, "Keystrokes");
        drawBox(g, SkewVisualsClient.CONFIG.armorX, SkewVisualsClient.CONFIG.armorY, 80, 24, "Armor HUD");
        drawBox(g, SkewVisualsClient.CONFIG.potionX, SkewVisualsClient.CONFIG.potionY, 90, 30, "Potion HUD");

        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    private void drawBox(GuiGraphicsExtractor g, int x, int y, int w, int h, String name) {
        g.fill(x, y, x + w, y + h, 0x998A2BE2);
        g.drawString(this.font, name, x + 4, y + 4, 0xFFFFFF);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        double mx = event.x(), my = event.y();
        if (event.button() == 0) {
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
        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        double mx = event.x(), my = event.y();
        if (dragging == 0) { SkewVisualsClient.CONFIG.watermarkX = (int) mx - offX; SkewVisualsClient.CONFIG.watermarkY = (int) my - offY; }
        else if (dragging == 1) { SkewVisualsClient.CONFIG.keystrokesX = (int) mx - offX; SkewVisualsClient.CONFIG.keystrokesY = (int) my - offY; }
        else if (dragging == 2) { SkewVisualsClient.CONFIG.armorX = (int) mx - offX; SkewVisualsClient.CONFIG.armorY = (int) my - offY; }
        else if (dragging == 3) { SkewVisualsClient.CONFIG.potionX = (int) mx - offX; SkewVisualsClient.CONFIG.potionY = (int) my - offY; }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = -1;
        return super.mouseReleased(event);
    }

    private boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && x + w >= mx && my >= y && y + h >= my;
    }
}
