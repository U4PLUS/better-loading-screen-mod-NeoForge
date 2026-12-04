package me.mouren.better_loading_screen.models;

import me.mouren.better_loading_screen.models.animation.AnimationType;

/**
 * JSON configuration, mirroring the upstream 1.4.x config file.
 * There is no in-game config screen (Cloth Config is intentionally not used on
 * this NeoForge backport); edit {@code config/betterloadingscreen.json} instead.
 */
public class JsonConfig {
    public boolean draw_minecraft_logo = false;
    public boolean draw_vanilla_chunks = false;
    public boolean i18n_loading_text = false;
    public int animation_frame_interval = 40;
    public AnimationType animation_type = AnimationType.ANIMATION;
}
