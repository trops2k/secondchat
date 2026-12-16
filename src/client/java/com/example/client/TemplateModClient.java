package com.example.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.blaze3d.platform.InputConstants;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class TemplateModClient implements ClientModInitializer {
    static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    static final Path FOLDER_PATH = resolveDesktopFolder();
    static final Path CFG_PATH = FOLDER_PATH.resolve("config.json");
    public static Config CFG = new Config();

    public static ChatComponent secondChat;
    private KeyMapping menuKey;

    static Path resolveDesktopFolder() {
        Path home = Paths.get(System.getProperty("user.home"));
        Path oneDriveDesktop = home.resolve("OneDrive").resolve("Desktop");
        Path desktop = Files.isDirectory(oneDriveDesktop) ? oneDriveDesktop : home.resolve("Desktop");
        return desktop.resolve("SecondChat_Config");
    }

    public static ChatComponent getSecondChat() {
        if (secondChat == null) {
            secondChat = new ChatComponent(Minecraft.getInstance());
        }
        return secondChat;
    }

    public static int getComputedOffsetX(Minecraft mc) {
        int sw = mc.getWindow().getGuiScaledWidth();
        int chatW = ChatComponent.getWidth(mc.options.chatWidth().get());
        if (CFG.offsetX == Integer.MIN_VALUE) {
            return Math.max(4, sw - chatW - 12);
        }
        return Math.max(2, Math.min(sw - chatW - 2, CFG.offsetX));
    }

    public static int getComputedOffsetY() {
        return CFG.offsetY;
    }

    public static FilterRule findMatchingRule(Component message) {
        if (!CFG.enabled || message == null) return null;
        String raw = message.getString();
        for (FilterRule r : CFG.rules) {
            if (!r.enabled || r.text == null || r.text.isEmpty()) continue;
            boolean matched = switch (r.matchType) {
                case STARTS_WITH -> raw.startsWith(r.text);
                case CONTAINS -> raw.contains(r.text);
                case ENDS_WITH -> raw.endsWith(r.text);
            };
            if (matched) return r;
        }
        return null;
    }

    public static boolean isSecondChatMessage(Component message) {
        return findMatchingRule(message) != null;
    }
    public static void renderSecondChatRight(GuiGraphics graphics, int tickCount, int mouseX, int mouseY, boolean focused) {
        if (!CFG.enabled) return;
        Minecraft mc = Minecraft.getInstance();
        int offsetX = getComputedOffsetX(mc);
        int offsetY = getComputedOffsetY();

        graphics.pose().pushMatrix();
        graphics.pose().translate((float) offsetX, (float) offsetY);
        getSecondChat().render(graphics, mc.font, tickCount, mouseX - offsetX, mouseY - offsetY, focused, false);
        graphics.pose().popMatrix();
    }

    @Override
    public void onInitializeClient() {
        loadConfig();
        this.menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.secondchat.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, KeyMapping.Category.MISC
        ));

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath("secondchat", "hud"), (graphics, tickCounter) -> {
            Minecraft mc = Minecraft.getInstance();
            if (CFG.enabled && CFG.renderWhenClosed && !(mc.screen instanceof ChatScreen) && !(mc.screen instanceof SecondChatMoveScreen)) {
                renderSecondChatRight(graphics, mc.gui.getGuiTicks(), 0, 0, false);
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (this.menuKey.consumeClick()) {
                client.setScreen(new SecondChatScreen(client.screen));
            }
        });
    }

    public static void loadConfig() {
        try {
            if (Files.exists(CFG_PATH)) {
                Config loaded = GSON.fromJson(Files.readString(CFG_PATH), Config.class);
                if (loaded != null) {
                    if (loaded.rules == null) loaded.rules = new ArrayList<>();
                    CFG = loaded;
                    return;
                }
            }
        } catch (Exception ignored) {}

        CFG.rules.clear();
        CFG.rules.add(new FilterRule("HugoSMP Server", MatchType.STARTS_WITH, "[HugoSMP]", true, true));
        CFG.rules.add(new FilterRule("Privatnachrichten", MatchType.STARTS_WITH, "[Nachricht]", true, true));
        CFG.rules.add(new FilterRule("Mein Name", MatchType.CONTAINS, "Tropsi", true, true));
        saveConfig();
    }

    public static void saveConfig() {
        try {
            Files.createDirectories(FOLDER_PATH);
            Files.writeString(CFG_PATH, GSON.toJson(CFG));
        } catch (Exception ignored) {}
    }

    public enum MatchType {
        STARTS_WITH("StartsWith"),
        CONTAINS("Contains"),
        ENDS_WITH("EndsWith");

        private final String label;
        MatchType(String label) { this.label = label; }
        public String label() { return this.label; }
        public MatchType next() {
            MatchType[] vals = values();
            return vals[(this.ordinal() + 1) % vals.length];
        }
    }

    public static final class FilterRule {
        public String name;
        public MatchType matchType;
        public String text;
        public boolean hideInMain;
        public boolean enabled;

        public FilterRule(String name, MatchType matchType, String text, boolean hideInMain, boolean enabled) {
            this.name = name;
            this.matchType = matchType;
            this.text = text;
            this.hideInMain = hideInMain;
            this.enabled = enabled;
        }
    }

    public static final class Config {
        public boolean enabled = true;
        public boolean renderWhenClosed = true;
        public int offsetX = Integer.MIN_VALUE;
        public int offsetY = 0;
        public List<FilterRule> rules = new ArrayList<>();
    }
}
