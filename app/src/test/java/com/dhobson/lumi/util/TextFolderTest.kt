package com.dhobson.lumi.util

import java.io.File
import java.nio.file.Files
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TextFolderTest {
    private val folder: File = Files.createTempDirectory("lumi-text").toFile()
    private val files = TextFolder(folder, ".lumiloop")

    @After
    fun cleanUp() {
        folder.deleteRecursively()
    }

    @Test
    fun `saving over an item replaces it and leaves no temporary file`() {
        assertTrue(files.save("Tune", "one"))
        assertTrue(files.save("Tune", "two"))
        assertEquals("two", files.read("Tune"))
        assertEquals(listOf("Tune.lumiloop"), folder.list()!!.toList())
    }

    @Test
    fun `an item whose only copy is the temporary file is still listed and read`() {
        // What a crash between deleting the old file and renaming the new one left in 1.0.
        File(folder, "Tune.lumiloop.partial").writeText("saved")
        assertEquals(listOf("Tune"), files.list())
        assertEquals("saved", files.read("Tune"))
        assertTrue(files.save("Tune", "newer")) // the next save puts things right
        assertEquals(listOf("Tune.lumiloop"), folder.list()!!.toList())
        assertEquals("newer", files.read("Tune"))
    }

    @Test
    fun `a leftover temporary file does not hide the real one`() {
        assertTrue(files.save("Tune", "complete"))
        File(folder, "Tune.lumiloop.partial").writeText("half wri") // a crash part-way through the next save
        assertEquals(listOf("Tune"), files.list())
        assertEquals("complete", files.read("Tune"))
    }

    @Test
    fun `the fallback also works for files read by their full name`() {
        File(folder, "current.autosave.partial").writeText("kept")
        assertEquals("kept", files.readFile("current.autosave"))
        assertEquals(emptyList<String>(), files.list()) // not of this folder's kind
    }

    @Test
    fun `deleting removes the temporary copy too, so the item does not come back`() {
        assertTrue(files.save("Tune", "one"))
        File(folder, "Tune.lumiloop.partial").writeText("stale")
        assertTrue(files.delete("Tune"))
        assertEquals(emptyList<String>(), files.list())
        assertNull(files.read("Tune"))
        assertFalse(files.delete("Tune"))

        File(folder, "Only.lumiloop.partial").writeText("x")
        assertTrue(files.delete("Only"))
        assertEquals(emptyList<String>(), files.list())
    }
}
