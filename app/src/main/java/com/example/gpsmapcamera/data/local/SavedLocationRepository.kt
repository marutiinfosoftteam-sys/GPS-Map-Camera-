package com.example.gpsmapcamera.data.local

import com.example.gpsmapcamera.data.analytics.AppAnalytics
import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.gpsmapcamera.data.model.MapStyleType
import com.example.gpsmapcamera.data.model.SavedLocation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class SavedLocationRepository(context: Context) {

    private val dbHelper = DbHelper(context.applicationContext)
    private val _locations = MutableStateFlow<List<SavedLocation>>(emptyList())
    val locations: Flow<List<SavedLocation>> = _locations.asStateFlow()

    private val _loaded = MutableStateFlow(false)
    /** False until the saved addresses were read once. */
    val loaded: StateFlow<Boolean> = _loaded.asStateFlow()

    suspend fun refresh() = withContext(Dispatchers.IO) {
        _locations.value = readAllSync()
        _loaded.value = true
    }

    suspend fun getById(id: Long): SavedLocation? = withContext(Dispatchers.IO) {
        readAllSync().firstOrNull { it.id == id }
    }

    suspend fun upsert(location: SavedLocation): Long = withContext(Dispatchers.IO) {
        AppAnalytics.log("address_saved", "is_new" to (location.id <= 0L))
        val now = System.currentTimeMillis()
        val values = ContentValues().apply {
            put(COL_TITLE, location.title.trim())
            put(COL_LAT, location.latitude)
            put(COL_LNG, location.longitude)
            put(COL_RADIUS, location.radiusMeters)
            put(COL_LINE1, location.line1.trim())
            put(COL_LINE2, location.line2.trim())
            put(COL_LINE3, location.line3.trim())
            put(COL_MAP_TYPE, location.mapType.name)
            putPlace(location)
            put(COL_UPDATED_AT, now)
        }
        val db = dbHelper.writableDatabase
        val resultId = if (location.id > 0L) {
            db.update(TABLE_LOCATIONS, values, "$COL_ID = ?", arrayOf(location.id.toString()))
            location.id
        } else {
            values.put(COL_CREATED_AT, now)
            db.insert(TABLE_LOCATIONS, null, values)
        }
        _locations.value = readAllSync()
        resultId
    }

    suspend fun insertAll(items: List<SavedLocation>): Int = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        var count = 0
        db.beginTransaction()
        try {
            val now = System.currentTimeMillis()
            for (loc in items) {
                val values = ContentValues().apply {
                    put(COL_TITLE, loc.title.trim())
                    put(COL_LAT, loc.latitude)
                    put(COL_LNG, loc.longitude)
                    put(COL_RADIUS, loc.radiusMeters)
                    put(COL_LINE1, loc.line1.trim())
                    put(COL_LINE2, loc.line2.trim())
                    put(COL_LINE3, loc.line3.trim())
                    put(COL_MAP_TYPE, loc.mapType.name)
                    putPlace(loc)
                    put(COL_CREATED_AT, loc.createdAt.takeIf { it > 0 } ?: now)
                    put(COL_UPDATED_AT, now)
                }
                if (db.insert(TABLE_LOCATIONS, null, values) > 0) count++
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        _locations.value = readAllSync()
        count
    }

    suspend fun delete(id: Long) = withContext(Dispatchers.IO) {
        AppAnalytics.log("address_deleted")
        dbHelper.writableDatabase.delete(TABLE_LOCATIONS, "$COL_ID = ?", arrayOf(id.toString()))
        _locations.value = readAllSync()
    }

    private fun readAllSync(): List<SavedLocation> {
        val result = mutableListOf<SavedLocation>()
        dbHelper.readableDatabase.query(
            TABLE_LOCATIONS,
            null,
            null,
            null,
            null,
            null,
            "$COL_UPDATED_AT DESC"
        ).use { cursor ->
            val idxId = cursor.getColumnIndexOrThrow(COL_ID)
            val idxTitle = cursor.getColumnIndexOrThrow(COL_TITLE)
            val idxLat = cursor.getColumnIndexOrThrow(COL_LAT)
            val idxLng = cursor.getColumnIndexOrThrow(COL_LNG)
            val idxRadius = cursor.getColumnIndexOrThrow(COL_RADIUS)
            val idxL1 = cursor.getColumnIndexOrThrow(COL_LINE1)
            val idxL2 = cursor.getColumnIndexOrThrow(COL_LINE2)
            val idxL3 = cursor.getColumnIndexOrThrow(COL_LINE3)
            val idxMap = cursor.getColumnIndexOrThrow(COL_MAP_TYPE)
            val idxCreated = cursor.getColumnIndexOrThrow(COL_CREATED_AT)
            val idxUpdated = cursor.getColumnIndexOrThrow(COL_UPDATED_AT)
            val idxCity = cursor.getColumnIndexOrThrow(COL_CITY)
            val idxState = cursor.getColumnIndexOrThrow(COL_STATE)
            val idxCountry = cursor.getColumnIndexOrThrow(COL_COUNTRY)
            val idxCountryCode = cursor.getColumnIndexOrThrow(COL_COUNTRY_CODE)
            val idxPostal = cursor.getColumnIndexOrThrow(COL_POSTAL_CODE)
            while (cursor.moveToNext()) {
                result.add(
                    SavedLocation(
                        id = cursor.getLong(idxId),
                        title = cursor.getString(idxTitle),
                        latitude = cursor.getDouble(idxLat),
                        longitude = cursor.getDouble(idxLng),
                        radiusMeters = cursor.getInt(idxRadius),
                        line1 = cursor.getString(idxL1),
                        line2 = cursor.getString(idxL2),
                        line3 = cursor.getString(idxL3),
                        mapType = runCatching {
                            MapStyleType.valueOf(cursor.getString(idxMap))
                        }.getOrDefault(MapStyleType.NORMAL),
                        createdAt = cursor.getLong(idxCreated),
                        updatedAt = cursor.getLong(idxUpdated),
                        city = cursor.getString(idxCity).orEmpty(),
                        state = cursor.getString(idxState).orEmpty(),
                        country = cursor.getString(idxCountry).orEmpty(),
                        countryCode = cursor.getString(idxCountryCode).orEmpty(),
                        postalCode = cursor.getString(idxPostal).orEmpty()
                    )
                )
            }
        }
        return result
    }

    private class DbHelper(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {
        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE $TABLE_LOCATIONS (
                    $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                    $COL_TITLE TEXT NOT NULL,
                    $COL_LAT REAL NOT NULL,
                    $COL_LNG REAL NOT NULL,
                    $COL_RADIUS INTEGER NOT NULL DEFAULT 100,
                    $COL_LINE1 TEXT NOT NULL,
                    $COL_LINE2 TEXT NOT NULL,
                    $COL_LINE3 TEXT NOT NULL,
                    $COL_MAP_TYPE TEXT NOT NULL DEFAULT 'NORMAL',
                    $COL_CREATED_AT INTEGER NOT NULL,
                    $COL_UPDATED_AT INTEGER NOT NULL
                )
                """.trimIndent()
            )
            addPlaceColumns(db)
        }

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
            if (oldVersion < 2) addPlaceColumns(db)
        }

        // Version 2: city, state and country are kept apart from the editable address.
        private fun addPlaceColumns(db: SQLiteDatabase) {
            for (column in listOf(COL_CITY, COL_STATE, COL_COUNTRY, COL_COUNTRY_CODE, COL_POSTAL_CODE)) {
                db.execSQL("ALTER TABLE $TABLE_LOCATIONS ADD COLUMN $column TEXT NOT NULL DEFAULT ''")
            }
        }
    }

    private fun ContentValues.putPlace(location: SavedLocation) {
        put(COL_CITY, location.city.trim())
        put(COL_STATE, location.state.trim())
        put(COL_COUNTRY, location.country.trim())
        put(COL_COUNTRY_CODE, location.countryCode.trim())
        put(COL_POSTAL_CODE, location.postalCode.trim())
    }

    companion object {
        private const val DB_NAME = "gps_map_camera.db"
        private const val DB_VERSION = 2
        private const val TABLE_LOCATIONS = "saved_locations"
        private const val COL_ID = "id"
        private const val COL_TITLE = "title"
        private const val COL_LAT = "latitude"
        private const val COL_LNG = "longitude"
        private const val COL_RADIUS = "radius_meters"
        private const val COL_LINE1 = "line1"
        private const val COL_LINE2 = "line2"
        private const val COL_LINE3 = "line3"
        private const val COL_MAP_TYPE = "map_type"
        private const val COL_CREATED_AT = "created_at"
        private const val COL_UPDATED_AT = "updated_at"
        private const val COL_CITY = "city"
        private const val COL_STATE = "state"
        private const val COL_COUNTRY = "country"
        private const val COL_COUNTRY_CODE = "country_code"
        private const val COL_POSTAL_CODE = "postal_code"
    }
}
