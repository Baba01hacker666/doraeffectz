package com.doraeffectz.editor.engine

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class ImportedMediaBoundaryTest {

    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun refusesAppStorageAndOwnProvidersButKeepsManagedMediaAndSharedFiles() {
        val appData = temp.newFolder("data", "com.doraeffectz.editor")
        val managed = File(appData, "files/media/imports").apply { mkdirs() }
        val shared = temp.newFolder("sdcard", "DCIM")
        val boundary = ImportedMediaBoundary(
            privateRoots = listOf(appData),
            allowedRoots = listOf(managed),
            ownPackage = "com.doraeffectz.editor",
        )
        fun file(path: File) = boundary.refuses("file", null, path.path)

        assertTrue(file(File(appData, "databases/doraeffectz.db")))
        assertTrue(file(File(appData, "shared_prefs/settings.xml")))
        assertTrue(file(File(managed, "../../../databases/doraeffectz.db")))
        assertTrue(boundary.refuses("file", null, ""))
        assertTrue(boundary.refuses("content", "com.doraeffectz.editor.fileprovider", "/cache/x"))
        assertTrue(boundary.refuses("CONTENT", "com.doraeffectz.editor", "/x"))

        assertFalse(file(File(managed, "clip.mp4")))
        assertFalse(file(File(shared, "clip.mp4")))
        assertFalse(boundary.refuses("content", "media", "/external/video/media/1"))
        assertFalse(boundary.refuses("content", "com.doraeffectz.editorx.provider", "/x"))
        assertFalse(boundary.refuses("https", "example.com", "/clip.mp4"))
    }
}
