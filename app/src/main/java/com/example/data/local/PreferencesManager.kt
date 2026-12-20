package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppointmentBooking
import com.example.data.model.BookingStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "gullygroom_prefs")

class PreferencesManager(private val context: Context) {
    private object Keys {
        val SELECTED_CITY_ID = stringPreferencesKey("selected_city_id")
        val SAVED_SALON_IDS = stringSetPreferencesKey("saved_salon_ids")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val ONBOARDING_SEEN = booleanPreferencesKey("onboarding_seen")
        val RECENT_SEARCHES = stringSetPreferencesKey("recent_searches")
        val BOOKINGS_JSON = stringPreferencesKey("bookings_json")
    }

    val selectedCityId: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.SELECTED_CITY_ID] ?: "jabalpur"
    }

    val savedSalonIds: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.SAVED_SALON_IDS] ?: setOf("salon_papermind")
    }

    val reducedMotion: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.REDUCED_MOTION] ?: false
    }

    val onboardingSeen: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.ONBOARDING_SEEN] ?: false
    }

    val recentSearches: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.RECENT_SEARCHES] ?: emptySet()
    }

    val bookings: Flow<List<AppointmentBooking>> = context.dataStore.data.map { prefs ->
        decodeBookings(prefs[Keys.BOOKINGS_JSON])
    }

    suspend fun setSelectedCity(cityId: String) {
        context.dataStore.edit { it[Keys.SELECTED_CITY_ID] = cityId }
    }

    suspend fun toggleSavedSalon(salonId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.SAVED_SALON_IDS] ?: setOf("salon_papermind")
            prefs[Keys.SAVED_SALON_IDS] = if (salonId in current) current - salonId else current + salonId
        }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun markOnboardingSeen() {
        context.dataStore.edit { it[Keys.ONBOARDING_SEEN] = true }
    }

    suspend fun addRecentSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.RECENT_SEARCHES] ?: emptySet()).toMutableList()
            current.remove(trimmed)
            current.add(0, trimmed)
            prefs[Keys.RECENT_SEARCHES] = current.take(5).toSet()
        }
    }

    suspend fun saveBookings(list: List<AppointmentBooking>) {
        context.dataStore.edit { prefs ->
            prefs[Keys.BOOKINGS_JSON] = encodeBookings(list)
        }
    }

    private fun encodeBookings(list: List<AppointmentBooking>): String {
        val array = JSONArray()
        list.forEach { b ->
            val obj = JSONObject().apply {
                put("id", b.id)
                put("salonId", b.salonId)
                put("salonName", b.salonName)
                put("salonArea", b.salonArea)
                put("salonCity", b.salonCity)
                put("salonAddress", b.salonAddress)
                put("salonPhone", b.salonPhone)
                put("salonLatitude", b.salonLatitude)
                put("salonLongitude", b.salonLongitude)
                put("serviceIds", JSONArray(b.serviceIds))
                put("serviceNames", JSONArray(b.serviceNames))
                put("dateIso", b.dateIso)
                put("dateLabel", b.dateLabel)
                put("timeSlot", b.timeSlot)
                put("totalPriceInr", b.totalPriceInr)
                put("totalDurationMinutes", b.totalDurationMinutes)
                put("customerName", b.customerName)
                put("customerPhone", b.customerPhone)
                put("notes", b.notes)
                put("status", b.status.name)
                put("createdAtMillis", b.createdAtMillis)
            }
            array.put(obj)
        }
        return array.toString()
    }

    private fun decodeBookings(json: String?): List<AppointmentBooking> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val o = array.getJSONObject(i)
                    val sIds = o.optJSONArray("serviceIds")?.let { arr ->
                        List(arr.length()) { idx -> arr.optString(idx) }
                    } ?: emptyList()
                    val sNames = o.optJSONArray("serviceNames")?.let { arr ->
                        List(arr.length()) { idx -> arr.optString(idx) }
                    } ?: emptyList()
                    add(
                        AppointmentBooking(
                            id = o.getString("id"),
                            salonId = o.getString("salonId"),
                            salonName = o.getString("salonName"),
                            salonArea = o.optString("salonArea"),
                            salonCity = o.optString("salonCity"),
                            salonAddress = o.optString("salonAddress"),
                            salonPhone = o.optString("salonPhone"),
                            salonLatitude = o.optDouble("salonLatitude", 23.1686),
                            salonLongitude = o.optDouble("salonLongitude", 79.9339),
                            serviceIds = sIds,
                            serviceNames = sNames,
                            dateIso = o.getString("dateIso"),
                            dateLabel = o.getString("dateLabel"),
                            timeSlot = o.getString("timeSlot"),
                            totalPriceInr = o.optInt("totalPriceInr", 0),
                            totalDurationMinutes = o.optInt("totalDurationMinutes", 0),
                            customerName = o.optString("customerName"),
                            customerPhone = o.optString("customerPhone"),
                            notes = o.optString("notes"),
                            status = runCatching {
                                BookingStatus.valueOf(o.optString("status", BookingStatus.CONFIRMED.name))
                            }.getOrDefault(BookingStatus.CONFIRMED),
                            createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis()),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
