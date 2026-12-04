package me.mouren.better_loading_screen.mixin;

import me.mouren.better_loading_screen.BetterLoadingScreen;
import me.mouren.better_loading_screen.gui.LoadingScreenRender;
import me.mouren.better_loading_screen.models.ScreenSize;
import me.mouren.better_loading_screen.models.animation.AnimationInfo;
import me.mouren.better_loading_screen.models.animation.AnimationType;
import me.mouren.better_loading_screen.models.animation.Animations;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.progress.StoringChunkProgressListener;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelLoadingScreen.class)
public class LevelLoadingScreenMixin extends Screen {

    // 1.21.6不支持
    /*@Shadow
    private LevelLoadTracker loadTracker;
    @Shadow
    private float smoothedProgress;*/
    @Final
    @Shadow
    private StoringChunkProgressListener progressListener;

    /**
     * 1.21.1 没有原版平滑进度，这里自行做时间无关的插值。
     */
    private float bls$smoothedProgress = 0.0F;
    private long bls$lastFrameTime = 0L;

    protected LevelLoadingScreenMixin(Component title) {
        super(title);
    }


    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screens/LevelLoadingScreen;renderChunks(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/server/level/progress/StoringChunkProgressListener;IIII)V"
            )
    )
    private void cancelRenderChunks(
            GuiGraphics guiGraphics,
            StoringChunkProgressListener listener,
            int i,
            int j,
            int k,
            int l
    ) {
        //什么都不做，取消原版矩阵进度
    }

    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;drawCenteredString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)V"
            )
    )
    private void cancelDrawString(
            GuiGraphics guiGraphics,
            net.minecraft.client.gui.Font font,
            Component component,
            int x,
            int y,
            int color
    ) {
        //什么都不做，取消原版信息显示
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void onRender(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        // 拦截原版渲染
        //ci.cancel(); 1.21.5cancel后不渲染全景图

        // 平滑进度（1.21.1 没有 smoothedProgress 字段）
        float targetProgress = Mth.clamp(this.progressListener.getProgress() / 100.0F, 0.0F, 1.0F);
        long now = System.currentTimeMillis();
        if (this.bls$lastFrameTime == 0L) {
            this.bls$smoothedProgress = targetProgress;
        } else {
            float deltaSeconds = Math.min((now - this.bls$lastFrameTime) / 1000.0F, 0.1F);
            this.bls$smoothedProgress += (targetProgress - this.bls$smoothedProgress) * Math.min(1.0F, deltaSeconds * 10.0F);
        }
        this.bls$lastFrameTime = now;

        ScreenSize screenSize = new ScreenSize(this.width, this.height);
        float progress = this.bls$smoothedProgress;
        boolean hasProgress = progress > 0.0F;

        // 基础布局
        final int barHeight = 4;
        final float textScale = 3.0F;
        int bottom = this.height;
        int top = bottom - barHeight;

        AnimationInfo animation = this.getAnimation();

        int scaledTextHeight = (int) (9 * textScale);
        int textY = top - scaledTextHeight - 5;

        int scaledAnimationWidth = (int) (animation.width() * textScale);
        int animationX = this.width - scaledAnimationWidth - 6;

        // 渐变背景（1.4.2 起位于屏幕下方 2/3）
        LoadingScreenRender.renderBackground(guiGraphics, screenSize, this.height * 2 / 3);

        // LOADING 文本
        Component loadingText = BetterLoadingScreen.config.i18n_loading_text
                ? Component.translatable("string.betterloadingscreen.loading")
                : LoadingScreenRender.DEFAULT_LOADING_TEXT;
        LoadingScreenRender.renderText(guiGraphics, screenSize, this.font, loadingText, textScale, 6, textY);

        // 右下角动画
        LoadingScreenRender.renderAnimation(guiGraphics, screenSize, animation, animationX, textY, textScale);

        // 进度条 & 百分比
        if (hasProgress) {
            LoadingScreenRender.renderProgressBar(guiGraphics, screenSize, progress, top);
            LoadingScreenRender.renderPercentText(guiGraphics, screenSize, progress, this.font, animationX, textY);
        }

        // Minecraft logo
        if (BetterLoadingScreen.config.draw_minecraft_logo) {
            LoadingScreenRender.renderMinecraftLogo(guiGraphics, screenSize);
        }

        // 原版区块加载动画（LOADING 文本上方）
        if (BetterLoadingScreen.config.draw_vanilla_chunks) {
            this.renderVanillaAnimation(guiGraphics, textY);
        }
    }

    /**
     * 获取当前配置选择的动画。
     */
    private AnimationInfo getAnimation() {
        AnimationType type = BetterLoadingScreen.config.animation_type;
        return type == AnimationType.SPIN ? Animations.SPIN : Animations.ANIMATION;
    }

    /**
     * 绘制原版区块加载动画，位置与上游 1.4.3 一致。
     */
    private void renderVanillaAnimation(GuiGraphics graphics, int textY) {
        int size = 2;
        int margin = 0;

        int diameter = this.progressListener.getFullDiameter();
        int totalWidth = diameter * (size + margin) - margin;

        int xCenter = 6 + totalWidth / 2;
        int yCenter = textY - totalWidth / 2 - 5;

        LevelLoadingScreen.renderChunks(graphics, this.progressListener, xCenter, yCenter, size, margin);
    }
}
