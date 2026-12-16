package com.example.client.mixin;

import com.example.client.TemplateModClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix3x2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void renderSecondChatOpen(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        TemplateModClient.renderSecondChatRight(graphics, Minecraft.getInstance().gui.getGuiTicks(), mouseX, mouseY, true);
    }

    @Redirect(
        method = "mouseClicked",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/ChatComponent;captureClickableText(Lnet/minecraft/client/gui/ActiveTextCollector;IIZ)V"
        )
    )
    private void captureBothChatsOnClick(ChatComponent mainChat, ActiveTextCollector collector, int height, int tickCount, boolean focused) {
        mainChat.captureClickableText(collector, height, tickCount, focused);

        if (!TemplateModClient.CFG.enabled) return;

        Minecraft mc = Minecraft.getInstance();
        int offsetX = TemplateModClient.getComputedOffsetX(mc);
        int offsetY = TemplateModClient.getComputedOffsetY();

        ActiveTextCollector shiftedCollector = new ActiveTextCollector() {
            @Override
            public Parameters defaultParameters() {
                Parameters p = collector.defaultParameters();
                return p.withPose(new Matrix3x2f(p.pose()).translate((float) offsetX, (float) offsetY));
            }

            @Override
            public void defaultParameters(Parameters parameters) {
                collector.defaultParameters(parameters.withPose(new Matrix3x2f(parameters.pose()).translate((float) offsetX, (float) offsetY)));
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
                collector.accept(align, x + offsetX, y + offsetY, parameters.withPose(new Matrix3x2f(parameters.pose()).translate((float) offsetX, (float) offsetY)), text);
            }

            @Override
            public void acceptScrolling(Component text, int centerX, int minX, int maxX, int minY, int maxY, Parameters parameters) {
                collector.acceptScrolling(text, centerX + offsetX, minX + offsetX, maxX + offsetX, minY + offsetY, maxY + offsetY, parameters.withPose(new Matrix3x2f(parameters.pose()).translate((float) offsetX, (float) offsetY)));
            }
        };

        TemplateModClient.getSecondChat().captureClickableText(shiftedCollector, height, tickCount, focused);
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
