package com.alifba.alifba.presenation.activities

import java.util.concurrent.ConcurrentHashMap

/**
 * Downloaded pictures are kept by their address, so a picture redrawn under the same name would go on showing as it
 * was. An activity's content carries "artVersion", raised each time its pictures are redrawn; it goes on the end of
 * their addresses, so the new ones are downloaded, once. Without one (or at 1) the address is the plain one.
 * Voice clips have their own folder per content version (JourneyAudio), so their addresses never change.
 * iOS: PictureVersions.swift.
 */
internal object PictureVersions {
    /** artVersion by storage folder ("activities/gates-of-jannah/v2/") */
    private val versions = ConcurrentHashMap<String, Int>()

    /** Remembers the artVersion of an activity's content; called as the content is read, before any address is made */
    fun note(data: Map<String, Any?>) {
        val folder = (data["storagePath"] as? String)?.takeIf { it.isNotEmpty() } ?: return
        versions[folder] = (data["artVersion"] as? Number)?.toInt() ?: 1
    }

    /** What goes on the end of the address of the file at [path] in Storage: "&art=2", or nothing */
    fun suffix(path: String): String {
        if ("/audio/" in path) return ""
        // The folder is the path's first three parts: activities/{id}/v{n}/
        return suffix(versions[path.split("/").take(3).joinToString("/", postfix = "/")])
    }

    fun suffix(version: Int?): String = if (version != null && version > 1) "&art=$version" else ""
}
