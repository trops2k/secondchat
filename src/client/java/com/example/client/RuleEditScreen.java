package com.example.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class RuleEditScreen extends Screen {
    private final Screen parent;
    private final TemplateModClient.FilterRule rule;
    private EditBox nameBox;
    private EditBox textBox;
    private TemplateModClient.MatchType matchType;
    private boolean hideInMain;
    private boolean enabled;

    public RuleEditScreen(Screen parent, TemplateModClient.FilterRule rule) {
        super(Component.literal("Filter-Profil bearbeiten"));
        this.parent = parent;
        this.rule = rule;
        this.matchType = rule.matchType;
        this.hideInMain = rule.hideInMain;
        this.enabled = rule.enabled;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = 38;

        this.nameBox = new EditBox(this.font, cx - 120, y, 240, 18, Component.literal("Profilname"));
        this.nameBox.setMaxLength(32);
        this.nameBox.setValue(this.rule.name);
        this.nameBox.setHint(Component.literal("z.B. Server-Meldungen"));
        this.addRenderableWidget(this.nameBox);
        y += 32;

        this.addRenderableWidget(Button.builder(Component.literal("Typ: " + this.matchType.label()), btn -> {
            this.matchType = this.matchType.next();
            btn.setMessage(Component.literal("Typ: " + this.matchType.label()));
        }).bounds(cx - 120, y, 240, 20).build());
        y += 28;

        this.textBox = new EditBox(this.font, cx - 120, y, 240, 18, Component.literal("Filtertext"));
        this.textBox.setMaxLength(80);
        this.textBox.setValue(this.rule.text);
        this.textBox.setHint(Component.literal("z.B. [HugoSMP]"));
        this.addRenderableWidget(this.textBox);
        y += 28;

        this.addRenderableWidget(Button.builder(Component.literal("Im Hauptchat ausblenden: " + (this.hideInMain ? "JA" : "NEIN")), btn -> {
            this.hideInMain = !this.hideInMain;
            btn.setMessage(Component.literal("Im Hauptchat ausblenden: " + (this.hideInMain ? "JA" : "NEIN")));
        }).bounds(cx - 120, y, 240, 20).build());
        y += 24;

        this.addRenderableWidget(Button.builder(Component.literal("Profil aktiv: " + (this.enabled ? "AN" : "AUS")), btn -> {
            this.enabled = !this.enabled;
            btn.setMessage(Component.literal("Profil aktiv: " + (this.enabled ? "AN" : "AUS")));
        }).bounds(cx - 120, y, 240, 20).build());
        y += 28;

        this.addRenderableWidget(Button.builder(Component.literal("Speichern"), btn -> {
            String newName = this.nameBox.getValue().trim();
            String newText = this.textBox.getValue().trim();
            if (!newText.isEmpty()) {
                this.rule.name = newName.isEmpty() ? newText : newName;
                this.rule.text = newText;
                this.rule.matchType = this.matchType;
                this.rule.hideInMain = this.hideInMain;
                this.rule.enabled = this.enabled;
                TemplateModClient.saveConfig();
            }
            if (this.minecraft != null) this.minecraft.setScreen(this.parent);
        }).bounds(cx - 120, y, 115, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Abbrechen"), btn -> {
            if (this.minecraft != null) this.minecraft.setScreen(this.parent);
        }).bounds(cx + 5, y, 115, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        int cx = this.width / 2;
        g.drawCenteredString(this.font, this.title, cx, 10, 0xFFFFFFFF);
        g.drawString(this.font, "Profilname:", cx - 120, 27, 0xFFCCCCCC);
        g.drawString(this.font, "Suchwort / Präfix:", cx - 120, 87, 0xFFCCCCCC);
    }
}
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
        int sh = this.height;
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

        g.drawString(this.font, "§a§lSecond-Chat Vorschau (Hier ziehen!)", b[0] + 6, b[1] + 8, 0xFFFFFFFF);
        g.drawString(this.font, "§7[HugoSMP] Beispiel-Nachricht...", b[0] + 6, b[1] + 24, 0xFFFFFFFF);
        g.drawString(this.font, "§7[Nachricht] Hey Tropsi!", b[0] + 6, b[1] + 36, 0xFFFFFFFF);
        g.drawString(this.font, "§ePosition: X=" + this.tempX + " | Y-Versatz=" + this.tempY, b[0] + 6, b[3] - 14, 0xFFFFFF55);
    }
}
