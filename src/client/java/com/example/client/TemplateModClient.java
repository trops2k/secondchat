package com.example.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

public class TemplateModClient implements ClientModInitializer {
    private static final List<Component> SECOND_CHAT = new ArrayList<>();
    private static final List<Long> TIMESTAMPS = new ArrayList<>();
    private static int captureFollowUp = 0;

    private static boolean handleMessage(Component message) {
        String raw = message.getString();
        boolean matches = raw.startsWith("[HugoSMP]")
                || raw.startsWith("[Nachricht]")
                || raw.startsWith("Nachricht ")
                || raw.contains("Tropsi");

        if (matches) {
            addLine(message);
            if (raw.startsWith("[HugoSMP]") && raw.contains("Teleportations-Anfrage")) {
                captureFollowUp = 2; // Nimmt "Annehmen" & "Ablehnen" direkt mit
            }
            return false;
        }

        if (captureFollowUp > 0) {
            captureFollowUp--;
            addLine(message);
            return false;
        }

        return true;
    }

    private static void addLine(Component message) {
        SECOND_CHAT.add(0, message);
        TIMESTAMPS.add(0, System.currentTimeMillis());
        if (SECOND_CHAT.size() > 25) {
            SECOND_CHAT.remove(SECOND_CHAT.size() - 1);
            TIMESTAMPS.remove(TIMESTAMPS.size() - 1);
        }
    }

    @Override
    public void onInitializeClient() {
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> overlay || handleMessage(message));
        ClientReceiveMessageEvents.ALLOW_CHAT.register((message, signedMessage, sender, params, receptionTimestamp) -> handleMessage(message));

        HudRenderCallback.EVENT.register((graphics, tickCounter) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.options.hideGui || SECOND_CHAT.isEmpty()) return;

            int screenWidth = mc.getWindow().getGuiScaledWidth();
            int screenHeight = mc.getWindow().getGuiScaledHeight();
            boolean chatOpen = mc.screen != null;
            long now = System.currentTimeMillis();

            int width = 275; // Breiteres Fenster wie im Screenshot
            int x = screenWidth - width - 4;
            int y = screenHeight - 48;
            int maxLines = chatOpen ? 18 : 10;
            int drawnLines = 0;

            for (int i = 0; i < SECOND_CHAT.size(); i++) {
                long age = now - TIMESTAMPS.get(i);
                if (!chatOpen && age > 10000) break;

                List<FormattedCharSequence> wrapped = mc.font.split(SECOND_CHAT.get(i), width - 6);
                for (int w = wrapped.size() - 1; w >= 0; w--) {
                    if (drawnLines >= maxLines) return;
                    graphics.fill(x - 2, y - 1, screenWidth - 4, y + 9, 0x80000000);
                    graphics.drawString(mc.font, wrapped.get(w), x, y, 0xFFFFFF, true);
                    y -= 10;
                    drawnLines++;
                }
            }
        });
    }
}
