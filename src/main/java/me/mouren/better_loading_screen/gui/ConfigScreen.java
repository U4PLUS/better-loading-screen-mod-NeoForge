package me.mouren.better_loading_screen.gui;

import me.mouren.better_loading_screen.BetterLoadingScreen;
import me.mouren.better_loading_screen.models.animation.AnimationType;
import me.mouren.better_loading_screen.utils.ConfigManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * Vanilla-widget config screen, so the mod can be configured without
 * Cloth Config / Mod Menu. Opened from the mod list's "Config" button.
 */
public class ConfigScreen extends Screen {
	private static final int ROW_HEIGHT = 26;
	private static final int MAX_INTERVAL = 200;

	private final Screen parent;

	public ConfigScreen(@Nullable Screen parent) {
		super(Component.translatable("config.betterloadingscreen.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int labelX = this.width / 2 - 155;
		int controlX = labelX + 170;
		int y = 46;

		this.addRenderableWidget(Button.builder(onOff(BetterLoadingScreen.config.draw_minecraft_logo), button -> {
			BetterLoadingScreen.config.draw_minecraft_logo = !BetterLoadingScreen.config.draw_minecraft_logo;
			button.setMessage(onOff(BetterLoadingScreen.config.draw_minecraft_logo));
			ConfigManager.save();
		}).bounds(controlX, y, 120, 20).build());
		y += ROW_HEIGHT;

		this.addRenderableWidget(Button.builder(onOff(BetterLoadingScreen.config.draw_vanilla_chunks), button -> {
			BetterLoadingScreen.config.draw_vanilla_chunks = !BetterLoadingScreen.config.draw_vanilla_chunks;
			button.setMessage(onOff(BetterLoadingScreen.config.draw_vanilla_chunks));
			ConfigManager.save();
		}).bounds(controlX, y, 120, 20).build());
		y += ROW_HEIGHT;

		this.addRenderableWidget(Button.builder(onOff(BetterLoadingScreen.config.i18n_loading_text), button -> {
			BetterLoadingScreen.config.i18n_loading_text = !BetterLoadingScreen.config.i18n_loading_text;
			button.setMessage(onOff(BetterLoadingScreen.config.i18n_loading_text));
			ConfigManager.save();
		}).bounds(controlX, y, 120, 20).build());
		y += ROW_HEIGHT;

		this.addRenderableWidget(new IntervalSlider(controlX, y, 120, 20, BetterLoadingScreen.config.animation_frame_interval));
		y += ROW_HEIGHT;

		this.addRenderableWidget(Button.builder(Component.literal(BetterLoadingScreen.config.animation_type.name()), button -> {
			BetterLoadingScreen.config.animation_type = BetterLoadingScreen.config.animation_type == AnimationType.ANIMATION
					? AnimationType.SPIN : AnimationType.ANIMATION;
			button.setMessage(Component.literal(BetterLoadingScreen.config.animation_type.name()));
			ConfigManager.save();
		}).bounds(controlX, y, 120, 20).build());

		this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> this.onClose())
				.bounds(this.width / 2 - 50, this.height - 40, 100, 20).build());
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		this.renderBackground(graphics);
		graphics.drawCenteredString(this.font, this.title.getString(), this.width / 2, 20, 0xFFFFFF);

		int labelX = this.width / 2 - 155;
		int y = 46;
		drawRow(graphics, "config.betterloadingscreen.short.draw_minecraft_logo", labelX, y);
		y += ROW_HEIGHT;
		drawRow(graphics, "config.betterloadingscreen.short.draw_vanilla_chunks", labelX, y);
		y += ROW_HEIGHT;
		drawRow(graphics, "config.betterloadingscreen.short.i18n_loading_text", labelX, y);
		y += ROW_HEIGHT;
		drawRow(graphics, "config.betterloadingscreen.short.animation_frame_interval", labelX, y);
		y += ROW_HEIGHT;
		drawRow(graphics, "config.betterloadingscreen.short.animation_type", labelX, y);

		super.render(graphics, mouseX, mouseY, partialTick);

		graphics.drawCenteredString(this.font, Component.translatable("config.betterloadingscreen.file_hint").getString(),
				this.width / 2, this.height - 56, 0x808080);
	}

	private void drawRow(GuiGraphics graphics, String translationKey, int x, int y) {
		graphics.drawString(this.font, Component.translatable(translationKey).getString(), x, y + 6, 0xFFFFFF);
	}

	private static Component onOff(boolean value) {
		return Component.translatable(value ? "options.on" : "options.off");
	}

	@Override
	public void onClose() {
		ConfigManager.save();
		Minecraft.getInstance().setScreen(this.parent);
	}

	private static class IntervalSlider extends AbstractSliderButton {
		IntervalSlider(int x, int y, int width, int height, int value) {
			super(x, y, width, height, Component.empty(), (value - 1) / (double) (MAX_INTERVAL - 1));
			this.updateMessage();
		}

		private int interval() {
			return (int) Math.round(1 + this.value * (MAX_INTERVAL - 1));
		}

		@Override
		protected void updateMessage() {
			this.setMessage(Component.literal(String.valueOf(this.interval())));
		}

		@Override
		protected void applyValue() {
			BetterLoadingScreen.config.animation_frame_interval = this.interval();
		}
	}
}
