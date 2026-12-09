package redactedrice.ptcgr.randomizer.gui.configs;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import redactedrice.ptcgr.configs.AppDirectory;
import redactedrice.ptcgr.configs.Config;
import redactedrice.ptcgr.configs.ConfigMetadata;
import redactedrice.ptcgr.configs.ConfigMetadataFileType;
import redactedrice.ptcgr.configs.YamlIO;
import redactedrice.ptcgr.randomizer.gui.configs.model.ConfigEntry;
import redactedrice.ptcgr.resources.PtcgBundledResources;

/** Lists preset and config YAML files under the app install root. */
public final class ConfigsSearcher {
    private static final List<String> ALWAYS_EXCLUDED_DIRECTORY_ROOTS = List.of(
            PtcgBundledResources.MODULES_DIR_NAME,
            PtcgBundledResources.BACKUPS_DIR_NAME,
            PtcgBundledResources.SCRIPT_TESTS_DIR_NAME,
            PtcgBundledResources.DEV_MODULES_RESOURCE);

    // Only under exploded classpath (gradle run/test). Paths are relative to the
    // install root. This prevents tons of files from the dev directory setup
    // from showing and mimics a JAR run files
    private static final List<String> DEV_EXCLUDED_DIRECTORY_ROOTS = List.of(
            "build", "bin", "app", "src", "gradle", ".gradle", ".git");

    private ConfigsSearcher() {
    }

    public static List<ConfigEntry> scanPresets(File appRoot) {
        return scan(appRoot, ConfigMetadataFileType.PRESET);
    }

    public static List<ConfigEntry> scanConfigs(File appRoot) {
        return scan(appRoot, ConfigMetadataFileType.CONFIG);
    }

    private static List<ConfigEntry> scan(File rootDir, ConfigMetadataFileType expectedFileType) {
        if (rootDir == null || !rootDir.isDirectory()) {
            return List.of();
        }

        List<File> yamlFiles = new ArrayList<>();
        Set<String> excludedRoots = excludedDirectoryRoots();
        collectYamlFiles(rootDir, rootDir, yamlFiles, excludedRoots);

        List<ConfigEntry> entries = new ArrayList<>();
        for (File yamlFile : yamlFiles) {
            ConfigEntry entry = readEntry(rootDir, yamlFile, expectedFileType);
            if (entry != null) {
                entries.add(entry);
            }
        }

        entries.sort(Comparator.comparing(ConfigEntry::getDisplayName, String.CASE_INSENSITIVE_ORDER).thenComparing(
                ConfigEntry::getRelativePath, String.CASE_INSENSITIVE_ORDER).thenComparing(
                        entry -> entry.getFile().getName(), String.CASE_INSENSITIVE_ORDER));
        return List.copyOf(entries);
    }

    static Set<String> excludedDirectoryRoots() {
        List<String> roots = new ArrayList<>(ALWAYS_EXCLUDED_DIRECTORY_ROOTS);
        if (AppDirectory.isRunningFromExplodedClasspath()) {
            roots.addAll(DEV_EXCLUDED_DIRECTORY_ROOTS);
        }
        return Set.copyOf(roots);
    }

    private static void collectYamlFiles(File appRoot, File directory, List<File> yamlFiles,
            Set<String> excludedRoots) {
        File[] children = directory.listFiles();
        if (children == null) {
            return;
        }
        for (File child : children) {
            if (child.isDirectory()) {
                if (shouldSkipScanDirectory(appRoot, child, excludedRoots)) {
                    continue;
                }
                collectYamlFiles(appRoot, child, yamlFiles, excludedRoots);
            } else if (child.isFile() && !child.getName().startsWith(".")) {
                if (hasYamlExtension(child.getName())) {
                    yamlFiles.add(child);
                }
            }
        }
    }

    static boolean shouldSkipScanDirectory(File appRoot, File directory, Set<String> excludedRoots) {
        String relative = relativeDirectoryPath(appRoot, directory);
        if (relative.isEmpty()) {
            return false;
        }
        String normalized = relative.toLowerCase(Locale.ROOT);
        for (String excluded : excludedRoots) {
            if (normalized.equals(excluded.toLowerCase(Locale.ROOT))) {
                return true;
            }
        }
        return false;
    }

    private static String relativeDirectoryPath(File appRoot, File directory) {
        try {
            Path root = appRoot.getCanonicalFile().toPath();
            Path dir = directory.getCanonicalFile().toPath();
            Path relative = root.relativize(dir);
            if (relative.getNameCount() == 0) {
                return "";
            }
            return relative.toString().replace('\\', '/');
        } catch (IOException ignored) {
            String absRoot = appRoot.getAbsolutePath();
            String absDir = directory.getAbsolutePath();
            if (!absDir.startsWith(absRoot)) {
                return "";
            }
            String tail = absDir.substring(absRoot.length());
            if (tail.startsWith(File.separator)) {
                tail = tail.substring(1);
            }
            return tail.replace('\\', '/');
        }
    }

    private static ConfigEntry readEntry(File rootDir, File presetFile,
            ConfigMetadataFileType expectedFileType) {
        String displayName = stripYamlExtension(presetFile.getName());
        String description = "";
        String sectionSummary = "";
        try {
            Map<String, Object> root = YamlIO.load(presetFile);
            if (root == null) {
                return null;
            }
            ConfigMetadata fileMetadata = ConfigMetadata.readFromYamlRoot(root, presetFile.getName());
            if (!fileMetadata.fileType.equals(expectedFileType)) {
                return null;
            }
            if (fileMetadata.name != null) {
                displayName = fileMetadata.name;
            }
            if (fileMetadata.description != null) {
                description = fileMetadata.description;
            }
            sectionSummary = Config.formatSectionSummary(root);
        } catch (IOException ignored) {
            return null;
        }
        String relativePath = formatRelativePath(rootDir, presetFile);
        return new ConfigEntry(displayName, relativePath, description, sectionSummary, presetFile);
    }

    private static String formatRelativePath(File rootDir, File file) {
        try {
            var root = rootDir.getCanonicalFile().toPath();
            var relative = root.relativize(file.getCanonicalFile().toPath());
            if (relative.getNameCount() <= 1) {
                return "/";
            }
            var parent = relative.getParent();
            if (parent == null) {
                return "/";
            }
            String path = parent.toString().replace('\\', '/');
            if (path.isEmpty()) {
                return "/";
            }
            return path.endsWith("/") ? path : path + "/";
        } catch (IOException ignored) {
            return "/";
        }
    }

    public static List<ConfigEntry> scan(File appRoot) {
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
