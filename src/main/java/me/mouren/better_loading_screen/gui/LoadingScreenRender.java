package me.mouren.better_loading_screen.gui;

import me.mouren.better_loading_screen.BetterLoadingScreen;
import me.mouren.better_loading_screen.models.ScreenSize;
import me.mouren.better_loading_screen.models.animation.AnimationInfo;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.Locale;

/**
 * Shared drawing helpers for the loading screen, matching the upstream 1.4.x
 * renderer (1.21.1 API flavour).
 */
public final class LoadingScreenRender {
    public static final int PROGRESS_BAR_COLOR = 0xFF00FF00;
    public static final Component DEFAULT_LOADING_TEXT = Component.literal("\u00a7lLOADING...");

    private LoadingScreenRender() {
    }

    /**
     * 绘制渐变背景
     *
     * @param height 背景的高度，从底部算起
     */
    public static void renderBackground(GuiGraphics graphics, ScreenSize size, int height) {
        graphics.fillGradient(
                0,
                size.height - height,
                size.width,
                size.height,
                0x00000000,
                0x80000000
        );
    }

    /**
     * 绘制进度条
     *
     * @param progress 进度(0~1)
     */
    public static void renderProgressBar(GuiGraphics graphics, ScreenSize size, float progress, int top) {
        int progressBarRight = Mth.clamp((int) (progress * size.width), 0, size.width);

        if (progressBarRight <= 0) return;

        graphics.fill(0, top, progressBarRight, size.height, PROGRESS_BAR_COLOR);
    }

    /**
     * 绘制加载动画。
     */
    public static void renderAnimation(GuiGraphics graphics, ScreenSize size, AnimationInfo animation, int x, int y, float scale) {
        int frameTime = Math.max(1, (int) (BetterLoadingScreen.config.animation_frame_interval * animation.frame_interval_scale()));
        int currentFrame = (int) ((System.currentTimeMillis() / frameTime) % animation.frame());

        int textureV = currentFrame * animation.height();
        int textureHeight = animation.height() * animation.frame();

        graphics.pose().pushPose();
        graphics.pose().translate((float) x, (float) y, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.blit(
                animation.resource(),
                0, 0,
                0,
                textureV,
                animation.width(),
                animation.height(),
                animation.width(),
                textureHeight
        );
        graphics.pose().popPose();
    }

    /**
     * 绘制文本（可缩放）。
     */
    public static void renderText(GuiGraphics graphics, ScreenSize size, Font font, Component text, float scale, int x, int y) {
        graphics.pose().pushPose();
        graphics.pose().translate((float) x, (float) y, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.drawString(font, text, 0, 0, 0xFFFFFFFF, true);
        graphics.pose().popPose();
    }

    /**
     * 绘制百分比（保留两位小数）。
     */
    public static void renderPercentText(GuiGraphics graphics, ScreenSize size, float progress, Font font, int x, int y) {
        String percentText = String.format(Locale.ROOT, "%.2f%%", progress * 100.0F);

        int textWidth = font.width(percentText);
        int percentX = x - textWidth - 6;
        int percentY = y + 18;

        graphics.drawString(font, percentText, percentX, percentY, 0xFFFFFFFF, true);
    }

    /**
     * 绘制 Minecraft Logo（位于屏幕上方）。
     */
    public static void renderMinecraftLogo(GuiGraphics graphics, ScreenSize size) {
        int logoWidth = 256;
        int logoHeight = 44;

        int logoX = (size.width - logoWidth) / 2;
        int logoY = 25;

        // 1.21.1 的 title/minecraft.png 是 1024x256 的高分辨率素材，
        // 但按 256x64 的逻辑尺寸采样（与 LogoRenderer 一致）。
        graphics.blit(
                ResourceLocation.withDefaultNamespace("textures/gui/title/minecraft.png"),
                logoX, logoY,
                0.0F, 0.0F,
                logoWidth, logoHeight,
                256, 64
        );
    }
}
