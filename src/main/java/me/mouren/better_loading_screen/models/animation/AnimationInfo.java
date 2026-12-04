package me.mouren.better_loading_screen.models.animation;

import net.minecraft.resources.ResourceLocation;

public record AnimationInfo(int width, int height, int frame, float frame_interval_scale, ResourceLocation resource) {
}
