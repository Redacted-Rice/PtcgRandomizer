package redactedrice.ptcgr.randomizer.gui.configs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import redactedrice.ptcgr.configs.AppDirectory;
import redactedrice.ptcgr.randomizer.gui.configs.model.ConfigEntry;

class ConfigsSearcherTest {
    @TempDir
    Path tempDir;

    @Test
    void scanUsesPresetNameFieldWhenPresent() throws Exception {
        Path presetsDir = tempDir.resolve("presets");
        Files.createDirectories(presetsDir);
        Files.writeString(presetsDir.resolve("alpha.yaml"), """
                version: 1
                appVersion: 0.9.0
                metadata:
                  fileType: preset
                  name: Full randomizer
                """);

        ConfigEntry entry = ConfigsSearcher.scanPresets(presetsDir.toFile()).get(0);
        assertEquals("Full randomizer", entry.getDisplayName());
        assertTrue(entry.getFile().getName().endsWith("alpha.yaml"));
    }

    @Test
    void scanReadsDescriptionField() throws Exception {
        Path presetsDir = tempDir.resolve("presets");
        Files.createDirectories(presetsDir);
        Files.writeString(presetsDir.resolve("annotated.yaml"), """
                version: 1
                appVersion: 0.9.0
                metadata:
                  fileType: preset
                  name: With notes
                  description: |
                    First line.
                    Second line.
                """);

        ConfigEntry entry = ConfigsSearcher.scanPresets(presetsDir.toFile()).get(0);
        assertEquals("With notes", entry.getDisplayName());
        assertEquals("First line.\nSecond line.", entry.getDescription());
    }


    @Test
    void missingFileTypeIsTreatedAsConfigNotPreset() throws Exception {
        Path appRoot = tempDir.resolve("app");
        Files.createDirectories(appRoot);
        Files.writeString(appRoot.resolve("session_snapshot.yaml"), """
                version: 1
                appVersion: 0.9.0
                seed: TestSeed
                """);

        assertTrue(ConfigsSearcher.scanPresets(appRoot.toFile()).isEmpty());
        ConfigEntry entry = ConfigsSearcher.scanConfigs(appRoot.toFile()).get(0);
        assertEquals("session_snapshot", entry.getDisplayName());
        assertEquals("seed", entry.getSectionSummary());
    }

    @Test
    void scanPresetsIncludesSubdirectories() throws Exception {
        Path appRoot = tempDir.resolve("app");
        Path nested = appRoot.resolve("presets/extra");
        Files.createDirectories(nested);
        Files.writeString(nested.resolve("nested.yaml"), """
                version: 1
                appVersion: 0.9.0
                metadata:
                  fileType: preset
                  name: Nested preset
                """);

        ConfigEntry entry = ConfigsSearcher.scanPresets(appRoot.toFile()).get(0);
        assertEquals("Nested preset", entry.getDisplayName());
        assertEquals("presets/extra/", entry.getRelativePath());
    }

    @Test
    void scanRulesDirectoryAsConfig() throws Exception {
        Path appRoot = tempDir.resolve("app");
        Files.createDirectories(appRoot.resolve("rules"));
        Files.writeString(appRoot.resolve("rules/shipped.yaml"), """
                version: 1
                appVersion: 0.9.0
                metadata:
                  name: User rules export
                rules:
                  moveExclusions: []
                """);

        assertTrue(ConfigsSearcher.scanPresets(appRoot.toFile()).isEmpty());
        ConfigEntry entry = ConfigsSearcher.scanConfigs(appRoot.toFile()).get(0);
        assertEquals("User rules export", entry.getDisplayName());
        assertEquals("rules/", entry.getRelativePath());
        assertEquals("rules", entry.getSectionSummary());
    }

    @Test
    void scanFindsYamlAtAppRoot() throws Exception {
        Path appRoot = tempDir.resolve("app");
        Files.createDirectories(appRoot);
        Files.writeString(appRoot.resolve("root_preset.yaml"), """
                version: 1
                appVersion: 0.9.0
                metadata:
                  fileType: preset
                  name: Root preset
                actions:
                - module: num_moves_set
                  version: '0.9'
                """);

        ConfigEntry entry = ConfigsSearcher.scanPresets(appRoot.toFile()).get(0);
        assertEquals("Root preset", entry.getDisplayName());
        assertEquals("/", entry.getRelativePath());
        assertEquals("actions", entry.getSectionSummary());
    }

