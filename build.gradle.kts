import com.diffplug.spotless.LineEnding
import com.github.gradle.node.npm.task.NpmSetupTask
import java.io.File
import java.net.URI
import org.gradle.api.DefaultTask
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction
import org.gradle.internal.os.OperatingSystem

plugins {
    id("com.diffplug.spotless") version "7.2.1"
    id("com.github.node-gradle.node") version "7.1.0"
}

node {
    version.set("22.12.0")
    download.set(true)
    workDir.set(layout.buildDirectory.dir("nodejs"))
}

repositories { mavenCentral() }

val eclipseFormatter = file("gradle/eclipse-formatter.xml")
val prettierConfig = file("gradle/prettierrc.json")
val prettierPackages = mapOf("prettier" to "3.4.2")
val styluaTomlFile = layout.projectDirectory.file(".stylua.toml")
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
    group = "build setup"
    description = "Downloads StyLua $styluaRelease into build/stylua (not committed)"
    notCompatibleWithConfigurationCache("installStylua uses Project.copy at execution time")
    styluaExe.set(styluaExeProvider)
    styluaVersion.set(styluaRelease)
}

tasks.register<RunStyluaTask>("styluaApply") {
    group = "formatting"
    description = "Formats Lua with StyLua"
    dependsOn("installStylua")
    projectRoot.set(layout.projectDirectory)
    styluaExe.set(styluaExeProvider)
    styluaToml.set(styluaTomlFile)
    runCheck.set(false)
    luaPathRoots.set(styluaRoots)
}

tasks.register<RunStyluaTask>("styluaCheck") {
    group = "verification"
    description = "Fails if Lua is not StyLua-formatted"
    dependsOn("installStylua")
    projectRoot.set(layout.projectDirectory)
    styluaExe.set(styluaExeProvider)
    styluaToml.set(styluaTomlFile)
    runCheck.set(true)
    luaPathRoots.set(styluaRoots)
}

val npmExecutableForPrettier =
    tasks.named<NpmSetupTask>("npmSetup").map { npmSetup ->
        val npmDir = npmSetup.npmDir.get().asFile
        if (OperatingSystem.current().isWindows) {
                File(npmDir, "npm.cmd")
            } else {
                File(npmDir, "bin/npm")
            }
            .absolutePath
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
            "appPtcgrRegression/src/**/*.yaml",
            "appPtcgrRegression/src/**/*.yml",
        )
        targetExclude("**/build/**", "**/bin/**")
        trimTrailingWhitespace()
        endWithNewline()
        prettier(prettierPackages).configFile(prettierConfig).npmExecutable(npmExecutableForPrettier.get())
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

tasks.named("spotlessInternalRegisterDependencies").configure { dependsOn("nodeSetup", "npmSetup") }

tasks.matching { it.name.startsWith("spotlessYaml") }.configureEach { dependsOn("nodeSetup", "npmSetup") }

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
    description = "Runs JUnit tests (app and regression harness)"
    dependsOn(":appPtcgRandomizer:test", ":appPtcgrRegression:test")
}

tasks.register("scriptTests") {
    group = "verification"
    description = "Runs bundled Lua script tests (--script-tests)"
    dependsOn(":appPtcgRandomizer:runScriptTests")
    mustRunAfter("test")
}

tasks.register("regressionTests") {
    group = "verification"
    description = "Runs headless ROM regression cases"
    dependsOn(":appPtcgrRegression:runRegressionTests")
    mustRunAfter("scriptTests")
    doLast {
        if (rootProject.extra.has("ptcgrRegressionSkipped") && rootProject.extra["ptcgrRegressionSkipped"] == true) {
            logger.lifecycle("regressionTests: SKIPPED (ROM not found)")
        }
    }
}

tasks.register("testAll") {
    group = "verification"
    description = "Local convenience: runs test, scriptTests, and regressionTests in one Gradle invocation"
    dependsOn("test", "scriptTests", "regressionTests")
}

tasks.register("ci") {
    group = "verification"
    description = "CI entry point. Runs formatCheck plus each test flow separately (not testAll)"
    dependsOn("formatCheck", "test", "scriptTests", "regressionTests")
}
