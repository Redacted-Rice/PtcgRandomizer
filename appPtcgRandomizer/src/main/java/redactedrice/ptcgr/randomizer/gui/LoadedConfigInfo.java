package redactedrice.ptcgr.randomizer.gui;

import java.io.File;

import redactedrice.ptcgr.configs.Config;
import redactedrice.ptcgr.configs.ConfigMetadata;

/** Parsed config plus source file and display label for the GUI load flow. */
public final class LoadedConfigInfo {
    public File file;
    public Config config;
    // Separate from file name as we use the file name if there is no explicit name
    public String displayName;

    public LoadedConfigInfo(File file, Config config, String displayName) {
        this.file = file;
        this.config = config;
        this.displayName = displayName;
    }

    public static LoadedConfigInfo forLoad(File file, Config config, String listLabel) {
        return new LoadedConfigInfo(file, config, resolveDisplayName(file, config, listLabel));
    }

    public static String resolveDisplayName(File file, Config config, String listLabel) {
        if (listLabel != null && !listLabel.isBlank()) {
            return listLabel;
        }
        ConfigMetadata metadata = config.getMetadata();
        if (metadata.name != null && !metadata.name.isBlank()) {
            return metadata.name.trim();
        }
        String displayName = file.getName();
        int extensionStart = displayName.lastIndexOf('.');
        if (extensionStart > 0) {
            return displayName.substring(0, extensionStart);
        }
        return displayName;
    }
}
