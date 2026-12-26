package top.blueicemiaow.niceboat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import top.blueicemiaow.niceboat.api.Config;
import top.blueicemiaow.niceboat.tools.ConfigHelper;

public class NiceBoat implements ClientModInitializer {
    public static final Logger LOGGER = LogManager.getLogger();
    public static final String MODID = "nice_boat";
    public static final String PREFIX = "Nice Boat Refabricated: Config loaded";
    public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static Config config = null;
    public static final KeyMapping keyMapping = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.%s.config".formatted(NiceBoat.MODID),
            InputConstants.KEY_N,
            KeyMapping.Category.MISC
    ));;

    @Override
    public void onInitializeClient() {
        LOGGER.info("Initializing Nice Boat Refabricated...\nThe original project by derumin: https://gitee.com/derumin/nice_boat\nThis mod is open-sourced under GPLv3 while the unchanged code from the original project follows the MIT License.");
        ConfigHelper.read();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (NiceBoat.keyMapping.consumeClick()) {
                Minecraft.getInstance().gui.setScreen(ConfigHelper.getConfigScreen());
            }
        });
        LOGGER.info("%s, customize using cloth config screen!".formatted(PREFIX));
    }
}
