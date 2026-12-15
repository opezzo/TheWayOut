package com.example.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Minimal key-value boolean backend used by [OfflineSessionPreferences] so session
 * migration, interrupted commits, and non-access of legacy save storage can be verified
 * deterministically in unit and Robolectric tests.
 */
interface SessionPrefsBackend {
    fun contains(key: String): Boolean
    fun getBoolean(key: String, defaultValue: Boolean): Boolean
    fun putBooleansSync(values: Map<String, Boolean>): Boolean
}

class SharedPreferencesSessionBackend(
    private val prefs: SharedPreferences,
) : SessionPrefsBackend {
    override fun contains(key: String): Boolean = prefs.contains(key)

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean =
        prefs.getBoolean(key, defaultValue)

    override fun putBooleansSync(values: Map<String, Boolean>): Boolean {
        val editor = prefs.edit()
        for ((key, value) in values) {
            editor.putBoolean(key, value)
        }
        return editor.commit()
    }
}

/**
 * Dedicated tiny preference store for offline session mode ("ranger_saga_session_prefs_v1").
 *
 * Isolation guarantees (Phase 1F-1):
 * - Avoids parsing the large offline save file ("ranger_saga_offline_save_v1.xml") on startup
 *   once session state has been initialized or migrated.
 * - Eliminates SharedPreferences lock / `.apply()` vs `.commit()` contention between session
 *   toggles and offline save persistence.
 * - Performs a one-time idempotent compatibility read from the legacy save preferences file
 *   ONLY when the dedicated session store has not yet been initialized.
 * - NEVER modifies, clears, or rewrites "ranger_saga_offline_save_v1" during migration or toggles.
 */
class OfflineSessionPreferences(
    private val sessionBackend: SessionPrefsBackend,
    private val legacyBackendProvider: () -> SessionPrefsBackend,
) {
    fun isOfflineSessionActive(): Boolean {
        if (sessionBackend.contains(KEY_OFFLINE_SESSION_ACTIVE)) {
            return sessionBackend.getBoolean(KEY_OFFLINE_SESSION_ACTIVE, false)
        }
        if (sessionBackend.getBoolean(KEY_MIGRATION_COMPLETED, false)) {
            return false
        }

        // One-time compatibility read from legacy "ranger_saga_offline_save_v1".
        // Legacy storage is strictly read-only here; we never mutate or clear it.
        val legacy = runCatching { legacyBackendProvider() }.getOrNull() ?: return false
        val hasLegacyKey = runCatching { legacy.contains(KEY_OFFLINE_SESSION_ACTIVE) }.getOrDefault(false)
        val resolved = if (hasLegacyKey) {
            runCatching { legacy.getBoolean(KEY_OFFLINE_SESSION_ACTIVE, false) }.getOrDefault(false)
        } else {
            false
        }

        // Persist into the new dedicated session store. If commit fails (interrupted migration),
        // we still return the accurately resolved value without throwing or touching legacy data,
        // and the next startup will safely retry migration.
        runCatching {
            sessionBackend.putBooleansSync(
                mapOf(
                    KEY_OFFLINE_SESSION_ACTIVE to resolved,
                    KEY_MIGRATION_COMPLETED to true,
                ),
            )
        }
        return resolved
    }

    fun setOfflineSessionActive(active: Boolean): Boolean {
        return runCatching {
            sessionBackend.putBooleansSync(
                mapOf(
                    KEY_OFFLINE_SESSION_ACTIVE to active,
                    KEY_MIGRATION_COMPLETED to true,
                ),
            )
        }.getOrDefault(false)
    }

    companion object {
        const val SESSION_PREFS_NAME = "ranger_saga_session_prefs_v1"
        const val KEY_OFFLINE_SESSION_ACTIVE = OfflineSaveKeys.KEY_OFFLINE_SESSION_ACTIVE
        const val KEY_MIGRATION_COMPLETED = "offline_session_migrated_v1"

        fun forContext(context: Context): OfflineSessionPreferences {
            val appContext = context.applicationContext
            val sessionPrefs = appContext.getSharedPreferences(SESSION_PREFS_NAME, Context.MODE_PRIVATE)
            return OfflineSessionPreferences(
                sessionBackend = SharedPreferencesSessionBackend(sessionPrefs),
                legacyBackendProvider = {
                    val legacyPrefs = appContext.getSharedPreferences(
                        OfflineSaveKeys.PREFS_NAME,
                        Context.MODE_PRIVATE,
                    )
                    SharedPreferencesSessionBackend(legacyPrefs)
                },
            )
        }

        fun isOfflineSessionActive(context: Context): Boolean =
            forContext(context).isOfflineSessionActive()

        fun setOfflineSessionActive(context: Context, active: Boolean): Boolean =
            forContext(context).setOfflineSessionActive(active)
    }
}