    @Test
    void scanFiltersByFileType() throws Exception {
        Path presetsDir = tempDir.resolve("presets");
        Files.createDirectories(presetsDir);
        Files.writeString(presetsDir.resolve("only_config.yaml"), """
                version: 1
                appVersion: 0.9.0
                metadata:
                  fileType: config
                  name: Should hide
                """);

        assertTrue(ConfigsSearcher.scanPresets(presetsDir.toFile()).isEmpty());
    }

    @Test
    void scanConfigsAcceptsDefaultKind() throws Exception {
        Path appRoot = tempDir.resolve("app");
        Files.createDirectories(appRoot);
        Files.writeString(appRoot.resolve("session.yaml"), """
                version: 1
                appVersion: 0.9.0
                seed: TestSeed
                """);

        ConfigEntry entry = ConfigsSearcher.scanConfigs(appRoot.toFile()).get(0);
        assertEquals("session", entry.getDisplayName());
        assertEquals("seed", entry.getSectionSummary());
    }

    @Test
    void invalidFileTypeDefaultsToConfigListing() throws Exception {
        Path appRoot = tempDir.resolve("app");
        Files.createDirectories(appRoot);
        Files.writeString(appRoot.resolve("bogus.yaml"), """
                version: 1
                appVersion: 0.9.0
                metadata:
                  fileType: not_a_kind
                """);

        assertTrue(ConfigsSearcher.scanPresets(appRoot.toFile()).isEmpty());
        assertEquals(1, ConfigsSearcher.scanConfigs(appRoot.toFile()).size());
    }

    @Test
    void scanConfigsRejectsPresetKind() throws Exception {
        Path appRoot = tempDir.resolve("app");
        Files.createDirectories(appRoot);
        Files.writeString(appRoot.resolve("wrong_kind.yaml"), """
                version: 1
                appVersion: 0.9.0
                metadata:
                  fileType: preset
                """);

        assertTrue(ConfigsSearcher.scanConfigs(appRoot.toFile()).isEmpty());
    }

    @Test
    void scanSkipsInstallRootPathsNotSameNameElsewhere() throws Exception {
        Path appRoot = tempDir.resolve("app");
        Path nestedModules = appRoot.resolve("presets/modules");
        Files.createDirectories(nestedModules);
        Files.writeString(nestedModules.resolve("still_visible.yaml"), """
                version: 1
                appVersion: 0.9.0
                metadata:
                  fileType: preset
                  name: Not install modules
                """);

        Path installModules = appRoot.resolve("modules");
        Files.createDirectories(installModules);
        Files.writeString(installModules.resolve("hidden.yaml"), """
                version: 1
                appVersion: 0.9.0
                metadata:
                  fileType: preset
                  name: Install modules tree
                """);

        assertEquals(1, ConfigsSearcher.scanPresets(appRoot.toFile()).size());
        ConfigEntry visible = ConfigsSearcher.scanPresets(appRoot.toFile()).get(0);
        assertEquals("Not install modules", visible.getDisplayName());
        assertEquals("presets/modules/", visible.getRelativePath());
    }

    @Test
    void devScanRootsSkipSrcAndBuildTrees() throws Exception {
        Assumptions.assumeTrue(AppDirectory.isRunningFromExplodedClasspath(),
                "dev scan roots only apply under exploded classpath");

        Path appRoot = tempDir.resolve("app");
        Files.createDirectories(appRoot.resolve("src/main/resources/presets"));
        Files.writeString(appRoot.resolve("src/main/resources/presets/hidden.yaml"), """
                version: 1
                appVersion: 0.9.0
                metadata:
                  fileType: preset
                  name: Classpath copy
                """);

        var excluded = ConfigsSearcher.excludedDirectoryRoots();
        assertTrue(excluded.contains("build"));
        assertTrue(excluded.contains("src"));
        assertTrue(ConfigsSearcher.shouldSkipScanDirectory(appRoot.toFile(),
                appRoot.resolve("src").toFile(), excluded));
        assertTrue(ConfigsSearcher.shouldSkipScanDirectory(appRoot.toFile(),
                appRoot.resolve("build").toFile(), excluded));
        assertTrue(ConfigsSearcher.shouldSkipScanDirectory(appRoot.toFile(),
                appRoot.resolve("bin").toFile(), excluded));
        assertTrue(ConfigsSearcher.shouldSkipScanDirectory(appRoot.toFile(),
                appRoot.resolve("app").toFile(), excluded));
        assertFalse(ConfigsSearcher.shouldSkipScanDirectory(appRoot.toFile(),
                appRoot.resolve("rules").toFile(), excluded));
        assertTrue(ConfigsSearcher.scanPresets(appRoot.toFile()).isEmpty());
    }
}