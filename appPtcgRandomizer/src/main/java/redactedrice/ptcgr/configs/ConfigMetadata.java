package redactedrice.ptcgr.configs;

import java.util.LinkedHashMap;
import java.util.Map;

import redactedrice.randomizer.utils.IssueTracker;

/** Display and listing fields under the metadata YAML section. */
public final class ConfigMetadata {
    public static final String SECTION_KEY = "metadata";
    public static final String NAME_KEY = "name";
    public static final String DESCRIPTION_KEY = "description";
    public static final String FILE_TYPE_KEY = "fileType";

    public String name;
    public String description;
    public ConfigMetadataFileType fileType = ConfigMetadataFileType.CONFIG;

    public ConfigMetadata() {
    }

    public ConfigMetadata(String name, String description, ConfigMetadataFileType fileType) {
        this.name = normalizeOptionalText(name);
        this.description = normalizeOptionalText(description);
        if (fileType != null) {
            this.fileType = fileType;
        }
    }

    public static ConfigMetadata empty() {
        return new ConfigMetadata();
    }

    public static ConfigMetadata readFromYamlRoot(Map<String, Object> root, String sourceLabel) {
        if (root == null) {
            return empty();
        }
        Object metadata = root.get(SECTION_KEY);
        if (!(metadata instanceof Map<?, ?> section)) {
            return empty();
        }
        String name = parseOptionalText(section.get(NAME_KEY), sourceLabel, SECTION_KEY + "." + NAME_KEY);
        String description = parseOptionalText(section.get(DESCRIPTION_KEY), sourceLabel,
                SECTION_KEY + "." + DESCRIPTION_KEY);
        ConfigMetadataFileType fileType = ConfigMetadataFileType.fromYamlValue(section.get(FILE_TYPE_KEY),
                sourceLabel);
        return new ConfigMetadata(name, description, fileType);
    }

    public Map<String, Object> toYamlSection() {
        Map<String, Object> section = new LinkedHashMap<>();
        if (name != null) {
            section.put(NAME_KEY, name);
        }
        if (description != null) {
            section.put(DESCRIPTION_KEY, description);
        }
        section.put(FILE_TYPE_KEY, fileType.toYamlValue());
        return section;
    }

    private static String parseOptionalText(Object value, String sourceLabel, String fieldKey) {
        if (value == null) {
            return null;
        }
        if (value instanceof String text) {
            return normalizeOptionalText(text);
        }
        if (value instanceof Number number) {
            return String.valueOf(number);
        }
        IssueTracker.addWarning(
                sourceLabel + ": \"" + fieldKey + "\" must be a string; value was ignored.");
        return null;
    }

    private static String normalizeOptionalText(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
