package me.mouren.better_loading_screen.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import me.mouren.better_loading_screen.BetterLoadingScreen;
import me.mouren.better_loading_screen.models.JsonConfig;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FMLPaths.CONFIGDIR.get().resolve("betterloadingscreen.json");

    private ConfigManager() {
    }

    public static void load() {
        JsonConfig loaded = null;
        try {
            if (Files.exists(CONFIG_PATH)) {
                loaded = GSON.fromJson(Files.readString(CONFIG_PATH), JsonConfig.class);
            }
        } catch (Exception e) {
            BetterLoadingScreen.LOGGER.warn("Failed to read {}, using defaults", CONFIG_PATH, e);
        }

        BetterLoadingScreen.config = loaded != null ? loaded : new JsonConfig();
        // Write the file back so new options appear after an update.
        save();
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(BetterLoadingScreen.config));
        } catch (IOException e) {
            BetterLoadingScreen.LOGGER.warn("Failed to save {}", CONFIG_PATH, e);
        }
    }
}
