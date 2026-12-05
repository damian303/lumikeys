package com.dhobson.lumi.saves

import com.dhobson.lumi.learn.Learn
import com.dhobson.lumi.learn.PlayerCodec
import com.dhobson.lumi.learn.SongCodec
import com.dhobson.lumi.learn.SongNote
import com.dhobson.lumi.loop.LoopCodec
import com.dhobson.lumi.loop.LoopEvent
import com.dhobson.lumi.loop.LoopStore
import com.dhobson.lumi.loop.Snap
import com.dhobson.lumi.music.Instruments
import com.dhobson.lumi.util.TextFolder
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Files written by version 1.0, kept unchanged under src/test/resources/saves/v1 (see the
 * README there). Every later release must still open them, or players lose their work
 * when the app updates.
 */
class SavedFormatV1Test {
    private val folder: File = File(checkNotNull(javaClass.getResource("/saves/v1/README.md")) { "missing fixtures" }.toURI()).parentFile

    private fun on(tick: Int, note: Int, velocity: Int) = LoopEvent(tick, 0x90, note, velocity)
    private fun off(tick: Int, note: Int) = LoopEvent(tick, 0x80, note, 0)

    @Test
    fun `a named loop with drums, a muted layer and snap`() {
        val store = LoopStore(folder)
        assertEquals(listOf("Night drive"), store.list())
        val loop = LoopCodec.decode(store.read("Night drive")!!)!!
        assertEquals(124, loop.tempoBpm)
        assertEquals(4, loop.bars)
        assertEquals(Snap.HALF_BEAT, loop.snap)
        assertEquals(
            listOf(0, Instruments.DRUM_KIT_ID, Instruments.kitId(25), Instruments.extraId(11, 38)),
            loop.layers.map { it.instrumentId },
        )
        assertEquals(listOf(false, false, true, false), loop.layers.map { it.muted })
        assertEquals(listOf(80, 100, 60, 90), loop.layers.map { it.volume })
        assertEquals(listOf(0, 1, 2, 5), loop.layers.map { it.colorIndex })
        assertEquals(listOf(1, 2, 3, 4), loop.layers.map { it.channel })
        assertEquals(listOf(4, 4, 2, 2), loop.layers.map { it.noteCount })
        assertEquals(listOf(on(0, 60, 90), off(450, 60)), loop.layers[0].events.take(2))
        assertEquals(on(1440, 38, 100), loop.layers[1].events[6])
        assertEquals(off(3600, 31), loop.layers[3].events.last())
    }

    @Test
    fun `the autosave, including a key still held when the app was killed`() {
        val text = LoopStore(folder).readAutosave()!!
        assertEquals("Sunday jam", LoopCodec.nameIn(text))
        val loop = LoopCodec.decode(text)!!
        assertEquals(96, loop.tempoBpm)
        assertEquals(2, loop.bars)
        assertEquals(Snap.QUARTER_BEAT, loop.snap)
        assertEquals(listOf(4, Instruments.DRUM_KIT_ID), loop.layers.map { it.instrumentId })
        assertEquals(listOf(2, 2), loop.layers.map { it.noteCount })
        assertEquals(on(480, 52, 95), loop.layers[0].events[2])
        // The held snare is given a release so it does not ring on every pass.
        assertEquals(listOf(on(960, 38, 110), off(1080, 38)), loop.layers[1].events.takeLast(2))
    }

    @Test
    fun `an imported song`() {
        val songs = TextFolder(folder, ".lumisong")
        assertEquals(listOf("Test Song"), songs.list())
        val song = SongCodec.decode(songs.read("Test Song")!!, Learn.IMPORT_PREFIX + "Test Song")!!
        assertEquals("Test Song", song.title)
        assertEquals("Imported", song.credit)
        assertEquals(110, song.bpm)
        assertEquals(
            listOf(SongNote(0, 480, 72), SongNote(480, 480, 74), SongNote(960, 480, 76), SongNote(1920, 960, 79)),
            song.notes,
        )
        assertEquals(mapOf(1 to 32), song.backingPrograms)
        assertEquals(7, song.backing.size)
        assertEquals(4, song.backing.count { it.channel == 9 })
        assertTrue(song.backing.all { it.velocity == 68 })
    }

    @Test
    fun `the player list`() {
        val roster = PlayerCodec.decode(File(folder, "players.txt").readText())
        assertEquals(listOf("Holly", "Sam B"), roster.players.map { it.name })
        assertEquals(listOf(1, 2), roster.players.map { it.id })
        assertEquals(listOf(0, 1), roster.players.map { it.colorIndex })
        assertEquals("Sam B", roster.currentName)
    }
}
