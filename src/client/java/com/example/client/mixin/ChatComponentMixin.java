package com.example.client.mixin;

import com.example.client.TemplateModClient;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatComponent.class)
public class ChatComponentMixin {
    @Inject(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V", at = @At("HEAD"), cancellable = true)
    private void redirectToSecondChat(Component message, MessageSignature signature, GuiMessageTag tag, CallbackInfo ci) {
        if ((Object) this == TemplateModClient.getSecondChat()) return;

        TemplateModClient.FilterRule rule = TemplateModClient.findMatchingRule(message);
        if (rule != null) {
            TemplateModClient.getSecondChat().addMessage(message, signature, tag);
            if (rule.hideInMain) {
                ci.cancel();
            }
        }
    }

    @Inject(method = "captureClickableText", at = @At("TAIL"))
    private void captureSecondChatClicks(ActiveTextCollector collector, int height, int tickCount, boolean focused, CallbackInfo ci) {
        if ((Object) this == TemplateModClient.getSecondChat() || !TemplateModClient.CFG.enabled) return;

        Minecraft mc = Minecraft.getInstance();
        int offsetX = TemplateModClient.getComputedOffsetX(mc);
        int offsetY = TemplateModClient.getComputedOffsetY();

        ActiveTextCollector shiftedCollector = new ActiveTextCollector() {
            @Override
            public Parameters defaultParameters() {
                return collector.defaultParameters();
            }

            @Override
            public void defaultParameters(Parameters parameters) {
                collector.defaultParameters(parameters);
            }

            @Override
            public void accept(TextAlignment align, int x, int y, Component text) {
                collector.accept(align, x + offsetX, y + offsetY, text);
            }

            @Override
            public void accept(TextAlignment align, int x, int y, FormattedCharSequence text) {
                collector.accept(align, x + offsetX, y + offsetY, text);
            }

            @Override
            public void accept(TextAlignment align, int x, int y, Parameters parameters, FormattedCharSequence text) {
                collector.accept(align, x + offsetX, y + offsetY, parameters, text);
            }

            @Override
            public void acceptScrolling(Component text, int centerX, int minX, int maxX, int minY, int maxY, Parameters parameters) {
                collector.acceptScrolling(text, centerX + offsetX, minX + offsetX, maxX + offsetX, minY + offsetY, maxY + offsetY, parameters);
            }
        };

        TemplateModClient.getSecondChat().captureClickableText(shiftedCollector, height, tickCount, focused);
    }
}
