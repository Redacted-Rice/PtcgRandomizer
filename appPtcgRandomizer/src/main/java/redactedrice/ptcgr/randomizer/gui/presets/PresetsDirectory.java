package redactedrice.ptcgr.randomizer.gui.presets;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import redactedrice.ptcgr.configs.Config;
import redactedrice.ptcgr.configs.ConfigFileKind;
import redactedrice.ptcgr.configs.YamlIO;
import redactedrice.ptcgr.resources.PtcgBundledResources;

/** Lists preset and config YAML files under the app install root. */
public final class PresetsDirectory {
    // A number of folders to skip for the typical install and for running with
    // gradle for dev to make it less annoying
    private static final Set<String> SKIP_DIRECTORY_NAMES = Set.of(
            PtcgBundledResources.MODULES_DIR_NAME.toLowerCase(Locale.ROOT),
            PtcgBundledResources.BACKUPS_DIR_NAME.toLowerCase(Locale.ROOT),
            PtcgBundledResources.SCRIPT_TESTS_DIR_NAME.toLowerCase(Locale.ROOT),
            PtcgBundledResources.DEV_MODULES_RESOURCE.toLowerCase(Locale.ROOT),
            "build", ".git", ".gradle");

    private PresetsDirectory() {
    }

    public static List<PresetEntry> scanPresets(File appRoot) {
        return scan(appRoot, ConfigFileKind.PRESET);
    }

    public static List<PresetEntry> scanConfigs(File appRoot) {
        return scan(appRoot, ConfigFileKind.CONFIG);
    }

    private static List<PresetEntry> scan(File rootDir, ConfigFileKind expectedKind) {
        if (rootDir == null || !rootDir.isDirectory()) {
            return List.of();
        }

        List<File> yamlFiles = new ArrayList<>();
        collectYamlFiles(rootDir, yamlFiles);

        List<PresetEntry> entries = new ArrayList<>();
        for (File yamlFile : yamlFiles) {
            PresetEntry entry = readEntry(rootDir, yamlFile, expectedKind);
            if (entry != null) {
                entries.add(entry);
            }
        }

        entries.sort(Comparator.comparing(PresetEntry::getDisplayName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(entry -> entry.getFile().getName(), String.CASE_INSENSITIVE_ORDER));
        return List.copyOf(entries);
    }

    private static void collectYamlFiles(File directory, List<File> yamlFiles) {
        File[] children = directory.listFiles();
        if (children == null) {
            return;
        }
        for (File child : children) {
            if (child.isDirectory()) {
                if (shouldSkipDirectory(child)) {
                    continue;
                }
                collectYamlFiles(child, yamlFiles);
            } else if (child.isFile() && !child.getName().startsWith(".")) {
                if (hasYamlExtension(child.getName())) {
                    yamlFiles.add(child);
                }
            }
        }
    }

    private static boolean shouldSkipDirectory(File directory) {
        String name = directory.getName().toLowerCase(Locale.ROOT);
        return SKIP_DIRECTORY_NAMES.contains(name);
    }

    private static PresetEntry readEntry(File rootDir, File presetFile, ConfigFileKind expectedKind) {
        String displayName = stripYamlExtension(presetFile.getName());
        String description = "";
        String sectionSummary = "";
        try {
            Map<String, Object> root = YamlIO.load(presetFile);
            if (root == null || !ConfigFileKind.matchesListFilter(root, expectedKind)) {
                return null;
            }
            Object nameValue = root.get("name");
            if (nameValue instanceof String name && !name.isBlank()) {
                displayName = name.trim();
            }
            Object descriptionValue = root.get("description");
            if (descriptionValue instanceof String text && !text.isBlank()) {
                description = text.trim();
            }
            sectionSummary = Config.formatSectionSummary(root);
        } catch (IOException ignored) {
            return null;
        }
        String locationHint = formatLocationHint(rootDir, presetFile);
        if (!locationHint.isEmpty()) {
            displayName = displayName + " (" + locationHint + ")";
        }
        return new PresetEntry(displayName, description, sectionSummary, presetFile);
    }

    private static String formatLocationHint(File rootDir, File file) {
        try {
            var root = rootDir.getCanonicalFile().toPath();
            var relative = root.relativize(file.getCanonicalFile().toPath());
            if (relative.getNameCount() <= 1) {
                return "";
            }
            var parent = relative.getParent();
            return parent == null ? "" : parent.toString().replace('\\', '/');
        } catch (IOException ignored) {
            return "";
        }
    }

    public static List<PresetEntry> scan(File appRoot) {
        return scanPresets(appRoot);
    }

    private static boolean hasYamlExtension(String fileName) {
        String lower = fileName.toLowerCase(Locale.ROOT);
        return lower.endsWith(YamlIO.FILE_EXTENSION) || lower.endsWith(".yml");
    }

    private static String stripYamlExtension(String fileName) {
        String lower = fileName.toLowerCase(Locale.ROOT);
        if (lower.endsWith(YamlIO.FILE_EXTENSION)) {
            return fileName.substring(0, fileName.length() - YamlIO.FILE_EXTENSION.length());
        }
        if (lower.endsWith(".yml")) {
            return fileName.substring(0, fileName.length() - 4);
        }
        return fileName;
    }
}