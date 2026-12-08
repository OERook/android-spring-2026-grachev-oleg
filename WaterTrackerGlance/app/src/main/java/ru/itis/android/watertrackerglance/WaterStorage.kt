package ru.itis.android.watertrackerglance

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.waterDataStore by preferencesDataStore(name = "water_tracker_prefs")

object WaterStorage {
    const val DAILY_GOAL_ML = 2000
    const val STEP_ML = 250

    private val WATER_ML_KEY = intPreferencesKey("water_ml")

    fun waterFlow(context: Context): Flow<Int> =
        context.applicationContext.waterDataStore.data.map { prefs ->
            prefs[WATER_ML_KEY] ?: 0
        }

    suspend fun getWater(context: Context): Int = waterFlow(context).first()

    suspend fun addWater(context: Context, amount: Int = STEP_ML) {
        context.applicationContext.waterDataStore.edit { prefs ->
            val current = prefs[WATER_ML_KEY] ?: 0
            prefs[WATER_ML_KEY] = current + amount
        }
        WaterWidget().updateAll(context.applicationContext)
    }

    suspend fun reset(context: Context) {
        context.applicationContext.waterDataStore.edit { prefs ->
            prefs[WATER_ML_KEY] = 0
        }
        WaterWidget().updateAll(context.applicationContext)
    }
}