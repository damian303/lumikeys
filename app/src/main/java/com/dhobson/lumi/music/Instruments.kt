package com.dhobson.lumi.music

/**
 * An instrument the user can pick: a preset in the SoundFont, found by [bank] and
 * [program]. Ids are what is saved (settings, favourites, loop files), so they never change:
 *
 *  - 0-127: the General MIDI programs (bank 0).
 *  - 128-255: drum kits, 128 + the kit's program. 128 is the standard kit.
 *  - 256 and up: the SoundFont's extra sounds, 256 + bank * 128 + program.
 */
data class Instrument(
    val id: Int,
    val name: String,
    val bank: Int = 0,
    val program: Int = id,
    val isDrumKit: Boolean = false,
)

data class InstrumentFamily(val name: String, val instruments: List<Instrument>)

object Instruments {
    /** The standard drum kit; also the id every drum layer had before there was a choice of kits. */
    const val DRUM_KIT_ID = 128
    const val MELODIC_CHANNEL = 0

    /** Live drums play on MIDI channel 10 (index 9), which General MIDI reserves for percussion. */
    const val DRUM_CHANNEL = 9

    private const val KIT_ID_BASE = 128
    private const val EXTRA_ID_BASE = 256

    fun kitId(program: Int): Int = KIT_ID_BASE + program

    fun extraId(bank: Int, program: Int): Int = EXTRA_ID_BASE + bank * 128 + program

    private val familyNames = listOf(
        "Piano", "Chromatic Percussion", "Organ", "Guitar", "Bass", "Strings", "Ensemble", "Brass",
        "Reed", "Pipe", "Synth Lead", "Synth Pad", "Synth Effects", "Ethnic", "Percussive",
        "Sound Effects",
    )

    private val programNames = listOf(
        "Acoustic Grand Piano", "Bright Acoustic Piano", "Electric Grand Piano", "Honky-tonk Piano",
        "Electric Piano 1", "Electric Piano 2", "Harpsichord", "Clavinet",
        "Celesta", "Glockenspiel", "Music Box", "Vibraphone",
        "Marimba", "Xylophone", "Tubular Bells", "Dulcimer",
        "Drawbar Organ", "Percussive Organ", "Rock Organ", "Church Organ",
        "Reed Organ", "Accordion", "Harmonica", "Tango Accordion",
        "Acoustic Guitar (nylon)", "Acoustic Guitar (steel)", "Electric Guitar (jazz)", "Electric Guitar (clean)",
        "Electric Guitar (muted)", "Overdriven Guitar", "Distortion Guitar", "Guitar Harmonics",
        "Acoustic Bass", "Electric Bass (finger)", "Electric Bass (pick)", "Fretless Bass",
        "Slap Bass 1", "Slap Bass 2", "Synth Bass 1", "Synth Bass 2",
        "Violin", "Viola", "Cello", "Contrabass",
        "Tremolo Strings", "Pizzicato Strings", "Orchestral Harp", "Timpani",
        "String Ensemble 1", "String Ensemble 2", "Synth Strings 1", "Synth Strings 2",
        "Choir Aahs", "Voice Oohs", "Synth Voice", "Orchestra Hit",
        "Trumpet", "Trombone", "Tuba", "Muted Trumpet",
        "French Horn", "Brass Section", "Synth Brass 1", "Synth Brass 2",
        "Soprano Sax", "Alto Sax", "Tenor Sax", "Baritone Sax",
        "Oboe", "English Horn", "Bassoon", "Clarinet",
        "Piccolo", "Flute", "Recorder", "Pan Flute",
        "Blown Bottle", "Shakuhachi", "Whistle", "Ocarina",
        "Lead 1 (square)", "Lead 2 (sawtooth)", "Lead 3 (calliope)", "Lead 4 (chiff)",
        "Lead 5 (charang)", "Lead 6 (voice)", "Lead 7 (fifths)", "Lead 8 (bass + lead)",
        "Pad 1 (new age)", "Pad 2 (warm)", "Pad 3 (polysynth)", "Pad 4 (choir)",
        "Pad 5 (bowed)", "Pad 6 (metallic)", "Pad 7 (halo)", "Pad 8 (sweep)",
        "FX 1 (rain)", "FX 2 (soundtrack)", "FX 3 (crystal)", "FX 4 (atmosphere)",
        "FX 5 (brightness)", "FX 6 (goblins)", "FX 7 (echoes)", "FX 8 (sci-fi)",
        "Sitar", "Banjo", "Shamisen", "Koto",
        "Kalimba", "Bagpipe", "Fiddle", "Shanai",
        "Tinkle Bell", "Agogo", "Steel Drums", "Woodblock",
        "Taiko Drum", "Melodic Tom", "Synth Drum", "Reverse Cymbal",
        "Guitar Fret Noise", "Breath Noise", "Seashore", "Bird Tweet",
        "Telephone Ring", "Helicopter", "Applause", "Gunshot",
    )

