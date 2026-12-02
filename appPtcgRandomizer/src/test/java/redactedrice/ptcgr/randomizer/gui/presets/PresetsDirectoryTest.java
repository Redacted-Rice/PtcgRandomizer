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
                name: Full randomizer
                """);

        PresetEntry entry = PresetsDirectory.scan(presetsDir.toFile()).get(0);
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
                name: With notes
                description: |
                  First line.
                  Second line.
                """);

        PresetEntry entry = PresetsDirectory.scan(presetsDir.toFile()).get(0);
        assertEquals("With notes", entry.getDisplayName());
        assertEquals("First line.\nSecond line.", entry.getDescription());
    }

    @Test
    void scanFallsBackToFileNameWhenNameMissing() throws Exception {
        Path presetsDir = tempDir.resolve("presets");
        Files.createDirectories(presetsDir);
        Files.writeString(presetsDir.resolve("rules_only.yaml"), """
                version: 1
                appVersion: 0.9.0
                """);

        PresetEntry entry = PresetsDirectory.scan(presetsDir.toFile()).get(0);
        assertEquals("rules_only", entry.getDisplayName());
        assertEquals("", entry.getDescription());
    }
}