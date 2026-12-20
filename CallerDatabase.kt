
package com.callerid.offline

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class CallerEntry(
    val phone: String,
    val name: String,
    val category: String
)

class CallerDatabase(context: Context) :
    SQLiteOpenHelper(context, "callers.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE callers (
                phone TEXT PRIMARY KEY NOT NULL,
                name TEXT NOT NULL,
                category TEXT NOT NULL
            )"""
        )
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {}

    fun find(phone: String): CallerEntry? {
        val normalized = PhoneNumber.normalize(phone)

        if (normalized.isBlank()) return null

        readableDatabase.rawQuery(
            "SELECT phone, name, category FROM callers WHERE phone = ? LIMIT 1",
            arrayOf(normalized)
        ).use { cursor ->

            if (!cursor.moveToFirst()) return null

            return CallerEntry(
                cursor.getString(0),
                cursor.getString(1),
                cursor.getString(2)
            )
        }
    }

    fun upsert(entry: CallerEntry) {
        val normalized = PhoneNumber.normalize(entry.phone)

        if (normalized.isBlank() || entry.name.isBlank()) return

        writableDatabase.execSQL(
            "INSERT OR REPLACE INTO callers VALUES (?, ?, ?)",
            arrayOf(normalized, entry.name.trim(), entry.category.trim())
        )
    }

    fun count(): Int {
        readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM callers",
            null
        ).use {
            return if (it.moveToFirst()) it.getInt(0) else 0
        }
    }
}
