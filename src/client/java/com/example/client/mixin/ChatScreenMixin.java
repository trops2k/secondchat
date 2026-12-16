package com.example.client.mixin;

import com.example.client.TemplateModClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin {
    @Shadow
    private boolean handleComponentClicked(Style style, boolean isHover) {
        return false;
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void renderSecondChatOpen(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        TemplateModClient.renderSecondChatRight(graphics, Minecraft.getInstance().gui.getGuiTicks(), mouseX, mouseY, true);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void clickSecondChat(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        if (!TemplateModClient.CFG.enabled || event.button() != 0) return;

        Minecraft mc = Minecraft.getInstance();
        int offsetX = TemplateModClient.getComputedOffsetX(mc);
        int offsetY = TemplateModClient.getComputedOffsetY();
        int chatW = ChatComponent.getWidth(mc.options.chatWidth().get());

        if (event.x() >= offsetX && event.x() <= offsetX + chatW) {
            int localX = (int) (event.x() - offsetX);
            int localY = (int) (event.y() - offsetY);
            ActiveTextCollector.ClickableStyleFinder finder = new ActiveTextCollector.ClickableStyleFinder(mc.font, localX, localY);
            TemplateModClient.getSecondChat().captureClickableText(finder, mc.getWindow().getGuiScaledHeight(), mc.gui.getGuiTicks(), true);
            Style style = finder.result();
            if (style != null) {
                this.handleComponentClicked(style, true);
                cir.setReturnValue(true);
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
