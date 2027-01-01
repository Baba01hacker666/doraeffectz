package com.doraeffectz.editor.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OpenSourceLicensesTest {
    @Test
    fun registryIsNotEmptyAndEveryNoticeHasRequiredDisplayFields() {
        assertTrue(OpenSourceLicenses.notices.isNotEmpty())

        OpenSourceLicenses.notices.forEach { notice ->
            assertFalse(notice.name.isBlank())
            assertFalse(notice.version.isBlank())
            assertFalse(notice.artifact.isBlank())
            assertFalse(notice.licenseName.isBlank())
            assertFalse(notice.licenseText.isBlank())
            assertFalse(notice.licenseUrl.isBlank())
            assertFalse(notice.projectUrl.isBlank())
        }
    }

    @Test
    fun registryContainsReleaseNoticeObligationDependencies() {
        assertNotNull(OpenSourceLicenses.noticeForArtifact("third_party/ffmpeg-kit-next/ffmpeg-kit-next-9.1.0.aar"))
        assertNotNull(OpenSourceLicenses.noticeForArtifact("io.github.kaleyravideo:android-deepfilternet"))
    }

    @Test
    fun noticeVersionsComeFromTheCapabilityRegistry() {
        CapabilityRegistry.notices.forEach { curated ->
            val current = OpenSourceLicenses.noticeForArtifact(curated.artifact)
            assertNotNull(current)
            assertEquals(curated.version, current!!.version)
        }
        assertEquals("5.5.1", OpenSourceLicenses.noticeForArtifact("com.squareup.okhttp3:okhttp")?.version)
        assertEquals("3.5.0", OpenSourceLicenses.noticeForArtifact("io.coil-kt.coil3:coil-compose")?.version)
        assertEquals("1.0.0", OpenSourceLicenses.noticeForArtifact("com.google.mediapipe:tasks-vision")?.version)
        assertEquals("2.60.1", OpenSourceLicenses.noticeForArtifact("com.google.dagger:hilt-android")?.version)
    }

    @Test
    fun generatedInventoryCoversResolvedRuntimeAndVendoredNativeComponents() {
        val generatedArtifacts = RuntimeOpenSourceLicensesGenerated.notices.map { it.artifact }

        assertEquals(generatedArtifacts.size, generatedArtifacts.distinct().size)
        val nativeArtifacts = RuntimeOpenSourceLicensesGenerated.notices
            .map { it.artifact }
            .filter { it.startsWith("native:") }
        assertTrue(nativeArtifacts.size >= 3)
        listOf(
            "native:ffmpeg-kit-next",
            "native:ffmpeg",
            "native:cpu-features",
        ).forEach { expected -> assertTrue("Missing $expected in $nativeArtifacts", expected in nativeArtifacts) }
        assertFalse("native:libass" in nativeArtifacts)
        assertFalse("native:openh264" in nativeArtifacts)
        assertFalse("native:libjxl" in nativeArtifacts)
        assertTrue(RuntimeOpenSourceLicensesGenerated.notices.count { !it.artifact.startsWith("native:") } >= 200)
        RuntimeOpenSourceLicensesGenerated.notices.forEach { generated ->
            assertNotNull(OpenSourceLicenses.noticeForArtifact(generated.artifact))
        }
    }

    @Test
    fun capabilityRegistrySeparatesReachabilityFromPublicStatus() {
        val objectRemoval = requireNotNull(CapabilityRegistry.capabilityFor("object_removal"))

        assertEquals("available", objectRemoval.status)
        assertEquals("model_gated", objectRemoval.reachability)
        assertEquals("available", requireNotNull(CapabilityRegistry.capabilityFor("audio_denoise")).status)
    }

    @Test
    fun ffmpegKitNoticePreservesSourceOfferAndLgplProfile() {
        val notice = OpenSourceLicenses.ffmpegKitNotice()

        assertTrue(notice.version.contains("9.1.0"))
        assertTrue(notice.version.contains("FFmpeg 9.1"))
        assertTrue(notice.licenseName.contains("Lesser General Public License"))
        assertTrue(notice.licenseText.contains("LGPL"))
        assertTrue(notice.sourceOfferText.orEmpty().contains("source", ignoreCase = true))
        assertTrue(notice.sourceOfferText.orEmpty().contains("LGPL v3.0-or-later"))
        assertTrue(notice.sourceOfferText.orEmpty().contains("doraeffectz-security.patch"))
        assertTrue(notice.sourceOfferText.orEmpty().contains("6eb6061ca3b4c7b1d20402709f58a65679b0925a"))
        assertTrue(notice.sourceOfferText.orEmpty().contains("nix-android.sh"))
        assertFalse(notice.sourceOfferText.orEmpty().contains("--enable-libass"))
        assertFalse(notice.sourceOfferText.orEmpty().contains("--enable-libjxl"))
        assertFalse(notice.sourceOfferText.orEmpty().contains("--enable-openh264"))
        assertTrue(notice.complianceNote.orEmpty().contains("res/raw/source.txt"))
        assertTrue(notice.complianceNote.orEmpty().contains("ffmpeg_kit_next_source_offer.txt"))
    }

    @Test
    fun requiredApacheDependenciesAreMarkedApacheLicensed() {
        val apacheArtifacts = listOf(
            "com.google.mediapipe:tasks-vision",
            "com.airbnb.android:lottie-compose",
            "com.squareup.okhttp3:okhttp",
            "io.github.kaleyravideo:android-deepfilternet",
        )

        apacheArtifacts.forEach { artifact ->
            val notice = OpenSourceLicenses.noticeForArtifact(artifact)
            assertNotNull(notice)
            assertTrue(notice!!.licenseName.contains("Apache", ignoreCase = true))
        }
    }

    @Test
    fun onlyFfmpegKitCurrentlyNeedsSourceOfferCopy() {
        val sourceOfferArtifacts = OpenSourceLicenses.dependenciesWithSourceOffers().map { it.artifact }

        assertEquals(listOf("third_party/ffmpeg-kit-next/ffmpeg-kit-next-9.1.0.aar"), sourceOfferArtifacts)
    }
}
