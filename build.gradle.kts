import com.diffplug.spotless.LineEnding
import java.io.File
import java.net.URI
import org.gradle.api.DefaultTask
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction
import org.gradle.internal.os.OperatingSystem

plugins { id("com.diffplug.spotless") version "7.2.1" }

repositories { mavenCentral() }

val eclipseFormatter = file("gradle/eclipse-formatter.xml")
val prettierConfig = file("gradle/prettierrc.json")
val prettierPackages = mapOf("prettier" to "3.4.2")
val styluaConfig = layout.projectDirectory.file(".stylua.toml")
val styluaRelease = "2.6.0"
val styluaInstallDir = layout.buildDirectory.dir("stylua/$styluaRelease")
val styluaRoots =
    listOf(
        "appPtcgRandomizer/src/main/resources/modules",
        "appPtcgRandomizer/src/main/resources/script_tests",
        "appPtcgRandomizer/src/test/resources/lua",
    )

abstract class InstallStyluaTask : DefaultTask() {
    @get:OutputFile abstract val styluaExe: RegularFileProperty

    @get:Input abstract val styluaVersion: Property<String>

    @TaskAction
    fun install() {
        val exeOut = styluaExe.get().asFile
        if (exeOut.exists()) {
            return
        }
        val version = styluaVersion.get()
        val archive =
            when {
                OperatingSystem.current().isWindows -> "stylua-windows-x86_64.zip"
                OperatingSystem.current().isMacOsX && System.getProperty("os.arch") == "aarch64" ->
                    "stylua-macos-aarch64.zip"
                OperatingSystem.current().isMacOsX -> "stylua-macos-x86_64.zip"
                System.getProperty("os.arch") == "aarch64" -> "stylua-linux-aarch64.zip"
                else -> "stylua-linux-x86_64.zip"
            }
        val url = "https://github.com/JohnnyMorganz/StyLua/releases/download/v$version/$archive"
        val installDir = exeOut.parentFile
        installDir.mkdirs()
        val zip = File(installDir.parentFile, "download-$version.zip")
        URI(url).toURL().openStream().use { input -> zip.outputStream().use { output -> input.copyTo(output) } }
        project.copy {
            from(project.zipTree(zip))
            into(installDir)
        }
        if (!OperatingSystem.current().isWindows) {
            exeOut.setExecutable(true)
        }
    }
}

val styluaExeProvider =
    styluaInstallDir.map { dir ->
        if (OperatingSystem.current().isWindows) {
            dir.file("stylua.exe")
        } else {
            dir.file("stylua")
        }
    }

tasks.register<InstallStyluaTask>("installStylua") {
    notCompatibleWithConfigurationCache("downloads StyLua binary")
    group = "build setup"
    description = "Downloads StyLua $styluaRelease into build/stylua (not committed)"
    styluaExe.set(styluaExeProvider)
    styluaVersion.set(styluaRelease)
}

tasks.register<Exec>("styluaApply") {
    notCompatibleWithConfigurationCache("StyLua runs an external formatter process")
    group = "formatting"
    description = "Formats Lua with StyLua"
    dependsOn("installStylua")
    workingDir = rootDir
    doFirst {
        val exe = styluaExeProvider.get().asFile
        commandLine(listOf(exe.absolutePath, "--config-path", styluaConfig.asFile.absolutePath) + styluaRoots)
    }
}

tasks.register<Exec>("styluaCheck") {
    notCompatibleWithConfigurationCache("StyLua runs an external formatter process")
    group = "verification"
    description = "Fails if Lua is not StyLua-formatted"
    dependsOn("installStylua")
    workingDir = rootDir
    doFirst {
        val exe = styluaExeProvider.get().asFile
        commandLine(
            listOf(exe.absolutePath, "--check", "--config-path", styluaConfig.asFile.absolutePath) + styluaRoots
        )
    }
}

spotless {
    lineEndings = LineEnding.UNIX
    val ratchetFromProp = (findProperty("ratchetFrom") as String?)?.trim()
    if (!ratchetFromProp.isNullOrEmpty()) {
        ratchetFrom(ratchetFromProp)
    }
    java {
        target("appPtcgRandomizer/src/**/*.java", "appPtcgrRegression/src/**/*.java")
        targetExclude("**/build/**", "**/bin/**")
        toggleOffOn()
        importOrder("java", "javax", "", "\\#")
        removeUnusedImports()
        trimTrailingWhitespace()
        endWithNewline()
        eclipse("4.35").configFile(eclipseFormatter)
    }
    yaml {
        target(
            "appPtcgRandomizer/src/**/*.yaml",
            "appPtcgRandomizer/src/**/*.yml",
            "appPtcgRandomizer/presets/**/*.yaml",
            "appPtcgRandomizer/presets/**/*.yml",
            "appPtcgrRegression/src/**/*.yaml",
            "appPtcgrRegression/src/**/*.yml",
        )
        targetExclude("**/build/**", "**/bin/**")
        trimTrailingWhitespace()
        endWithNewline()
        prettier(prettierPackages).configFile(prettierConfig)
    }
    kotlinGradle {
        target("**/*.gradle.kts")
        targetExclude("**/build/**", "**/bin/**")
        trimTrailingWhitespace()
        endWithNewline()
        ktfmt().kotlinlangStyle().configure {
            it.setMaxWidth(120)
            it.setBlockIndent(4)
            it.setContinuationIndent(4)
        }
    }
}

tasks.register("format") {
    group = "formatting"
    description = "Applies Java, yaml, Kotlin Gradle scripts (Spotless) and Lua (StyLua)"
    dependsOn("spotlessApply", "styluaApply")
}

tasks.register("formatCheck") {
    group = "verification"
    description = "Fails if Java, yaml, Kotlin Gradle scripts, or Lua are not formatted"
    dependsOn("spotlessCheck", "styluaCheck")
}

tasks.register("test") {
    group = "verification"
    description = "Runs the test suite"
    dependsOn(":appPtcgRandomizer:test", ":appPtcgrRegression:test")
}

tasks.register("ci") {
    group = "verification"
    description = "GitHub Actions entry point: formatCheck then test"
    dependsOn("formatCheck", "test")
}
