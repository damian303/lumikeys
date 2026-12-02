package com.dhobson.lumi.music

/** Which drum each key plays in the General MIDI layout that every kit follows. */
object DrumMap {
    /** Where the useful drums start: C2, the main kick. */
    const val BASE_NOTE = 36

    private val labels = mapOf(
        35 to "Kick 2", 36 to "Kick", 37 to "Rim", 38 to "Snare", 39 to "Clap", 40 to "Snr 2",
        41 to "Tom", 42 to "Hat", 43 to "Tom", 44 to "Pedal", 45 to "Tom", 46 to "Open",
        47 to "Tom", 48 to "Tom", 49 to "Crash", 50 to "Tom", 51 to "Ride", 52 to "China",
        53 to "Bell", 54 to "Tamb", 55 to "Splash", 56 to "Cowbell", 57 to "Crash", 58 to "Vibra",
        59 to "Ride", 60 to "Bongo", 61 to "Bongo", 62 to "Conga", 63 to "Conga", 64 to "Conga",
        65 to "Timbal", 66 to "Timbal", 67 to "Agogo", 68 to "Agogo", 69 to "Cabasa",
        70 to "Maraca", 75 to "Claves", 76 to "Block", 77 to "Block",
    )

    /** A short name for the drum on [note], short enough to print on a key; null if there is none. */
    fun label(note: Int): String? = labels[note]
}
