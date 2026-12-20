package dev.vanshu.sway.data

import org.json.JSONArray
import org.json.JSONObject

/** Version written into every save. 1 = original format (free-text due labels), 2 = real due dates. */
internal const val STATE_FORMAT_VERSION = 2

private fun JSONObject.str(k: String, d: String = "") = optString(k, d)

internal fun SwayStore.toJsonString(): String {
    val o = JSONObject()
    o.put("v", STATE_FORMAT_VERSION)
    o.put("nextId", nextId)
    o.put("lastDay", lastDay)
    o.put("xpTotal", xpTotal)
    o.put("tasks", JSONArray().also { a ->
        tasks.forEach { a.put(JSONObject().put("id", it.id).put("title", it.title).put("date", it.dueDate)
            .put("priority", it.priority.name).put("done", it.completed)) }
    })
    o.put("habits", JSONArray().also { a ->
        habits.forEach { a.put(JSONObject().put("id", it.id).put("title", it.title).put("unit", it.unit)
            .put("target", it.target).put("progress", it.progress).put("streak", it.streakDays)
            .put("lastDone", it.lastDoneDate)) }
    })
    o.put("notes", JSONArray().also { a ->
        notes.forEach { a.put(JSONObject().put("id", it.id).put("title", it.title).put("body", it.body).put("pinned", it.pinned)) }
    })
    val s = settings
    o.put("settings", JSONObject().put("solidIcons", s.solidIcons).put("expressiveHeader", s.expressiveHeader)
        .put("bloom", s.bloomEnabled).put("dynamic", s.dynamicColor).put("font", s.fontPresetIndex)
        .put("amoled", s.amoled).put("labels", s.navbarLabels).put("speed", s.animationSpeed.toDouble()))
    val p = profile
    o.put("profile", JSONObject().put("name", p.name).put("bio", p.bio).put("avatar", p.avatarPath)
        .put("banner", p.bannerPath).put("border", p.borderId).put("shape", p.shapeId)
        .put("hero", p.heroShapeId).put("title", p.titleId))
    val st = stats
    o.put("stats", JSONObject().put("tc", st.tasksCreated).put("td", st.tasksCompleted).put("hd", st.highDone)
        .put("hc", st.habitsCreated).put("hp", st.habitCompletions).put("bs", st.bestStreak)
        .put("pd", st.perfectDays).put("nc", st.notesCreated).put("np", st.notesPinned)
        .put("ea", st.earlyActions).put("na", st.nightActions).put("wa", st.weekendActions)
        .put("fm", st.fontsMask).put("am", st.amoledUsed).put("sh", st.shared).put("be", st.borderEquipped))
    o.put("xpLog", JSONArray().also { a ->
        xpLog.forEach { d ->
            a.put(JSONObject().put("d", d.date).put("s", JSONObject().also { so -> d.sources.forEach { (k, v) -> so.put(k, v) } }))
        }
    })
    o.put("unlocked", JSONObject().also { u -> unlocked.forEach { (k, v) -> u.put(k, v) } })
    o.put("awarded", JSONArray(awarded.toList()))
    return o.toString()
}

/** Everything read from a save, held aside until the whole file has parsed successfully. */
private class ParsedState(
    val nextId: Long,
    val lastDay: String,
    val xpTotal: Long,
    val tasks: List<SwayTask>,
    val habits: List<SwayHabit>,
    val notes: List<SwayNote>,
    val settings: SwaySettings?,
    val profile: SwayProfile?,
    val stats: SwayStats?,
    val xpLog: List<XpDay>,
    val unlocked: Map<String, String>,
    val awarded: List<String>,
)

