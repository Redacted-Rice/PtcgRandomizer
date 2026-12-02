package redactedrice.ptcgr.randomizer.gui.presets;

import java.io.File;
import java.util.Objects;

/** One preset file discovered in the app presets directory. */
public final class PresetEntry {
    private final String displayName;
    private final File file;

    public PresetEntry(String displayName, File file) {
        this.displayName = Objects.requireNonNull(displayName, "displayName");
        this.file = Objects.requireNonNull(file, "file");
    }

    public String getDisplayName() {
        return displayName;
    }

    public File getFile() {
        return file;
    }
}