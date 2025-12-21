package com.example.start.shared.storage

import android.content.Context

object PrefsStore {
    private const val PREFS_NAME = "user_prefs"
    private const val KEY_ACADEMIC = "academic"
    private const val KEY_ACTIVITIES = "activities"
    private const val KEY_LEARNING = "learning"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveSet(ctx: Context, key: String, values: Set<String>) {
        prefs(ctx).edit().putStringSet(key, values).apply()
    }

    fun loadSet(ctx: Context, key: String): Set<String> {
        return prefs(ctx).getStringSet(key, emptySet()) ?: emptySet()
    }

    fun saveAcademic(ctx: Context, values: Set<String>) = saveSet(ctx, KEY_ACADEMIC, values)
    fun saveActivities(ctx: Context, values: Set<String>) = saveSet(ctx, KEY_ACTIVITIES, values)
    fun saveLearning(ctx: Context, values: Set<String>) = saveSet(ctx, KEY_LEARNING, values)

    fun loadAcademic(ctx: Context) = loadSet(ctx, KEY_ACADEMIC)
    fun loadActivities(ctx: Context) = loadSet(ctx, KEY_ACTIVITIES)
    fun loadLearning(ctx: Context) = loadSet(ctx, KEY_LEARNING)
}