package com.example.gpsmapcamera.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/** Remembers where each photo and video was taken, so the gallery can group them by place. */
class MediaLocationIndex(context: Context) {

    class Entry(val latitude: Double?, val longitude: Double?, val place: String)

    private val helper = object : SQLiteOpenHelper(context.applicationContext, "media_locations.db", null, 1) {
        override fun onCreate(db: SQLiteDatabase) = db.execSQL(
            "CREATE TABLE media (media_key TEXT PRIMARY KEY, latitude REAL, longitude REAL, place TEXT NOT NULL)"
        )

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
    }

    fun put(key: String, entry: Entry) {
        helper.writableDatabase.insertWithOnConflict(
            "media",
            null,
            ContentValues().apply {
                put("media_key", key)
                put("latitude", entry.latitude)
                put("longitude", entry.longitude)
                put("place", entry.place)
            },
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun remove(key: String) {
        helper.writableDatabase.delete("media", "media_key = ?", arrayOf(key))
    }

    fun readAll(): Map<String, Entry> =
        helper.readableDatabase.query("media", null, null, null, null, null, null).use { cursor ->
            val key = cursor.getColumnIndexOrThrow("media_key")
            val lat = cursor.getColumnIndexOrThrow("latitude")
            val lng = cursor.getColumnIndexOrThrow("longitude")
            val place = cursor.getColumnIndexOrThrow("place")
            buildMap {
                while (cursor.moveToNext()) {
                    put(
                        cursor.getString(key),
                        Entry(
                            if (cursor.isNull(lat)) null else cursor.getDouble(lat),
                            if (cursor.isNull(lng)) null else cursor.getDouble(lng),
                            cursor.getString(place)
                        )
                    )
                }
            }
        }
}
