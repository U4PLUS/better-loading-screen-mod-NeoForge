package me.mouren.better_loading_screen;

import me.mouren.better_loading_screen.gui.ConfigScreen;
import me.mouren.better_loading_screen.models.JsonConfig;
import me.mouren.better_loading_screen.utils.ConfigManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Forge port of Better Loading Screen (originally a Fabric mod by HuaMouRen).
 * Rendering lives in the mixins; shared drawing code is in
 * {@link me.mouren.better_loading_screen.gui.LoadingScreenRender}.
 */
@Mod(BetterLoadingScreen.MOD_ID)
public class BetterLoadingScreen {
    public static final String MOD_ID = "betterloadingscreen";

    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static JsonConfig config = new JsonConfig();

    public BetterLoadingScreen() {
        ConfigManager.load();
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::onCommonSetup);

        // Adds a "Config" button to the mod list (vanilla widgets, no Cloth Config needed).
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ModLoadingContext.get().registerExtensionPoint(
                    ConfigScreenHandler.ConfigScreenFactory.class,
                    () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> new ConfigScreen(parent)));
        }
    }

    private void onCommonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("Better loading screen initialized");
    }
}
