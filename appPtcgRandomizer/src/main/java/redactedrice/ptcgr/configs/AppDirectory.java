package redactedrice.ptcgr.configs;

import java.io.File;
import java.nio.file.Path;

// Install root: directory holding the runnable jar, or the module root above build/classes in dev.
public final class AppDirectory {
    private static File cached;

    private AppDirectory() {
    }

    public static File resolve() {
        if (cached == null) {
            File fromLaunch = resolveFromCodeSource();
            if (fromLaunch != null) {
                return fromLaunch.getAbsoluteFile();
            }
            cached = new File(System.getProperty("user.dir")).getAbsoluteFile();
        }
        return cached;
    }

    private static File resolveFromCodeSource() {
        try {
            var codeSource = AppDirectory.class.getProtectionDomain().getCodeSource();
            if (codeSource == null || codeSource.getLocation() == null) {
                return null;
            }
            File codeLocation = new File(codeSource.getLocation().toURI()).getAbsoluteFile();
            if (codeLocation.isFile()) {
                File parent = codeLocation.getParentFile();
                return parent != null && parent.isDirectory() ? parent : null;
            }
            if (codeLocation.isDirectory()) {
                return resolveProjectRootAboveBuild(codeLocation.toPath());
            }
        } catch (Exception ignored) {
            // fall back to user.dir in resolveOnce
        }
        return null;
    }

    static File resolveProjectRootAboveBuild(Path classesRoot) {
        for (Path current = classesRoot; current != null; current = current.getParent()) {
            Path name = current.getFileName();
            if (name != null && "build".equals(name.toString())) {
                Path moduleRoot = current.getParent();
                if (moduleRoot != null) {
                    return moduleRoot.toFile();
                }
                break;
            }
        }
        return null;
    }
}