package redactedrice.ptcgr.configs;

import java.util.Locale;
import java.util.Map;

/** Whether a saved YAML is a named preset or a full randomization config. */
public enum ConfigFileKind {
    PRESET,
    CONFIG;

    public static final String YAML_KEY = "fileKind";

    public String toYamlValue() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static ConfigFileKind fromYamlValue(Object value) {
        if (!(value instanceof String text)) {
            return null;
        }
        String normalized = text.trim().toLowerCase(Locale.ROOT);
        if ("preset".equals(normalized)) {
            return PRESET;
        }
        if ("config".equals(normalized)) {
            return CONFIG;
        }
        return null;
    }

    public static ConfigFileKind readFromYamlRoot(Map<String, Object> root) {
        if (root == null) {
            return CONFIG;
        }
        ConfigFileKind parsed = fromYamlValue(root.get(YAML_KEY));
        return parsed != null ? parsed : CONFIG;
    }

    // Presets tab vs configs tab listing. Missing fileKind counts as config only.
    public static boolean matchesListFilter(Map<String, Object> root, ConfigFileKind expectedKind) {
        if (root == null) {
            return false;
        }
        if (!root.containsKey(YAML_KEY)) {
            return expectedKind == CONFIG;
        }
        ConfigFileKind kind = fromYamlValue(root.get(YAML_KEY));
        return kind != null && kind == expectedKind;
    }
}