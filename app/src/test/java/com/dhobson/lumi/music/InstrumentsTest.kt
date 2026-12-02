package com.dhobson.lumi.music

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InstrumentsTest {
    @Test
    fun `sixteen General MIDI families of eight, then dance sounds, then drum kits`() {
        assertEquals(18, Instruments.families.size)
        assertEquals(List(16) { 8 }, Instruments.families.take(16).map { it.instruments.size })
        assertEquals(Instruments.DANCE_FAMILY, Instruments.families[16].name)
        assertEquals(Instruments.drumKits, Instruments.families.last().instruments)
        assertEquals(Instruments.drumKit, Instruments.drumKits.first())
    }

    @Test
    fun `program numbers are 0 to 127 in order`() {
        val ids = Instruments.families.take(16).flatMap { it.instruments }.map { it.id }
        assertEquals((0..127).toList(), ids)
    }

    @Test
    fun `ids are unique and the standard kit keeps its old id`() {
        val ids = Instruments.families.flatMap { it.instruments }.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertEquals(128, Instruments.DRUM_KIT_ID)
        assertEquals(Instruments.DRUM_KIT_ID, Instruments.drumKit.id)
    }

    @Test
    fun `spot-check well-known General MIDI programs`() {
        assertEquals("Acoustic Grand Piano", Instruments.byId(0)?.name)
        assertEquals("Church Organ", Instruments.byId(19)?.name)
        assertEquals("Violin", Instruments.byId(40)?.name)
        assertEquals("Trumpet", Instruments.byId(56)?.name)
        assertEquals("Flute", Instruments.byId(73)?.name)
        assertEquals("Gunshot", Instruments.byId(127)?.name)
        assertEquals("808/909 Kit", Instruments.byId(Instruments.kitId(25))?.name)
        assertEquals("Techno Bass", Instruments.byId(Instruments.extraId(11, 38))?.name)
    }

    @Test
    fun `drum kits use channel 10 and everything else channel 1`() {
        for (kit in Instruments.drumKits) assertEquals(9, Instruments.channelFor(kit.id))
        assertEquals(0, Instruments.channelFor(0))
        assertEquals(0, Instruments.channelFor(127))
        assertEquals(0, Instruments.channelFor(Instruments.extraId(11, 38)))
    }

    @Test
    fun `selecting an instrument is a bank select then a program change, and a kit only a program change`() {
        val technoBass = Instruments.selectMessages(Instruments.extraId(11, 38), 0).map { it.toList() }
        assertEquals(listOf(listOf(0xB0, 0, 11), listOf(0xC0, 38, 0)), technoBass)
        val piano = Instruments.selectMessages(0, 3).map { it.toList() }
        assertEquals(listOf(listOf(0xB3, 0, 0), listOf(0xC3, 0, 0)), piano)
        val kit = Instruments.selectMessages(Instruments.kitId(26), 9).map { it.toList() }
        assertEquals(listOf(listOf(0xC9, 26, 0)), kit)
    }

    @Test
    fun `every instrument is a preset in the bundled SoundFont`() {
        val presets = soundFontPresets(File("src/main/assets/GeneralUser-GS.sf2"))
        for (instrument in Instruments.families.flatMap { it.instruments }) {
            assertTrue("${instrument.name} (bank ${instrument.bank}, program ${instrument.program})",
                instrument.bank to instrument.program in presets)
        }
    }

    /** (bank, program) of every preset, read from the SoundFont's preset headers. */
    private fun soundFontPresets(file: File): Set<Pair<Int, Int>> {
        val data = ByteBuffer.wrap(file.readBytes()).order(ByteOrder.LITTLE_ENDIAN)
        // The preset headers are the "phdr" chunk inside the "pdta" list.
        var at = indexOf(data, "pdta") + 4
        while (at < data.limit() - 8) {
            val id = String(ByteArray(4) { data.get(at + it) }, Charsets.US_ASCII)
            val size = data.getInt(at + 4)
            if (id == "phdr") {
                val count = size / PRESET_HEADER_SIZE - 1 // the last record is a terminator
                return (0 until count).map {
                    val record = at + 8 + it * PRESET_HEADER_SIZE
                    data.getShort(record + 22).toInt() to data.getShort(record + 20).toInt()
                }.toSet()
            }
            at += 8 + size
        }
        error("no preset headers in $file")
    }

    private fun indexOf(data: ByteBuffer, tag: String): Int {
        val bytes = tag.toByteArray(Charsets.US_ASCII)
        return (0..data.limit() - bytes.size).first { at -> bytes.indices.all { data.get(at + it) == bytes[it] } }
    }

    private companion object {
        const val PRESET_HEADER_SIZE = 38
    }
}
