package com.example.client.mixin;

import com.example.client.TemplateModClient;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin {
    @Unique
    private boolean secondChat$reentry = false;

    @Inject(method = "render", at = @At("TAIL"))
    private void renderSecondChatOpen(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        TemplateModClient.renderSecondChatRight(graphics, Minecraft.getInstance().gui.getGuiTicks(), mouseX, mouseY, true);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void clickSecondChat(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        if (this.secondChat$reentry || !TemplateModClient.CFG.enabled || event.button() != 0) return;

        Minecraft mc = Minecraft.getInstance();
        int offsetX = TemplateModClient.getComputedOffsetX(mc);
        int offsetY = TemplateModClient.getComputedOffsetY();
        int chatW = ChatComponent.getWidth(mc.options.chatWidth().get());

        if (event.x() >= offsetX && event.x() <= offsetX + chatW) {
            Field chatField = null;
            ChatComponent originalChat = null;
            try {
                for (Field f : Gui.class.getDeclaredFields()) {
                    if (f.getType() == ChatComponent.class) {
                        f.setAccessible(true);
                        chatField = f;
                        originalChat = (ChatComponent) f.get(mc.gui);
                        break;
                    }
                }
                if (chatField != null && originalChat != null) {
                    this.secondChat$reentry = true;
                    chatField.set(mc.gui, TemplateModClient.getSecondChat());
                    MouseButtonEvent shifted = new MouseButtonEvent(event.x() - offsetX, event.y() - offsetY, event.buttonInfo());
                    boolean result = ((ChatScreen) (Object) this).mouseClicked(shifted, doubleClick);
                    if (result) {
                        cir.setReturnValue(true);
                    }
                }
            } catch (Exception ignored) {
            } finally {
                this.secondChat$reentry = false;
                if (chatField != null && originalChat != null) {
                    try {
                        chatField.set(mc.gui, originalChat);
                    } catch (Exception ignored) {}
                }
            }
        }
    }

    @Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
    private void scrollSecondChat(double mouseX, double mouseY, double horizontalAmount, double verticalAmount, CallbackInfoReturnable<Boolean> cir) {
        if (!TemplateModClient.CFG.enabled) return;
        Minecraft mc = Minecraft.getInstance();
        int offsetX = TemplateModClient.getComputedOffsetX(mc);
        int chatW = ChatComponent.getWidth(mc.options.chatWidth().get());

        if (mouseX >= offsetX && mouseX <= offsetX + chatW) {
            TemplateModClient.getSecondChat().scrollChat((int) verticalAmount);
            cir.setReturnValue(true);
        }
    }
}
