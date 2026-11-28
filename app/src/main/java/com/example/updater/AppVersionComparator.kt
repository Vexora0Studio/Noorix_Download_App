package com.example.updater

/**
 * Semantic version parser & comparator supporting tags such as "v3.0", "3.0.1", "v3.1.0-beta.1".
 */
object AppVersionComparator {

    data class SemanticVersion(
        val parts: List<Int>,
        val preReleaseSuffix: String? = null
    ) : Comparable<SemanticVersion> {

        override fun compareTo(other: SemanticVersion): Int {
            val maxLen = maxOf(parts.size, other.parts.size)
            for (i in 0 until maxLen) {
                val a = parts.getOrElse(i) { 0 }
                val b = other.parts.getOrElse(i) { 0 }
                if (a != b) return a.compareTo(b)
            }
            // Pre-release versions (e.g. 3.1.0-beta) have lower precedence than final 3.1.0
            val aPre = preReleaseSuffix?.lowercase()?.takeIf { it.isNotBlank() }
            val bPre = other.preReleaseSuffix?.lowercase()?.takeIf { it.isNotBlank() }
            return when {
                aPre == null && bPre == null -> 0
                aPre == null && bPre != null -> 1
                aPre != null && bPre == null -> -1
                else -> aPre!!.compareTo(bPre!!)
            }
        }
    }

    fun normalizeVersionTag(rawTag: String): String {
        return rawTag.trim()
            .removePrefix("v")
            .removePrefix("V")
            .trim()
    }

    fun parseSemanticVersion(raw: String): SemanticVersion? {
        val cleaned = normalizeVersionTag(raw)
        if (cleaned.isBlank()) return null

        // Split pre-release / build metadata
        val withoutBuild = cleaned.substringBefore("+")
        val corePart = withoutBuild.substringBefore("-")
        val suffix = withoutBuild.substringAfter("-", "").takeIf { it.isNotBlank() }

        val match = Regex("""(\d+(?:\.\d+)*)""").find(corePart) ?: return null
        val nums = match.groupValues[1]
            .split(".")
            .mapNotNull { it.toIntOrNull() }
        if (nums.isEmpty()) return null

        return SemanticVersion(parts = nums, preReleaseSuffix = suffix)
    }

    /**
     * Returns true strictly when [remoteTagOrVersion] (or explicit [remoteVersionCode] when equal)
     * represents a newer version than the installed build.
     */
    fun isRemoteNewer(
        installedVersionName: String,
        installedVersionCode: Long,
        remoteTagOrVersion: String,
        remoteVersionCode: Int? = null
    ): Boolean {
        val remoteSem = parseSemanticVersion(remoteTagOrVersion)
        val installedSem = parseSemanticVersion(installedVersionName)

        if (remoteSem != null && installedSem != null) {
            val cmp = remoteSem.compareTo(installedSem)
            if (cmp > 0) return true
            if (cmp < 0) return false
            // Semantic versions equal: check optional versionCode only if strictly provided and greater
            if (remoteVersionCode != null && remoteVersionCode > 0) {
                return remoteVersionCode.toLong() > installedVersionCode
            }
            return false
        }

        if (remoteVersionCode != null && remoteVersionCode > 0) {
            return remoteVersionCode.toLong() > installedVersionCode
        }
        return false
    }
}
