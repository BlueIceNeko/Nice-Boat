package top.blueicemiaow.niceboat.tools;

import com.google.gson.Gson;
import com.mojang.blaze3d.platform.InputConstants;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import top.blueicemiaow.niceboat.NiceBoat;
import top.blueicemiaow.niceboat.api.Config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ConfigHelper {
    public static final String CREATE_FATAL = "Unable to create config file!";
    public static final String READ_FATAL = "Unable to read config file!";
    public static final String WRITE_FATAL = "Unable to write config file!";

    public static void setupKeyBinding() {
        NiceBoat.keyMapping = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key." + NiceBoat.MODID + ".config",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_N,
                KeyMapping.CATEGORY_MISC
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (NiceBoat.keyMapping.consumeClick()) {
                Minecraft.getInstance().setScreen(ConfigHelper.getConfigScreen());
            }
        });
    }

    public static Screen getConfigScreen() {
        return getConfigScreen(null);
    }

    public static Screen getConfigScreen(Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.translatable("title." + NiceBoat.MODID + ".config"))
                .setSavingRunnable(ConfigHelper::write);
        ConfigEntryBuilder entryBuilder = builder.entryBuilder();
        builder.getOrCreateCategory(Component.translatable("category." + NiceBoat.MODID + ".behaviors"))
                .addEntry(entryBuilder.startBooleanToggle(Component.translatable("option." + NiceBoat.MODID + "." + Config.enable), getBehavior(Config.enable))
                        .setDefaultValue(Config.defaultConfig.getBehavior(Config.enable))
                        .setSaveConsumer(newValue -> setBehavior(Config.enable, newValue))
                        .build())
                .addEntry(entryBuilder.startBooleanToggle(Component.translatable("option." + NiceBoat.MODID + "." + Config.unbind), getBehavior(Config.unbind))
                        .setDefaultValue(Config.defaultConfig.getBehavior(Config.unbind))
                        .setSaveConsumer(newValue -> setBehavior(Config.unbind, newValue))
                        .build());
        builder.getOrCreateCategory(Component.translatable("category." + NiceBoat.MODID + ".parameters"))
                .addEntry(entryBuilder.startDoubleField(Component.translatable("option." + NiceBoat.MODID + "." + Config.speed_coefficient), getParameter(Config.speed_coefficient))
                        .setDefaultValue(Config.defaultConfig.getParameter(Config.speed_coefficient))
                        .setSaveConsumer(newValue -> setParameter(Config.speed_coefficient, newValue))
                        .build())
                .addEntry(entryBuilder.startDoubleField(Component.translatable("option." + NiceBoat.MODID + "." + Config.step_length), getParameter(Config.step_length))
                        .setDefaultValue(Config.defaultConfig.getParameter(Config.step_length))
                        .setSaveConsumer(newValue -> setParameter(Config.step_length, newValue))
                        .build())
                .addEntry(entryBuilder.startDoubleField(Component.translatable("option." + NiceBoat.MODID + "." + Config.yaw_max), getParameter(Config.yaw_max))
                        .setDefaultValue(Config.defaultConfig.getParameter(Config.yaw_max))
                        .setSaveConsumer(newValue -> setParameter(Config.yaw_max, newValue))
                        .build());
        return builder.build();
    }

    public static boolean getBehavior(String behavior) {
        return NiceBoat.config.getBehavior(behavior);
    }

    public static void setBehavior(String behavior, boolean enabled) {
        NiceBoat.config.setBehavior(behavior, enabled);
    }

    public static double getParameter(String parameter) {
        return NiceBoat.config.getParameter(parameter);
    }

    public static void setParameter(String parameter, double value) {
        NiceBoat.config.setParameter(parameter, value);
    }

    public static void read() {
        Path path = Paths.get("config");
        if (!Files.exists(path)) {
            try {
                Files.createDirectory(path);
            } catch (IOException e) {
                NiceBoat.LOGGER.fatal(CREATE_FATAL);
                e.printStackTrace();
                throw new RuntimeException(CREATE_FATAL);
            }
        }
        Path file = Paths.get("config/" + NiceBoat.MODID + ".json");
        Gson gson = new Gson();
        String json;
        if (Files.exists(file)) {
            try {
                json = Files.readString(file);
            } catch (IOException e) {
                NiceBoat.LOGGER.fatal(READ_FATAL);
                e.printStackTrace();
                throw new RuntimeException(READ_FATAL);
            }
            NiceBoat.config = gson.fromJson(json, Config.class);
        } else {
            try {
                Files.createFile(file);
            } catch (IOException e) {
                NiceBoat.LOGGER.fatal(CREATE_FATAL);
                e.printStackTrace();
                throw new RuntimeException(CREATE_FATAL);
            }
            NiceBoat.config = Config.defaultConfig;
            json = gson.toJson(Config.defaultConfig);
            try {
                Files.writeString(file, json);
            } catch (IOException e) {
                NiceBoat.LOGGER.fatal(WRITE_FATAL);
                e.printStackTrace();
                throw new RuntimeException(WRITE_FATAL);
            }
        }
    }

    public static void write() {
        Path path = Paths.get("config");
        if (!Files.exists(path)) {
            try {
                Files.createDirectory(path);
            } catch (IOException e) {
                NiceBoat.LOGGER.fatal(CREATE_FATAL);
                e.printStackTrace();
                throw new RuntimeException(CREATE_FATAL);
            }
        }
        Path file = Paths.get("config/" + NiceBoat.MODID + ".json");
        if (!Files.exists(file)) {
            try {
                Files.createFile(file);
            } catch (IOException e) {
                NiceBoat.LOGGER.fatal(CREATE_FATAL);
                e.printStackTrace();
                throw new RuntimeException(CREATE_FATAL);
            }
        }
        Gson gson = new Gson();
        String json = gson.toJson(NiceBoat.config);
        try {
            Files.writeString(file, json);
        } catch (IOException e) {
            NiceBoat.LOGGER.fatal(WRITE_FATAL);
            e.printStackTrace();
            throw new RuntimeException(WRITE_FATAL);
        }
    }
}
