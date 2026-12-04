package me.mouren.better_loading_screen.mixin;

import me.mouren.better_loading_screen.gui.LoadingScreenRender;
import me.mouren.better_loading_screen.models.ScreenSize;
import me.mouren.better_loading_screen.models.animation.AnimationInfo;
import me.mouren.better_loading_screen.models.animation.Animations;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在“保存世界中...”界面也显示加载动画（上游 1.4.3 功能）。
 */
@Mixin(Screen.class)
public abstract class ScreenMixin {

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void bls$renderSavingScreen(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        Screen screen = (Screen) (Object) this;
        if (!(screen instanceof GenericMessageScreen generic)) return;
        if (!generic.getTitle().equals(Component.translatable("menu.savingLevel"))) return;

        generic.renderBackground(graphics, mouseX, mouseY, partialTick);

        ScreenSize screenSize = new ScreenSize(screen.width, screen.height);
        AnimationInfo animation = Animations.ANIMATION;
        float scale = 5.0F;

        int animationX = screen.width / 2 - animation.width() * 5 / 2;
        int animationY = screen.height / 2 - animation.height() * 5 / 2;

        LoadingScreenRender.renderAnimation(graphics, screenSize, animation, animationX, animationY, scale);

        Component savingText = Component.literal("\u00a7l").append(Component.translatable("menu.savingLevel"));
        Font font = Minecraft.getInstance().font;

        LoadingScreenRender.renderText(
                graphics,
                screenSize,
                font,
                savingText,
                1.0F,
                screen.width / 2 - font.width(savingText) / 2,
                screen.height / 2 + animation.height() / 2 + 30
        );

        ci.cancel();
    }
}
