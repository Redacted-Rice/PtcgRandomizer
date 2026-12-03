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
    public ConfigMetadataFileType fileType;
    public boolean fileTypeSpecifiedButInvalid;

    public ConfigMetadata() {
    }

    public ConfigMetadata(String name, String description, ConfigMetadataFileType fileType) {
        this(name, description, fileType, false);
    }

    public ConfigMetadata(String name, String description, ConfigMetadataFileType fileType,
            boolean fileTypeSpecifiedButInvalid) {
        this.name = normalizeOptionalText(name);
        this.description = normalizeOptionalText(description);
        this.fileType = fileType;
        this.fileTypeSpecifiedButInvalid = fileTypeSpecifiedButInvalid;
    }

    public static ConfigMetadata empty() {
        return new ConfigMetadata(null, null, null);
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
        Object rawFileType = section.get(FILE_TYPE_KEY);
        ConfigMetadataFileType fileType = ConfigMetadataFileType.fromYamlValue(rawFileType);
        boolean fileTypeSpecifiedButInvalid = rawFileType != null && fileType == null;
        return new ConfigMetadata(name, description, fileType, fileTypeSpecifiedButInvalid);
    }

    // Presets tab vs configs tab. Missing fileType counts as config
    public boolean matchesTableFilter(ConfigMetadataFileType expected) {
        if (fileTypeSpecifiedButInvalid) {
            return false;
        }
        if (fileType != null) {
            return fileType == expected;
        }
        return expected == ConfigMetadataFileType.CONFIG;
    }

    public boolean hasYamlSection() {
        return name != null || description != null || fileType != null;
    }

    public Map<String, Object> toYamlSection() {
        Map<String, Object> section = new LinkedHashMap<>();
        if (name != null) {
            section.put(NAME_KEY, name);
        }
        if (description != null) {
            section.put(DESCRIPTION_KEY, description);
        }
        if (fileType != null) {
            section.put(FILE_TYPE_KEY, fileType.toYamlValue());
        }
        return section;
    }

    public ConfigMetadata withFileType(ConfigMetadataFileType overlayFileType) {
        if (overlayFileType == fileType && !fileTypeSpecifiedButInvalid) {
            return this;
        }
        return new ConfigMetadata(name, description, overlayFileType, false);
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