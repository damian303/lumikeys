package com.dhobson.lumi

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

class LicencesTest {
    private val assets = File("src/main/assets")

    @Test
    fun `every component's licence text is in the app`() {
        for (component in Licences.components) {
            val file = File(assets, "${Licences.FOLDER}/${component.licenceFile}")
            assertTrue("${component.name}: missing $file", file.isFile && file.length() > 0)
        }
    }

    @Test
    fun `every bundled native library is credited`() {
        // Library file name -> the component that covers it.
        val credited = mapOf(
            "libfluidsynth.so" to "FluidSynth", "libsndfile.so" to "libsndfile", "libFLAC.so" to "libFLAC",
            "libogg.so" to "libogg", "libvorbis.so" to "libvorbis", "libvorbisenc.so" to "libvorbis",
            "libopus.so" to "Opus",
        )
        val names = Licences.components.map { it.name }.toSet()
        val libraries = File("src/main/jniLibs").walk().filter { it.name.endsWith(".so") }.map { it.name }.toSet()
        assertTrue("no native libraries found", libraries.isNotEmpty())
        for (library in libraries) {
            val component = credited[library]
            assertTrue("$library is not credited in Licences", component != null && component in names)
        }
    }
}
