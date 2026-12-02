package com.dhobson.lumi

/** Something built into the app whose licence asks for a notice. */
data class Component(
    val name: String,
    val version: String,
    val use: String,
    val copyright: String,
    val licence: String,
    /** The licence text, under the app's assets. */
    val licenceFile: String,
    /** Where its source code can be had (the LGPL asks for this to be stated). */
    val sourceUrl: String,
)

/** Third-party software and sounds in the app, for the About & licences screen. */
object Licences {
    const val FOLDER = "licenses"

    val components: List<Component> = listOf(
        Component(
            name = "FluidSynth", version = "2.6.2", use = "The synthesiser that plays every sound.",
            copyright = "Copyright (C) 2003-2025 Peter Hanappe and others.",
            licence = "GNU Lesser General Public License 2.1", licenceFile = "lgpl-2.1.txt",
            sourceUrl = "https://github.com/FluidSynth/fluidsynth/releases/tag/v2.6.2",
        ),
        Component(
            name = "GeneralUser GS", version = "2.0.3", use = "The sound bank: every instrument and drum kit.",
            copyright = "Copyright S. Christian Collins.",
            licence = "GeneralUser GS License v2.0", licenceFile = "generaluser-gs.txt",
            sourceUrl = "https://schristiancollins.com/generaluser.php",
        ),
        Component(
            name = "libsndfile", version = "1.2.2", use = "Reads audio for FluidSynth.",
            copyright = "Copyright (C) 1999-2023 Erik de Castro Lopo and others.",
            licence = "GNU Lesser General Public License 2.1", licenceFile = "lgpl-2.1.txt",
            sourceUrl = "https://github.com/libsndfile/libsndfile/releases/tag/1.2.2",
        ),
        Component(
            name = "libFLAC", version = "1.4.3", use = "Audio decoding for libsndfile.",
            copyright = "Copyright (C) 2000-2009 Josh Coalson, 2011-2023 Xiph.Org Foundation.",
            licence = "BSD 3-clause licence", licenceFile = "flac.txt",
            sourceUrl = "https://github.com/xiph/flac",
        ),
        Component(
            name = "libogg", version = "", use = "Audio decoding for libsndfile.",
            copyright = "Copyright (c) 2002 Xiph.org Foundation.",
            licence = "BSD 3-clause licence", licenceFile = "ogg.txt",
            sourceUrl = "https://github.com/xiph/ogg",
        ),
        Component(
            name = "libvorbis", version = "1.3.7", use = "Audio decoding for libsndfile.",
            copyright = "Copyright (c) 2002-2020 Xiph.org Foundation.",
            licence = "BSD 3-clause licence", licenceFile = "vorbis.txt",
            sourceUrl = "https://github.com/xiph/vorbis",
        ),
        Component(
            name = "Opus", version = "", use = "Audio decoding for libsndfile.",
            copyright = "Copyright 2001-2023 Xiph.Org, Skype Limited, Octasic, Jean-Marc Valin, " +
                "Timothy B. Terriberry, CSIRO, Gregory Maxwell, Mark Borgerding, Erik de Castro Lopo, Mozilla, Amazon.",
            licence = "BSD 3-clause licence", licenceFile = "opus.txt",
            sourceUrl = "https://github.com/xiph/opus",
        ),
        Component(
            name = "Oboe", version = "1.11.0", use = "Low-delay audio output.",
            copyright = "Copyright 2016 The Android Open Source Project.",
            licence = "Apache License 2.0", licenceFile = "apache-2.0.txt",
            sourceUrl = "https://github.com/google/oboe",
        ),
        Component(
            name = "AndroidX, Jetpack Compose and Kotlin", version = "", use = "The app's framework and screens.",
            copyright = "Copyright The Android Open Source Project and JetBrains s.r.o.",
            licence = "Apache License 2.0", licenceFile = "apache-2.0.txt",
            sourceUrl = "https://source.android.com",
        ),
    )
}