private fun parseState(json: String): ParsedState? = runCatching {
    val o = JSONObject(json)
    val version = o.optInt("v", 1)

    val tasks = mutableListOf<SwayTask>()
    o.optJSONArray("tasks")?.let { a ->
        for (i in 0 until a.length()) a.getJSONObject(i).let {
            val date = if (version >= 2 || it.has("date")) it.str("date") else migrateDueLabel(it.str("due"))
            tasks.add(
                SwayTask(
                    it.getLong("id"), it.str("title"), date,
                    runCatching { TaskPriority.valueOf(it.str("priority")) }.getOrDefault(TaskPriority.MEDIUM),
                    it.optBoolean("done"),
                ),
            )
        }
    }
    val habits = mutableListOf<SwayHabit>()
    o.optJSONArray("habits")?.let { a ->
        for (i in 0 until a.length()) a.getJSONObject(i).let {
            habits.add(
                SwayHabit(it.getLong("id"), it.str("title"), it.str("unit"), it.optInt("target", 1),
                    it.optInt("progress"), it.optInt("streak"), it.str("lastDone")),
            )
        }
    }
    val notes = mutableListOf<SwayNote>()
    o.optJSONArray("notes")?.let { a ->
        for (i in 0 until a.length()) a.getJSONObject(i).let {
            notes.add(SwayNote(it.getLong("id"), it.str("title"), it.str("body"), it.optBoolean("pinned")))
        }
    }
    val settings = o.optJSONObject("settings")?.let {
        val d = SwaySettings()
        SwaySettings(
            solidIcons = it.optBoolean("solidIcons", d.solidIcons),
            expressiveHeader = it.optBoolean("expressiveHeader", d.expressiveHeader),
            bloomEnabled = it.optBoolean("bloom", d.bloomEnabled),
            dynamicColor = it.optBoolean("dynamic", d.dynamicColor),
            fontPresetIndex = it.optInt("font", d.fontPresetIndex),
            amoled = it.optBoolean("amoled", d.amoled),
            navbarLabels = it.optBoolean("labels", d.navbarLabels),
            animationSpeed = it.optDouble("speed", d.animationSpeed.toDouble()).toFloat(),
        )
    }
    val profile = o.optJSONObject("profile")?.let {
        SwayProfile(it.str("name"), it.str("bio"), it.str("avatar"), it.str("banner"),
            it.str("border"), it.str("shape", "circle"), it.str("hero", "sunny"), it.str("title"))
    }
    val stats = o.optJSONObject("stats")?.let {
        SwayStats(it.optInt("tc"), it.optInt("td"), it.optInt("hd"), it.optInt("hc"), it.optInt("hp"),
            it.optInt("bs"), it.optInt("pd"), it.optInt("nc"), it.optInt("np"), it.optInt("ea"), it.optInt("na"),
            it.optInt("wa"), it.optInt("fm", 1), it.optInt("am"), it.optInt("sh"), it.optInt("be"))
    }
    val xpLog = mutableListOf<XpDay>()
    o.optJSONArray("xpLog")?.let { a ->
        for (i in 0 until a.length()) a.getJSONObject(i).let { d ->
            val so = d.optJSONObject("s")
            val m = mutableMapOf<String, Int>()
            so?.keys()?.forEach { k -> m[k] = so.optInt(k) }
            xpLog.add(XpDay(d.str("d"), m))
        }
    }
    val unlocked = mutableMapOf<String, String>()
    o.optJSONObject("unlocked")?.let { u -> u.keys().forEach { k -> unlocked[k] = u.optString(k) } }
    val awarded = mutableListOf<String>()
    o.optJSONArray("awarded")?.let { a -> for (i in 0 until a.length()) awarded.add(a.getString(i)) }

    ParsedState(
        nextId = o.optLong("nextId", 100L),
        lastDay = o.str("lastDay"),
        xpTotal = o.optLong("xpTotal", 0L),
        tasks = tasks, habits = habits, notes = notes,
        settings = settings, profile = profile, stats = stats,
        xpLog = xpLog, unlocked = unlocked, awarded = awarded,
    )
}.getOrNull()

/**
 * Loads a save into the store. The whole file is parsed first; the store is only touched when parsing
 * succeeded, so a damaged save can never leave it half empty. Returns false (store untouched) on failure.
 */
internal fun SwayStore.restoreFromJson(json: String): Boolean {
    val p = parseState(json) ?: return false
    nextId = p.nextId
    lastDay = p.lastDay
    xpTotal = p.xpTotal
    tasks.clear(); tasks.addAll(p.tasks)
    habits.clear(); habits.addAll(p.habits)
    notes.clear(); notes.addAll(p.notes)
    p.settings?.let { settings = it }
    p.profile?.let { profile = it }
    p.stats?.let { stats = it }
    xpLog.clear(); xpLog.addAll(p.xpLog)
    unlocked.clear(); unlocked.putAll(p.unlocked)
    awarded.clear(); awarded.addAll(p.awarded)
    return true
}
