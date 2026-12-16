package com.example.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class SecondChatMoveScreen extends Screen {
    private final Screen parent;
    private boolean dragging = false;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;
    private int tempX;
    private int tempY;

    public SecondChatMoveScreen(Screen parent) {
        super(Component.literal("Second-Chat Position verschieben"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int sw = this.width;
        int chatW = ChatComponent.getWidth(this.minecraft != null ? this.minecraft.options.chatWidth().get() : 1.0);

        this.tempX = TemplateModClient.CFG.offsetX == Integer.MIN_VALUE
            ? Math.max(4, sw - chatW - 12)
            : TemplateModClient.CFG.offsetX;
        this.tempY = TemplateModClient.CFG.offsetY;

        int cx = sw / 2;
        int topY = 12;

        this.addRenderableWidget(Button.builder(Component.literal("Speichern"), btn -> {
            TemplateModClient.CFG.offsetX = this.tempX;
            TemplateModClient.CFG.offsetY = this.tempY;
            TemplateModClient.saveConfig();
            if (this.minecraft != null) this.minecraft.setScreen(this.parent);
        }).bounds(cx - 145, topY, 90, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Standard (Rechts)"), btn -> {
            this.tempX = Math.max(4, this.width - chatW - 12);
            this.tempY = 0;
        }).bounds(cx - 50, topY, 110, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Abbrechen"), btn -> {
            if (this.minecraft != null) this.minecraft.setScreen(this.parent);
        }).bounds(cx + 65, topY, 80, 20).build());
    }

    private int[] getBoxBounds() {
        int chatW = ChatComponent.getWidth(this.minecraft != null ? this.minecraft.options.chatWidth().get() : 1.0);
        int boxH = 120;
        int bottomY = this.height - 40 + this.tempY;
        int topY = Math.max(38, bottomY - boxH);
        return new int[]{this.tempX, topY, this.tempX + chatW, bottomY};
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true;
        if (event.button() == 0) {
            int[] b = this.getBoxBounds();
            if (event.x() >= b[0] && event.x() <= b[2] && event.y() >= b[1] && event.y() <= b[3]) {
                this.dragging = true;
                this.dragOffsetX = (int) event.x() - this.tempX;
                this.dragOffsetY = (int) event.y() - this.tempY;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (this.dragging && event.button() == 0) {
            int chatW = ChatComponent.getWidth(this.minecraft != null ? this.minecraft.options.chatWidth().get() : 1.0);
            this.tempX = Math.max(2, Math.min(this.width - chatW - 2, (int) event.x() - this.dragOffsetX));
            this.tempY = Math.max(-(this.height - 165), Math.min(35, (int) event.y() - this.dragOffsetY));
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == 0 && this.dragging) {
            this.dragging = false;
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        int[] b = this.getBoxBounds();

        g.fill(b[0], b[1], b[2], b[3], 0x88112233);
        g.fill(b[0], b[1], b[2], b[1] + 2, 0xFF33FF88);
        g.fill(b[0], b[3] - 2, b[2], b[3], 0xFF33FF88);
        g.fill(b[0], b[1], b[0] + 2, b[3], 0xFF33FF88);
        g.fill(b[2] - 2, b[1], b[2], b[3], 0xFF33FF88);

        g.drawString(this.font, "§a§lSecondChat by Tropsi §7(Hier ziehen!)", b[0] + 6, b[1] + 8, 0xFFFFFFFF);
        g.drawString(this.font, "§7[HugoSMP] Beispiel-Nachricht...", b[0] + 6, b[1] + 24, 0xFFFFFFFF);
        g.drawString(this.font, "§7[Nachricht] Hey Tropsi!", b[0] + 6, b[1] + 36, 0xFFFFFFFF);
        g.drawString(this.font, "§ePosition: X=" + this.tempX + " | Y-Versatz=" + this.tempY, b[0] + 6, b[3] - 14, 0xFFFFFF55);
    }
}
