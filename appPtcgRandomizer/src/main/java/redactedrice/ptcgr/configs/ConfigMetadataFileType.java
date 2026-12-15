package redactedrice.ptcgr.configs;

import java.util.Locale;

import redactedrice.randomizer.utils.IssueTracker;

/** Preset vs config listing under metadata fileType */
public enum ConfigMetadataFileType {
    PRESET,
    CONFIG;

    public String toYamlValue() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static ConfigMetadataFileType fromYamlValue(Object value, String sourceLabel) {
        if (value == null) {
            return CONFIG;
        }
        if (!(value instanceof String text)) {
            IssueTracker.addWarning(sourceLabel + ": \"" + ConfigMetadata.SECTION_KEY + "."
                    + ConfigMetadata.FILE_TYPE_KEY
                    + "\" must be \"preset\" or \"config\"; value was ignored.");
            return CONFIG;
        }
        String normalized = text.trim().toLowerCase(Locale.ROOT);
        if ("preset".equals(normalized)) {
            return PRESET;
        }
        if ("config".equals(normalized)) {
            return CONFIG;
        }
        IssueTracker.addWarning(sourceLabel + ": \"" + ConfigMetadata.SECTION_KEY + "."
                + ConfigMetadata.FILE_TYPE_KEY
                + "\" must be \"preset\" or \"config\"; value \"" + text + "\" was ignored.");
        return CONFIG;
    }
}
