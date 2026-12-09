package redactedrice.ptcgr.configs;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppDirectoryTest {
    @Test
    void resolveMatchesAppPreferencesHelper() {
        assertEquals(AppPreferences.resolveAppDirectory(), AppDirectory.resolve());
    }

    @Test
    void resolveReturnsAbsoluteDirectory() {
        File appDir = AppDirectory.resolve();
        assertTrue(appDir.isAbsolute());
        assertTrue(appDir.isDirectory() || appDir.mkdirs() || appDir.isDirectory());
    }

    @Test
    void resolveReturnsCachedInstanceOnLaterCalls() {
        File first = AppDirectory.resolve();
        File second = AppDirectory.resolve();
        assertSame(first, second);
    }

    @Test
    void moduleRootIsParentOfBuildDirectory(@TempDir Path tempDir) throws Exception {
        Path module = tempDir.resolve("myapp");
        Path classes = Files.createDirectories(module.resolve("build/classes/java/main"));
        assertEquals(module.toFile().getAbsoluteFile(),
                AppDirectory.resolveProjectRootAboveBuild(classes));
    }
}
