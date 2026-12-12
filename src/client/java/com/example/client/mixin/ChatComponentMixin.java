package com.example.client.mixin;

import com.example.client.TemplateModClient;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatComponent.class)
public class ChatComponentMixin {
    @Unique
    private static int followUpLines = 0;

    @Inject(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V", at = @At("HEAD"), cancellable = true)
    private void redirectToSecondChat(Component message, MessageSignature signature, GuiMessageTag tag, CallbackInfo ci) {
        if ((Object) this == TemplateModClient.getSecondChat()) return;

        String raw = message.getString();
        if (TemplateModClient.isSecondChatMessage(message)) {
            if (raw.startsWith("[HugoSMP]") && raw.contains("Teleportations-Anfrage")) {
                followUpLines = 2;
            }
            TemplateModClient.getSecondChat().addMessage(message, signature, tag);
            ci.cancel();
        } else if (followUpLines > 0) {
            followUpLines--;
            TemplateModClient.getSecondChat().addMessage(message, signature, tag);
            ci.cancel();
        }
    }
}
