package top.blueicemiaow.niceboat.api;

import java.util.HashMap;
import java.util.Map;

public class Config {
    public Config(
            HashMap<String, Boolean> behaviors,
            HashMap<String, Double> parameters
    ) {
        this.behaviors = behaviors;
        this.parameters = parameters;
    }

    public static final String enable = "enable";
    public static final String unbind = "unbind";
    public static final String speed_coefficient = "speed_coefficient";
    public static final String step_length = "step_length";
    public static final String yaw_max = "yaw_max";

    public static final Config defaultConfig = new Config(
            new HashMap<>(Map.ofEntries(
                    Map.entry(enable, true),
                    Map.entry(unbind, true)
            )),
            new HashMap<>(Map.ofEntries(
                    Map.entry(speed_coefficient, 0.1D),
                    Map.entry(step_length, 0.01D),
                    Map.entry(yaw_max, 45D)
            ))
    );

    public HashMap<String, Boolean> behaviors;

    public boolean getBehavior(String behavior) {
        if (this.behaviors.containsKey(behavior)) {
            return this.behaviors.get(behavior);
        }
        if (defaultConfig.behaviors.containsKey(behavior)) {
            return defaultConfig.behaviors.get(behavior);
        }
        return true;
    }

    public void setBehavior(String behavior, boolean enabled) {
        this.behaviors.put(behavior, enabled);
    }

    public HashMap<String, Double> parameters;

    public double getParameter(String parameter) {
        if (this.parameters.containsKey(parameter)) {
            return this.parameters.get(parameter);
        }
        if (defaultConfig.parameters.containsKey(parameter)) {
            return defaultConfig.parameters.get(parameter);
        }
        return 0D;
    }

    public void setParameter(String parameter, double value) {
        this.parameters.put(parameter, value);
    }
}
