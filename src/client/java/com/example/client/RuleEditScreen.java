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
