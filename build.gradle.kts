import com.diffplug.spotless.LineEnding

plugins {
    id("com.diffplug.spotless") version "7.2.1"
}

repositories {
    mavenCentral()
}

val eclipseFormatter = file("gradle/eclipse-formatter.xml")

spotless {
    lineEndings = LineEnding.UNIX
    val ratchetFromProp = (findProperty("ratchetFrom") as String?)?.trim()
    if (!ratchetFromProp.isNullOrEmpty()) {
        ratchetFrom(ratchetFromProp)
    }
    java {
        target(
            "appPtcgRandomizer/src/**/*.java",
            "appPtcgrRegression/src/**/*.java",
        )
        targetExclude("**/build/**", "**/bin/**")
        toggleOffOn()
        importOrder("java", "javax", "", "\\#")
        removeUnusedImports()
        trimTrailingWhitespace()
        endWithNewline()
        eclipse("4.35").configFile(eclipseFormatter)
    }
}

tasks.register("formatJava") {
    group = "formatting"
    description = "Applies Eclipse formatting to Java (Spotless)"
    dependsOn("spotlessApply")
}

tasks.register("formatCheckJava") {
    group = "verification"
    description = "Fails if Java sources are not Eclipse-formatted (Spotless)"
    dependsOn("spotlessCheck")
}