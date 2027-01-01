package com.doraeffectz.editor.ui.theme

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class MonochromeChromePolicyTest {

    @Test
    fun appChromeDoesNotDependOnMaterialIconArtifacts() {
        val root = locateRepoRoot()
        val build = File(root, "app/build.gradle.kts").readText()
        val catalog = File(root, "gradle/libs.versions.toml").readText()

        assertFalse(
            "The editor uses its own line-icon shim, not material-icons-extended.",
            build.contains("androidx.compose.material.icons"),
        )
        assertFalse(
            "material-icons-extended must stay out of the version catalog.",
            catalog.contains("material-icons-extended"),
        )
        File(root, "app/src/main/java").walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .forEach { file ->
                assertFalse(
                    "${file.relativeTo(root)} still imports Material icon classes.",
                    file.readText().contains("androidx.compose.material.icons"),
                )
            }
    }

    @Test
    fun uiSourcesStayFlatWithNoBrushGradients() {
        val root = locateRepoRoot()
        val uiRoot = File(root, "app/src/main/java/com/doraeffectz/editor/ui")
        val gradientCall = Regex(
            "\\b(?:horizontalGradient|verticalGradient|linearGradient|radialGradient|sweepGradient)\\("
        )
        val violations = uiRoot.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .flatMap { file ->
                file.readLines().mapIndexedNotNull { index, line ->
                    if ("Brush." in line || gradientCall.containsMatchIn(line)) {
                        "${file.relativeTo(root)}:${index + 1}: ${line.trim()}"
                    } else {
                        null
                    }
                }
            }
            .toList()

        assertTrue(
            "Black/minimal chrome must use flat semantic fills, not gradients:\n${violations.joinToString("\n")}",
            violations.isEmpty(),
        )
    }

    private fun locateRepoRoot(): File {
        val userDir = requireNotNull(System.getProperty("user.dir")) { "user.dir is unavailable" }
        var directory: File? = File(userDir).absoluteFile
        repeat(6) {
            val current = directory ?: error("Could not locate repository root")
            if (File(current, ".git").exists()) return current
            directory = current.parentFile
        }
        error("Could not locate repository root from $userDir")
    }
}
