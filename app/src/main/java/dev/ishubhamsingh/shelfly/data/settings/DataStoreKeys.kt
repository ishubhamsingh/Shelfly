package dev.ishubhamsingh.shelfly.data.settings

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

object DataStoreKeys {
    val LEAD_TIME_DAYS    = intPreferencesKey("lead_time_days")
    val DYNAMIC_COLOR     = booleanPreferencesKey("dynamic_color")
    val QUIET_HOURS       = booleanPreferencesKey("quiet_hours")
    val ONBOARDING_DONE   = booleanPreferencesKey("onboarding_done")
    val NOTIF_GROUPED     = booleanPreferencesKey("notif_grouped")

    // Gemma model lifecycle
    val MODEL_FILE_PATH       = stringPreferencesKey("gemma_model_path")
    val MODEL_VERSION         = stringPreferencesKey("gemma_model_version")
    val MODEL_DOWNLOAD_URL    = stringPreferencesKey("gemma_download_url")
    // Size in bytes of the last download the worker verified as complete
    val MODEL_COMPLETE_BYTES  = longPreferencesKey("gemma_model_complete_bytes")

    // Paused download — persisted so the progress bar survives process death
    val PAUSED_DOWNLOADED_BYTES = longPreferencesKey("gemma_paused_downloaded")
    val PAUSED_TOTAL_BYTES      = longPreferencesKey("gemma_paused_total")
}
