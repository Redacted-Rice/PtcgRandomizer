package redactedrice.ptcgr.configs;

import java.util.Locale;

/** Preset vs config listing under metadata fileType */
public enum ConfigMetadataFileType {
    PRESET,
    CONFIG;

    public String toYamlValue() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static ConfigMetadataFileType fromYamlValue(Object value) {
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
}