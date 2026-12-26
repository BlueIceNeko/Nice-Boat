package top.blueicemiaow.niceboat;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import top.blueicemiaow.niceboat.api.Config;
import top.blueicemiaow.niceboat.tools.ConfigHelper;

public class NiceBoat implements ClientModInitializer {
    public static final Logger LOGGER = LogManager.getLogger();
    public static final String MODID = "nice_boat";
    public static final String PREFIX = "Nice Boat Refabricated: Config loaded";

    public static Config config = null;
    public static KeyMapping keyMapping = null;

    @Override
    public void onInitializeClient() {
        LOGGER.info("Initializing Nice Boat Refabricated...\nThe original project by derumin: https://gitee.com/derumin/nice_boat\nThis mod is open-sourced under GPLv3 while the unchanged code from the original project follows the MIT License.");
        ConfigHelper.read();
        if (FabricLoader.getInstance().isModLoaded("cloth-config2")) {
            LOGGER.info(PREFIX + ", customize using cloth config screen!");
            ConfigHelper.setupKeyBinding();
        } else {
            LOGGER.info(PREFIX + ": " + config);
        }
    }
}