    private fun kit(program: Int, name: String) =
        Instrument(kitId(program), name, bank = 128, program = program, isDrumKit = true)

    private fun extra(bank: Int, program: Int, name: String) = Instrument(extraId(bank, program), name, bank, program)

    val drumKit = kit(0, "Drum Kit")

    /** Kits from the SoundFont's drum bank. The 808/909, Dance and Electronic kits suit house and techno. */
    val drumKits: List<Instrument> = listOf(
        drumKit,
        kit(25, "808/909 Kit"),
        kit(26, "Dance Kit"),
        kit(24, "Electronic Kit"),
        kit(16, "Power Kit"),
        kit(8, "Room Kit"),
    )

    /**
     * Extra sounds from the SoundFont's variation banks that General MIDI has no number
     * for, picked for electronic dance music.
     */
    val danceSounds: List<Instrument> = listOf(
        extra(11, 38, "Techno Bass"),
        extra(8, 38, "Acid Bass"),
        extra(12, 38, "Mean Saw Bass"),
        extra(11, 39, "Pulse Bass"),
        extra(8, 39, "Beef FM Bass"),
        extra(1, 38, "Synth Bass 101"),
        extra(8, 80, "Sine Wave (sub bass)"),
        extra(11, 81, "Sawtooth Stab"),
        extra(11, 100, "Bright Saw Stack"),
        extra(12, 81, "Saw Lead 2"),
        extra(13, 81, "Saw Lead 3"),
        extra(1, 81, "Saw Wave"),
        extra(12, 80, "Square Lead 2"),
        extra(13, 80, "Square Lead 3"),
        extra(1, 80, "Square Wave"),
        extra(11, 96, "Mystery Pad"),
        extra(11, 89, "Solar Wind"),
        extra(13, 88, "Night Vision"),
        extra(8, 50, "Synth Strings 3"),
        extra(11, 98, "Synth Chime"),
        extra(1, 98, "Synth Mallet"),
        extra(12, 122, "White Noise (risers)"),
        extra(11, 121, "Filter Snap"),
        extra(8, 118, "808 Tom"),
        extra(12, 119, "Tambourine"),
        extra(11, 119, "Cymbal Crash"),
    )

    const val DANCE_FAMILY = "Dance & Techno"

    /** The 16 General MIDI families of 8 programs each, then the dance sounds, then drum kits. */
    val families: List<InstrumentFamily> =
        familyNames.mapIndexed { family, name ->
            InstrumentFamily(name, List(8) { Instrument(family * 8 + it, programNames[family * 8 + it]) })
        } + InstrumentFamily(DANCE_FAMILY, danceSounds) + InstrumentFamily("Drums", drumKits)

    private val byId: Map<Int, Instrument> = families.flatMap { it.instruments }.associateBy { it.id }

    fun byId(id: Int): Instrument? = byId[id]

    fun isDrumKit(id: Int): Boolean = byId[id]?.isDrumKit == true

    /** The channel live playing uses for an instrument. */
    fun channelFor(instrumentId: Int): Int =
        if (isDrumKit(instrumentId)) DRUM_CHANNEL else MELODIC_CHANNEL

    /**
     * The messages that select [instrumentId] on [channel], as (status, data1, data2):
     * a bank select then a program change. A drum channel is always on the drum bank,
     * so a kit needs only the program change.
     */
    fun selectMessages(instrumentId: Int, channel: Int): List<IntArray> {
        val instrument = byId(instrumentId) ?: return emptyList()
        val program = intArrayOf(0xC0 or channel, instrument.program, 0)
        if (instrument.isDrumKit) return listOf(program)
        return listOf(intArrayOf(0xB0 or channel, CC_BANK_SELECT, instrument.bank), program)
    }

    const val CC_BANK_SELECT = 0
}
