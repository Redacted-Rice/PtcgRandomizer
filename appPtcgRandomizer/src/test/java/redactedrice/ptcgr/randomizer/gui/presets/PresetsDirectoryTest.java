package redactedrice.ptcgr.randomizer.gui.presets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PresetsDirectoryTest {
    @TempDir
    Path tempDir;

    @Test
    void scanUsesPresetNameFieldWhenPresent() throws Exception {
        Path presetsDir = tempDir.resolve("presets");
        Files.createDirectories(presetsDir);
        Files.writeString(presetsDir.resolve("alpha.yaml"), """
                version: 1
                appVersion: 0.9.0
                fileKind: preset
                name: Full randomizer
                """);

        PresetEntry entry = PresetsDirectory.scanPresets(presetsDir.toFile()).get(0);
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
                fileKind: preset
                name: With notes
                description: |
                  First line.
                  Second line.
                """);

        PresetEntry entry = PresetsDirectory.scanPresets(presetsDir.toFile()).get(0);
        assertEquals("With notes", entry.getDisplayName());
        assertEquals("First line.\nSecond line.", entry.getDescription());
    }

    @Test
    void missingFileKindIsTreatedAsConfigNotPreset() throws Exception {
        Path appRoot = tempDir.resolve("app");
        Files.createDirectories(appRoot);
        Files.writeString(appRoot.resolve("session_snapshot.yaml"), """
                version: 1
                appVersion: 0.9.0
                seed: TestSeed
                """);

        assertTrue(PresetsDirectory.scanPresets(appRoot.toFile()).isEmpty());
        PresetEntry entry = PresetsDirectory.scanConfigs(appRoot.toFile()).get(0);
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
                fileKind: preset
                name: Nested preset
                """);

        PresetEntry entry = PresetsDirectory.scanPresets(appRoot.toFile()).get(0);
        assertEquals("Nested preset (presets/extra)", entry.getDisplayName());
    }

    @Test
    void scanRulesDirectoryAsConfig() throws Exception {
        Path appRoot = tempDir.resolve("app");
        Files.createDirectories(appRoot.resolve("rules"));
        Files.writeString(appRoot.resolve("rules/shipped.yaml"), """
                version: 1
                appVersion: 0.9.0
                name: User rules export
                rules:
                  moveExclusions: []
                """);

        assertTrue(PresetsDirectory.scanPresets(appRoot.toFile()).isEmpty());
        PresetEntry entry = PresetsDirectory.scanConfigs(appRoot.toFile()).get(0);
        assertEquals("User rules export (rules)", entry.getDisplayName());
        assertEquals("rules", entry.getSectionSummary());
    }

    @Test
    void scanFindsYamlAtAppRoot() throws Exception {
        Path appRoot = tempDir.resolve("app");
        Files.createDirectories(appRoot);
        Files.writeString(appRoot.resolve("root_preset.yaml"), """
                version: 1
                appVersion: 0.9.0
                fileKind: preset
                name: Root preset
                actions:
                - module: num_moves_set
                  version: '0.9'
                """);

        PresetEntry entry = PresetsDirectory.scanPresets(appRoot.toFile()).get(0);
        assertEquals("Root preset", entry.getDisplayName());
        assertEquals("actions", entry.getSectionSummary());
    }

    @Test
    void scanFiltersByFileKind() throws Exception {
        Path presetsDir = tempDir.resolve("presets");
        Files.createDirectories(presetsDir);
        Files.writeString(presetsDir.resolve("only_config.yaml"), """
                version: 1
                appVersion: 0.9.0
                fileKind: config
                name: Should hide
                """);

        assertTrue(PresetsDirectory.scanPresets(presetsDir.toFile()).isEmpty());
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

        PresetEntry entry = PresetsDirectory.scanConfigs(appRoot.toFile()).get(0);
        assertEquals("session", entry.getDisplayName());
        assertEquals("seed", entry.getSectionSummary());
    }

    @Test
    void invalidFileKindExcludedFromBothTables() throws Exception {
        Path appRoot = tempDir.resolve("app");
        Files.createDirectories(appRoot);
        Files.writeString(appRoot.resolve("bogus.yaml"), """
                version: 1
                appVersion: 0.9.0
                fileKind: not_a_kind
                """);

        assertTrue(PresetsDirectory.scanPresets(appRoot.toFile()).isEmpty());
        assertTrue(PresetsDirectory.scanConfigs(appRoot.toFile()).isEmpty());
    }

    @Test
    void scanConfigsRejectsPresetKind() throws Exception {
        Path appRoot = tempDir.resolve("app");
        Files.createDirectories(appRoot);
        Files.writeString(appRoot.resolve("wrong_kind.yaml"), """
                version: 1
                appVersion: 0.9.0
                fileKind: preset
                """);

        assertTrue(PresetsDirectory.scanConfigs(appRoot.toFile()).isEmpty());
    }
}