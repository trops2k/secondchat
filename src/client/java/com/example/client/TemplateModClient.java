package com.example.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class TemplateModClient implements ClientModInitializer {
    private static final List<Component> SECOND_CHAT = new ArrayList<>();
    private static final List<Long> TIMESTAMPS = new ArrayList<>();

    @Override
    public void onInitializeClient() {
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {
            if (overlay) return true;
            String raw = message.getString();
            if (raw.startsWith("[HugoSMP]") || raw.startsWith("[Nachricht]") || raw.contains("Tropsi")) {
                SECOND_CHAT.add(0, message);
                TIMESTAMPS.add(0, System.currentTimeMillis());
                if (SECOND_CHAT.size() > 15) {
                    SECOND_CHAT.remove(SECOND_CHAT.size() - 1);
                    TIMESTAMPS.remove(TIMESTAMPS.size() - 1);
                }
                return false;
            }
            return true;
        });

        HudRenderCallback.EVENT.register((graphics, tickCounter) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.options.hideGui || SECOND_CHAT.isEmpty()) return;

            int screenWidth = mc.getWindow().getGuiScaledWidth();
            int screenHeight = mc.getWindow().getGuiScaledHeight();
            boolean chatOpen = mc.screen != null;
            long now = System.currentTimeMillis();

            int x = screenWidth - 210;
            int y = screenHeight - 48;

            for (int i = 0; i < SECOND_CHAT.size(); i++) {
                long age = now - TIMESTAMPS.get(i);
                if (!chatOpen && age > 10000) break;

                Component line = SECOND_CHAT.get(i);
                graphics.fill(x - 2, y - 1, screenWidth - 4, y + 9, 0x80000000);
                graphics.drawString(mc.font, line, x, y, 0xFFFFFF, true);
                y -= 10;
            }
        });
    }
}
