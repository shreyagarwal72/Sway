package dev.vanshu.sway.data

import org.json.JSONArray
import org.json.JSONObject

private fun JSONObject.str(k: String, d: String = "") = optString(k, d)

internal fun SwayStore.toJsonString(): String {
    val o = JSONObject()
    o.put("nextId", nextId)
    o.put("lastDay", lastDay)
    o.put("xpTotal", xpTotal)
    o.put("tasks", JSONArray().also { a ->
        tasks.forEach { a.put(JSONObject().put("id", it.id).put("title", it.title).put("due", it.dueLabel)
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

internal fun SwayStore.restoreFromJson(json: String) {
    val o = runCatching { JSONObject(json) }.getOrNull() ?: return
    runCatching {
        nextId = o.optLong("nextId", 100L)
        lastDay = o.str("lastDay")
        xpTotal = o.optLong("xpTotal", 0L)
        tasks.clear(); habits.clear(); notes.clear(); xpLog.clear(); unlocked.clear(); awarded.clear()
        o.optJSONArray("tasks")?.let { a ->
            for (i in 0 until a.length()) a.getJSONObject(i).let {
                tasks.add(SwayTask(it.getLong("id"), it.str("title"), it.str("due", "Today"),
                    runCatching { TaskPriority.valueOf(it.str("priority")) }.getOrDefault(TaskPriority.MEDIUM),
                    it.optBoolean("done")))
            }
        }
        o.optJSONArray("habits")?.let { a ->
            for (i in 0 until a.length()) a.getJSONObject(i).let {
                habits.add(SwayHabit(it.getLong("id"), it.str("title"), it.str("unit"), it.optInt("target", 1),
                    it.optInt("progress"), it.optInt("streak"), it.str("lastDone")))
            }
        }
        o.optJSONArray("notes")?.let { a ->
            for (i in 0 until a.length()) a.getJSONObject(i).let {
                notes.add(SwayNote(it.getLong("id"), it.str("title"), it.str("body"), it.optBoolean("pinned")))
            }
        }
        o.optJSONObject("settings")?.let {
            val d = SwaySettings()
            settings = SwaySettings(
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
        o.optJSONObject("profile")?.let {
            profile = SwayProfile(it.str("name"), it.str("bio"), it.str("avatar"), it.str("banner"),
                it.str("border"), it.str("shape", "circle"), it.str("hero", "sunny"), it.str("title"))
        }
        o.optJSONObject("stats")?.let {
            stats = SwayStats(it.optInt("tc"), it.optInt("td"), it.optInt("hd"), it.optInt("hc"), it.optInt("hp"),
                it.optInt("bs"), it.optInt("pd"), it.optInt("nc"), it.optInt("np"), it.optInt("ea"), it.optInt("na"),
                it.optInt("wa"), it.optInt("fm", 1), it.optInt("am"), it.optInt("sh"), it.optInt("be"))
        }
        o.optJSONArray("xpLog")?.let { a ->
            for (i in 0 until a.length()) a.getJSONObject(i).let { d ->
                val so = d.optJSONObject("s")
                val m = mutableMapOf<String, Int>()
                so?.keys()?.forEach { k -> m[k] = so.optInt(k) }
                xpLog.add(XpDay(d.str("d"), m))
            }
        }
        o.optJSONObject("unlocked")?.let { u -> u.keys().forEach { k -> unlocked[k] = u.optString(k) } }
        o.optJSONArray("awarded")?.let { a -> for (i in 0 until a.length()) awarded.add(a.getString(i)) }
    }
}
