package com.dhobson.lumi.util

import java.io.File
import java.io.FileOutputStream
import java.io.IOException

/**
 * Small named text files of one kind in one folder: saved loops, imported songs.
 * Does disk I/O: call off the main thread.
 */
class TextFolder(private val folder: File, private val extension: String) {
    /**
     * Names of the saved items, in alphabetical order. An item whose only copy is still
     * the temporary file (see [writeFile]) is included; [read] falls back to that file.
     */
    fun list(): List<String> =
        folder.listFiles { file -> file.isFile }
            .orEmpty()
            .mapNotNull { file ->
                when {
                    file.name.endsWith(extension) -> file.name.removeSuffix(extension)
                    file.name.endsWith(extension + PARTIAL) -> file.name.removeSuffix(extension + PARTIAL)
                    else -> null
                }
            }
            .filter { it.isNotEmpty() }
            .distinct()
            .sortedBy { it.lowercase() }

    /** Saves under [name] (already cleaned with [cleanName]), replacing any item of that name. */
    fun save(name: String, text: String): Boolean = writeFile(name + extension, text)

    fun read(name: String): String? = readFile(name + extension)

    /** Removes the item, and any temporary copy of it, so it cannot come back through [read]'s fallback. */
    fun delete(name: String): Boolean {
        val partialDeleted = File(folder, name + extension + PARTIAL).delete()
        return File(folder, name + extension).delete() || partialDeleted
    }

    /**
     * Writes to a temporary file first, so a crash part-way cannot leave half a file,
     * and forces it onto the disk before giving it its real name. Without that, losing
     * power a moment after saving left an empty file under the real name (seen on an
     * emulator that was shut down abruptly a second after a save).
     *
     * The rename replaces the old file in one step (POSIX rename, as on Android), so the
     * old file is never deleted first: that left a moment in which a crash lost the save.
     */
    fun writeFile(fileName: String, text: String): Boolean = try {
        folder.mkdirs()
        val target = File(folder, fileName)
        val partial = File(folder, fileName + PARTIAL)
        FileOutputStream(partial).use { out ->
            out.write(text.toByteArray())
            out.fd.sync()
        }
        if (!partial.renameTo(target)) throw IOException("cannot move ${partial.name} into place")
        true
    } catch (e: IOException) {
        false
    }

    /**
     * The text of [fileName]. If it is missing but its temporary file is there (a crash
     * between writing and renaming, or the delete-then-rename of version 1.0), that is
     * read instead; callers' decoders reject it if it was cut short.
     */
    fun readFile(fileName: String): String? = try {
        val target = File(folder, fileName)
        val partial = File(folder, fileName + PARTIAL)
        when {
            target.isFile -> target.readText()
            partial.isFile -> partial.readText()
            else -> null
        }
    } catch (e: IOException) {
        null
    }

    companion object {
        const val MAX_NAME_LENGTH = 30

        /** Added to a file's name while it is being written. */
        const val PARTIAL = ".partial"

        /**
         * A name that is safe as a file name: letters, digits, spaces, hyphens and
         * underscores only. Null if nothing usable is left.
         */
        fun cleanName(raw: String): String? {
            val cleaned = raw.filter { it.isLetterOrDigit() || it == ' ' || it == '-' || it == '_' }
                .trim()
                .replace(Regex(" +"), " ")
                .take(MAX_NAME_LENGTH)
                .trim()
            return cleaned.ifEmpty { null }
        }
    }
}
