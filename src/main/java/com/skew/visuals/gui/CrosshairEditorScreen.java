package com.skew.visuals.gui;

import com.skew.visuals.SkewVisualsClient;
import com.skew.visuals.config.VisualConfig;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;

public class CrosshairEditorScreen extends Screen {
    private final Screen parent;
    private int selectedColor = 0xFF00F5D4;
    private final int[] palette = {
            0xFFFFFFFF, 0xFF00F5D4, 0xFF8A2BE2, 0xFFFF2A6D,
            0xFFFFD60A, 0xFF00FF66, 0xFF00B4D8, 0xFFFF6B00
    };

    public CrosshairEditorScreen(Screen parent) {
        super(Text.literal("Crosshair Editor 11x11"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int cy = this.height / 2;
        boolean ru = SkewVisualsClient.CONFIG.russian;

        for (int i = 0; palette.length > i; i++) {
            final int col = palette[i];
            addDrawableChild(ButtonWidget.builder(Text.literal(""), b -> selectedColor = col)
                    .dimensions(cx - 110 + i * 28, cy + 72, 24, 18).build());
        }

        addDrawableChild(ButtonWidget.builder(Text.literal(ru ? "Очистить" : "Clear"), b -> {
            SkewVisualsClient.CONFIG.customGrid = VisualConfig.createEmptyGrid();
        }).dimensions(cx - 110, cy + 96, 70, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("RGB: " + (SkewVisualsClient.CONFIG.crosshairRgb ? "ON" : "OFF")), b -> {
            SkewVisualsClient.CONFIG.crosshairRgb = !SkewVisualsClient.CONFIG.crosshairRgb;
            b.setMessage(Text.literal("RGB: " + (SkewVisualsClient.CONFIG.crosshairRgb ? "ON" : "OFF")));
        }).dimensions(cx - 35, cy + 96, 70, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal(ru ? "Готово" : "Done"), b -> {
            SkewVisualsClient.CONFIG.crosshairStyle = 7;
            SkewVisualsClient.CONFIG.save();
            if (this.client != null) this.client.setScreen(parent);
        }).dimensions(cx + 40, cy + 96, 70, 20).build());
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        this.renderBackground(matrices);
        int cx = this.width / 2;
        int cy = this.height / 2 - 15;
        int cell = 12;
        int startX = cx - (11 * cell) / 2;
        int startY = cy - (11 * cell) / 2;

        DrawableHelper.fill(matrices, startX - 8, startY - 24, startX + 11 * cell + 8, startY + 11 * cell + 8, 0xE610101A);
        boolean ru = SkewVisualsClient.CONFIG.russian;
        DrawableHelper.drawCenteredTextWithShadow(matrices, this.textRenderer, ru ? "§dРедактор прицела (ЛКМ - рисовать, ПКМ - стереть)" : "§dPixel Crosshair Editor (LMB - Draw, RMB - Erase)", cx, startY - 16, 0xFFFFFF);

        for (int row = 0; 11 > row; row++) {
            for (int col = 0; 11 > col; col++) {
                int x = startX + col * cell;
                int y = startY + row * cell;
                int idx = row * 11 + col;
                int bg = (row == 5 && col == 5) ? 0xFF3A3A55 : 0xFF1A1A28;
                DrawableHelper.fill(matrices, x, y, x + cell - 1, y + cell - 1, bg);
                int px = SkewVisualsClient.CONFIG.customGrid.get(idx);
                if (px != 0) {
                    DrawableHelper.fill(matrices, x + 1, y + 1, x + cell - 2, y + cell - 2, px);
                }
            }
        }

        super.render(matrices, mouseX, mouseY, delta);

        int py = this.height / 2 + 72;
        for (int i = 0; palette.length > i; i++) {
            int px = cx - 110 + i * 28;
            if (palette[i] == selectedColor) {
                DrawableHelper.fill(matrices, px - 1, py - 1, px + 25, py + 19, 0xFFFFFFFF);
            }
            DrawableHelper.fill(matrices, px + 3, py + 3, px + 21, py + 15, palette[i]);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        handleGridClick(mouseX, mouseY, button);
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        handleGridClick(mouseX, mouseY, button);
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    private void handleGridClick(double mouseX, double mouseY, int button) {
        int cx = this.width / 2;
        int cy = this.height / 2 - 15;
        int cell = 12;
        int startX = cx - (11 * cell) / 2;
        int startY = cy - (11 * cell) / 2;
        int col = (int) ((mouseX - startX) / cell);
        int row = (int) ((mouseY - startY) / cell);
        if (col >= 0 && 11 > col && row >= 0 && 11 > row) {
            int idx = row * 11 + col;
            SkewVisualsClient.CONFIG.customGrid.set(idx, (button == 1) ? 0 : selectedColor);
        }
    }
}
