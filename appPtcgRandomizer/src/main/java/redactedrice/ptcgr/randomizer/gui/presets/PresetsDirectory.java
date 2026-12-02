package redactedrice.ptcgr.randomizer.gui.presets;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import redactedrice.ptcgr.configs.YamlIO;

/** Lists preset YAML files in the directory beside the application. */
public final class PresetsDirectory {
    private PresetsDirectory() {}

    public static List<PresetEntry> scan(File presetsDir) {
        if (presetsDir == null || !presetsDir.isDirectory()) {
            return List.of();
        }

        File[] children = presetsDir.listFiles();
        if (children == null) {
            return List.of();
        }

        List<PresetEntry> entries = new ArrayList<>();
        for (File child : children) {
            if (!child.isFile() || child.getName().startsWith(".")) {
                continue;
            }
            if (!hasYamlExtension(child.getName())) {
                continue;
            }
            entries.add(readEntry(child));
        }

        entries.sort(Comparator.comparing(PresetEntry::getDisplayName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(entry -> entry.getFile().getName(), String.CASE_INSENSITIVE_ORDER));
        return List.copyOf(entries);
    }

    private static PresetEntry readEntry(File presetFile) {
        String displayName = stripYamlExtension(presetFile.getName());
        String description = "";
        try {
            Map<String, Object> root = YamlIO.load(presetFile);
            if (root != null) {
                Object nameValue = root.get("name");
                if (nameValue instanceof String name && !name.isBlank()) {
                    displayName = name.trim();
                }
                Object descriptionValue = root.get("description");
                if (descriptionValue instanceof String text && !text.isBlank()) {
                    description = text.trim();
                }
            }
        } catch (IOException ignored) {
            // Fall back to the file name when the preset cannot be read.
        }
        return new PresetEntry(displayName, description, presetFile);
    }

    private static boolean hasYamlExtension(String fileName) {
        String lower = fileName.toLowerCase();
        return lower.endsWith(YamlIO.FILE_EXTENSION) || lower.endsWith(".yml");
    }

    private static String stripYamlExtension(String fileName) {
        String lower = fileName.toLowerCase();
        if (lower.endsWith(YamlIO.FILE_EXTENSION)) {
            return fileName.substring(0, fileName.length() - YamlIO.FILE_EXTENSION.length());
        }
        if (lower.endsWith(".yml")) {
            return fileName.substring(0, fileName.length() - 4);
        }
        return fileName;
    }
}