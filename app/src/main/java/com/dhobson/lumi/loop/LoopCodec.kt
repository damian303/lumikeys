package com.dhobson.lumi.loop

import com.dhobson.lumi.music.Instruments

/**
 * Reads and writes a loop as plain text, one item per line. Pure Kotlin.
 *
 *     lumiloop 1
 *     tempo 100
 *     bars 2
 *     snap BEAT
 *     layer <instrumentId> <muted 0|1> <volume 0-100> <colourIndex>
 *     e <tick> <status 144|128> <note> <velocity>     (the events of the layer above, in played order)
 *
 * MIDI channels are not stored: they are handed out again when a loop is read, so a
 * file can never describe two layers fighting over a channel. Lines with an unknown
 * first word are skipped, which lets later versions add things.
 *
 * Reading is forgiving where a strict reader would lose a user's work after an update:
 *  - a layer whose instrument this version does not know keeps its notes and gets a
 *    stand-in instrument (see [fallbackInstrument]);
 *  - a note with no release (a key held when the app was killed during recording, kept
 *    by the autosave) is given one [LoopNotes.UNFINISHED_LENGTH_TICKS] later, as the
 *    timeline and MIDI export already treat it, so it does not sound forever.
 */
object LoopCodec {
    private const val HEADER = "lumiloop 1"

    fun encode(project: LoopProject): String = buildString {
        appendLine(HEADER)
        appendLine("tempo ${project.tempoBpm}")
        appendLine("bars ${project.bars}")
        appendLine("snap ${project.snap.name}")
        for (layer in project.layers) {
            appendLine("layer ${layer.instrumentId} ${if (layer.muted) 1 else 0} ${layer.volume} ${layer.colorIndex}")
            for (event in layer.events) {
                appendLine("e ${event.tick} ${event.status} ${event.note} ${event.velocity}")
            }
        }
    }

    /**
     * [encode], plus the name the loop was last saved or opened as. Used for the
     * automatically kept current loop; [decode] skips the extra line.
     */
    fun encodeWithName(project: LoopProject, name: String?): String =
        encode(project) + if (name != null) "name $name\n" else ""

    /** The name stored by [encodeWithName], if any. */
    fun nameIn(text: String): String? =
        text.lineSequence().map { it.trim() }.firstOrNull { it.startsWith("name ") }?.removePrefix("name ")?.trim()?.ifEmpty { null }

    /** The loop in [text], or null if it is not a loop file this version understands. */
    fun decode(text: String): LoopProject? {
        val lines = text.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList()
        if (lines.firstOrNull() != HEADER) return null

        var tempo = LoopProject.DEFAULT_TEMPO
        var bars = LoopProject.DEFAULT_BARS
        var snap = Snap.BEAT

        class PendingLayer(val instrumentId: Int, val muted: Boolean, val volume: Int, val colorIndex: Int) {
            val events = ArrayList<LoopEvent>()
        }

        val pending = ArrayList<PendingLayer>()
        for (line in lines.drop(1)) {
            val words = line.split(' ').filter { it.isNotEmpty() }
            val numbers = words.drop(1).map { it.toIntOrNull() }
            when (words[0]) {
                "tempo" -> tempo = numbers.singleOrNull() ?: return null
                "bars" -> bars = numbers.singleOrNull() ?: return null
                "snap" -> snap = Snap.entries.firstOrNull { it.name == words.getOrNull(1) } ?: Snap.BEAT
                "layer" -> {
                    if (numbers.size < 4 || numbers.take(4).any { it == null }) return null
                    val instrumentId = fallbackInstrument(numbers[0]!!)
                    pending += PendingLayer(
                        instrumentId = instrumentId,
                        muted = numbers[1] != 0,
                        volume = numbers[2]!!.coerceIn(0, LayerVolume.FULL),
                        colorIndex = numbers[3]!!.coerceIn(0, LayerColors.COUNT - 1),
                    )
                }
                "e" -> {
                    if (numbers.size < 4 || numbers.take(4).any { it == null }) return null
                    val layer = pending.lastOrNull() ?: return null
                    val status = numbers[1]!!
                    val note = numbers[2]!!
                    if ((status != 0x90 && status != 0x80) || note !in 0..127) return null
                    layer.events += LoopEvent(numbers[0]!!, status, note, numbers[3]!!.coerceIn(0, 127))
                }
                else -> Unit
            }
        }
        if (bars !in LoopProject.BAR_CHOICES) return null

        var project = LoopProject(
            tempoBpm = tempo.coerceIn(LoopProject.MIN_TEMPO, LoopProject.MAX_TEMPO),
            bars = bars,
            snap = snap,
        )
        val lengthTicks = project.lengthTicks
        for (layer in pending) {
            // A layer that no channel is left for is dropped rather than made to share one.
            val channel = LoopChannels.allocate(project.layers) ?: continue
            project = project.withLayer(
                Layer(
                    id = project.layers.size + 1,
                    instrumentId = layer.instrumentId,
                    channel = channel,
                    events = closeUnfinishedNotes(
                        layer.events.map { it.copy(tick = it.tick.coerceIn(0, lengthTicks - 1)) },
                        lengthTicks,
                    ),
                    muted = layer.muted,
                    volume = layer.volume,
                    colorIndex = layer.colorIndex,
                ),
            )
        }
        return project
    }

    /**
     * [id] if this version has that instrument; otherwise the standard drum kit for an id
     * in the drum-kit range, or the default piano for anything else.
     */
    internal fun fallbackInstrument(id: Int): Int = when {
        Instruments.byId(id) != null -> id
        id in Instruments.kitId(0) until Instruments.kitId(128) -> Instruments.DRUM_KIT_ID
        else -> DEFAULT_INSTRUMENT_ID
    }

    /**
     * Adds a release for every note-on that has none, [LoopNotes.UNFINISHED_LENGTH_TICKS]
     * after it and wrapped round the loop end like any other release. The releases go at
     * the end of the played order, where [NotePairing] pairs each with its own note.
     * Kept rather than dropped: the note was played and is drawn, so it should be heard.
     */
    internal fun closeUnfinishedNotes(events: List<LoopEvent>, lengthTicks: Int): List<LoopEvent> {
        val release = NotePairing.releaseIndexes(events)
        val closing = events.indices
            .filter { events[it].status == 0x90 && release[it] < 0 }
            .map { LoopEvent(Math.floorMod(events[it].tick + LoopNotes.UNFINISHED_LENGTH_TICKS, lengthTicks), 0x80, events[it].note, 0) }
        return if (closing.isEmpty()) events else events + closing
    }

    /** Acoustic Grand Piano, the instrument the app starts with. */
    private const val DEFAULT_INSTRUMENT_ID = 0
}
