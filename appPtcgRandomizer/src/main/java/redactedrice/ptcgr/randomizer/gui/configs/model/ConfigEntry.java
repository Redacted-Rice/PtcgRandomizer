package redactedrice.ptcgr.randomizer.gui.configs.model;

import java.io.File;
import java.util.Objects;

/** One preset or config YAML row in the configs tab tables. */
public final class ConfigEntry {
    private final String displayName;
    private final String relativePath;
    private final String description;
    private final String sectionSummary;
    private final File file;

    public ConfigEntry(String displayName, String relativePath, String description, String sectionSummary,
            File file) {
        this.displayName = Objects.requireNonNull(displayName, "displayName");
        this.relativePath = relativePath == null ? "" : relativePath;
        this.description = description == null ? "" : description;
        this.sectionSummary = sectionSummary == null ? "" : sectionSummary;
        this.file = Objects.requireNonNull(file, "file");
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getRelativePath() {
        return relativePath;
    }

    public String getDescription() {
        return description;
    }

    public String getSectionSummary() {
        return sectionSummary;
    }

    public File getFile() {
        return file;
    }
}
