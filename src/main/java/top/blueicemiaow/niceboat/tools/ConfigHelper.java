package top.blueicemiaow.niceboat.tools;

import com.google.gson.JsonSyntaxException;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import top.blueicemiaow.niceboat.NiceBoat;
import top.blueicemiaow.niceboat.api.Config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ConfigHelper {
    public static final String READ_ERROR = "Unable to read config file!";
    public static final String PARSE_ERROR = "Unable to parse config file!";
    public static final String CREATE_ERROR = "Unable to create config file!";
    public static final String WRITE_ERROR = "Unable to write config file!";

    public static final Path DIR = Paths.get("config");
    public static final Path FILE = DIR.resolve(NiceBoat.MODID + ".json");

    public static final String title = "title.%s.config".formatted(NiceBoat.MODID);
    public static final String behaviors = "category.%s.behaviors".formatted(NiceBoat.MODID);
    public static final String parameters = "category.%s.parameters".formatted(NiceBoat.MODID);
    public static final String enable = "option.%s.%s".formatted(NiceBoat.MODID, Config.enable);
    public static final String unbind = "option.%s.%s".formatted(NiceBoat.MODID, Config.unbind);
    public static final String speed_coefficient = "option.%s.%s".formatted(NiceBoat.MODID, Config.speed_coefficient);
    public static final String step_length = "option.%s.%s".formatted(NiceBoat.MODID, Config.step_length);
    public static final String yaw_max = "option.%s.%s".formatted(NiceBoat.MODID, Config.yaw_max);

    public static Screen getConfigScreen() {
        return getConfigScreen(null);
    }

    public static Screen getConfigScreen(Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.translatable(title))
                .setSavingRunnable(ConfigHelper::write);
        ConfigEntryBuilder entryBuilder = builder.entryBuilder();
        builder.getOrCreateCategory(Component.translatable(behaviors))
                .addEntry(entryBuilder.startBooleanToggle(Component.translatable(enable), getBehavior(Config.enable))
                        .setDefaultValue(Config.defaultConfig.getBehavior(Config.enable))
                        .setSaveConsumer(newValue -> setBehavior(Config.enable, newValue))
                        .build())
                .addEntry(entryBuilder.startBooleanToggle(Component.translatable(unbind), getBehavior(Config.unbind))
                        .setDefaultValue(Config.defaultConfig.getBehavior(Config.unbind))
                        .setSaveConsumer(newValue -> setBehavior(Config.unbind, newValue))
                        .build());
        builder.getOrCreateCategory(Component.translatable(parameters))
                .addEntry(entryBuilder.startDoubleField(Component.translatable(speed_coefficient), getParameter(Config.speed_coefficient))
                        .setDefaultValue(Config.defaultConfig.getParameter(Config.speed_coefficient))
                        .setSaveConsumer(newValue -> setParameter(Config.speed_coefficient, newValue))
                        .build())
                .addEntry(entryBuilder.startDoubleField(Component.translatable(step_length), getParameter(Config.step_length))
                        .setDefaultValue(Config.defaultConfig.getParameter(Config.step_length))
                        .setSaveConsumer(newValue -> setParameter(Config.step_length, newValue))
                        .build())
                .addEntry(entryBuilder.startDoubleField(Component.translatable(yaw_max), getParameter(Config.yaw_max))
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

    public static Config read() {
        Config config;
        try {
            config = NiceBoat.GSON.fromJson(Files.readString(FILE), Config.class);
        } catch (IOException e) {
            NiceBoat.LOGGER.error(READ_ERROR);
            e.printStackTrace();
            config = new Config(Config.defaultConfig);
        } catch (JsonSyntaxException e) {
            NiceBoat.LOGGER.error(PARSE_ERROR);
            e.printStackTrace();
            config = new Config(Config.defaultConfig);
        }
        return NiceBoat.config = config;
    }

    public static void write() {
        try {
            Files.createDirectories(DIR);
        } catch (IOException e) {
            NiceBoat.LOGGER.error(CREATE_ERROR);
            e.printStackTrace();
            return;
        }
        if (!Files.exists(FILE)) {
            try {
                Files.createFile(FILE);
            } catch (IOException e) {
                NiceBoat.LOGGER.error(CREATE_ERROR);
                e.printStackTrace();
                return;
            }
        }
        try {
            Files.writeString(FILE, NiceBoat.GSON.toJson(NiceBoat.config));
        } catch (IOException e) {
            NiceBoat.LOGGER.error(WRITE_ERROR);
            e.printStackTrace();
        }
    }
}
