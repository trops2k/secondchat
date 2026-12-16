package com.example.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SecondChatScreen extends Screen {
    private final Screen parent;
    private EditBox nameBox;
    private EditBox textBox;
    private TemplateModClient.MatchType newType = TemplateModClient.MatchType.STARTS_WITH;
    private int scrollOffset = 0;

    public SecondChatScreen(Screen parent) {
        super(Component.literal("Second-Chat Einstellungen & Profile"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearWidgets();
        int cx = this.width / 2;

        this.addRenderableWidget(Button.builder(
            Component.literal("Second-Chat: " + (TemplateModClient.CFG.enabled ? "AN" : "AUS")),
            btn -> {
                TemplateModClient.CFG.enabled = !TemplateModClient.CFG.enabled;
                TemplateModClient.saveConfig();
                btn.setMessage(Component.literal("Second-Chat: " + (TemplateModClient.CFG.enabled ? "AN" : "AUS")));
            }
        ).bounds(cx - 210, 22, 130, 20).build());

        this.addRenderableWidget(Button.builder(
            Component.literal("Auch im HUD: " + (TemplateModClient.CFG.renderWhenClosed ? "JA" : "NEIN")),
            btn -> {
                TemplateModClient.CFG.renderWhenClosed = !TemplateModClient.CFG.renderWhenClosed;
                TemplateModClient.saveConfig();
                btn.setMessage(Component.literal("Auch im HUD: " + (TemplateModClient.CFG.renderWhenClosed ? "JA" : "NEIN")));
            }
        ).bounds(cx - 75, 22, 135, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Position verschieben ->"), btn -> {
            if (this.minecraft != null) {
                this.minecraft.setScreen(new SecondChatMoveScreen(this));
            }
        }).bounds(cx + 65, 22, 145, 20).build());

        this.nameBox = new EditBox(this.font, cx - 210, 48, 100, 18, Component.literal("Name"));
        this.nameBox.setMaxLength(24);
        this.nameBox.setHint(Component.literal("Profilname"));
        this.addRenderableWidget(this.nameBox);

        this.addRenderableWidget(Button.builder(Component.literal(this.newType.label()), btn -> {
            this.newType = this.newType.next();
            btn.setMessage(Component.literal(this.newType.label()));
        }).bounds(cx - 105, 47, 82, 20).build());

        this.textBox = new EditBox(this.font, cx - 18, 48, 132, 18, Component.literal("Filtertext"));
        this.textBox.setMaxLength(64);
        this.textBox.setHint(Component.literal("z.B. [HugoSMP]"));
        this.addRenderableWidget(this.textBox);

        this.addRenderableWidget(Button.builder(Component.literal("+ Hinzufügen"), btn -> {
            String text = this.textBox.getValue().trim();
            if (!text.isEmpty()) {
                String name = this.nameBox.getValue().trim();
                if (name.isEmpty()) name = text;
                TemplateModClient.CFG.rules.add(new TemplateModClient.FilterRule(name, this.newType, text, true, true));
                TemplateModClient.saveConfig();
                this.init();
            }
        }).bounds(cx + 118, 47, 92, 20).build());
        int listY = 78;
        int maxVisible = Math.max(1, (this.height - 118) / 26);
        int start = Math.min(this.scrollOffset, Math.max(0, TemplateModClient.CFG.rules.size() - 1));
        int end = Math.min(TemplateModClient.CFG.rules.size(), start + maxVisible);

        for (int i = start; i < end; i++) {
            final int idx = i;
            TemplateModClient.FilterRule r = TemplateModClient.CFG.rules.get(idx);

            this.addRenderableWidget(Button.builder(Component.literal(r.enabled ? "§aAN" : "§cAUS"), btn -> {
                r.enabled = !r.enabled;
                TemplateModClient.saveConfig();
                this.init();
            }).bounds(cx + 88, listY + 1, 38, 20).build());

            this.addRenderableWidget(Button.builder(Component.literal("Edit"), btn -> {
                if (this.minecraft != null) {
                    this.minecraft.setScreen(new RuleEditScreen(this, r));
                }
            }).bounds(cx + 130, listY + 1, 44, 20).build());

            this.addRenderableWidget(Button.builder(Component.literal("X"), btn -> {
                if (idx >= 0 && idx < TemplateModClient.CFG.rules.size()) {
                    TemplateModClient.CFG.rules.remove(idx);
                    TemplateModClient.saveConfig();
                    this.init();
                }
            }).bounds(cx + 178, listY + 1, 32, 20).build());

            listY += 26;
        }

        int bottomY = this.height - 28;
        boolean hasScroll = TemplateModClient.CFG.rules.size() > maxVisible;
        if (hasScroll) {
            this.addRenderableWidget(Button.builder(Component.literal("Speichern & Schließen"), btn -> {
                TemplateModClient.saveConfig();
                if (this.minecraft != null) this.minecraft.setScreen(this.parent);
            }).bounds(cx - 210, bottomY, 180, 20).build());

            this.addRenderableWidget(Button.builder(Component.literal("Second-Chat leeren"), btn -> {
                TemplateModClient.getSecondChat().clearMessages(true);
            }).bounds(cx - 22, bottomY, 140, 20).build());

            this.addRenderableWidget(Button.builder(Component.literal("▲"), btn -> {
                if (this.scrollOffset > 0) { this.scrollOffset--; this.init(); }
            }).bounds(cx + 124, bottomY, 40, 20).build());

            this.addRenderableWidget(Button.builder(Component.literal("▼"), btn -> {
                if (this.scrollOffset + maxVisible < TemplateModClient.CFG.rules.size()) { this.scrollOffset++; this.init(); }
            }).bounds(cx + 170, bottomY, 40, 20).build());
        } else {
            this.addRenderableWidget(Button.builder(Component.literal("Speichern & Schließen"), btn -> {
                TemplateModClient.saveConfig();
                if (this.minecraft != null) this.minecraft.setScreen(this.parent);
            }).bounds(cx - 190, bottomY, 185, 20).build());

            this.addRenderableWidget(Button.builder(Component.literal("Second-Chat leeren"), btn -> {
                TemplateModClient.getSecondChat().clearMessages(true);
            }).bounds(cx + 5, bottomY, 185, 20).build());
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        int cx = this.width / 2;
        g.drawCenteredString(this.font, this.title, cx, 7, 0xFFFFFFFF);

        int listY = 78;
        int maxVisible = Math.max(1, (this.height - 118) / 26);
        int start = Math.min(this.scrollOffset, Math.max(0, TemplateModClient.CFG.rules.size() - 1));
        int end = Math.min(TemplateModClient.CFG.rules.size(), start + maxVisible);

        for (int i = start; i < end; i++) {
            TemplateModClient.FilterRule r = TemplateModClient.CFG.rules.get(i);
            String hideTag = r.hideInMain ? "§8[Nur 2. Chat]" : "§8[Beide Chats]";
            String top = String.format("§f§l%s §7(%s) %s", r.name, r.matchType.label(), hideTag);
            String bot = "§e\"" + r.text + "\"";
            g.drawString(this.font, top, cx - 210, listY, 0xFFFFFFFF);
            g.drawString(this.font, bot, cx - 210, listY + 11, 0xFFFFFFFF);
            listY += 26;
        }
    }
}
