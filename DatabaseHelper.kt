package com.example.crudmahasiswasqlite

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "db_mahasiswa"
        private const val DATABASE_VERSION = 2
        private const val TABLE_NAME = "mahasiswa"
        private const val COL_ID = "id"
        private const val COL_NAMA = "nama"
        private const val COL_NIM = "nim"
        private const val COL_PRODI = "prodi"
        private const val COL_EMAIL = "email"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_NAME (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAMA TEXT NOT NULL,
                $COL_NIM TEXT NOT NULL UNIQUE,
                $COL_PRODI TEXT NOT NULL,
                $COL_EMAIL TEXT NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    fun insertMahasiswa(mahasiswa: Mahasiswa): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_NAMA, mahasiswa.nama)
            put(COL_NIM, mahasiswa.nim)
            put(COL_PRODI, mahasiswa.prodi)
            put(COL_EMAIL, mahasiswa.email)
        }
        return db.insert(TABLE_NAME, null, values)
    }

    fun getAllMahasiswa(): MutableList<Mahasiswa> {
        val list = mutableListOf<Mahasiswa>()
        val db = readableDatabase
        val cursor: Cursor = db.rawQuery("SELECT * FROM $TABLE_NAME ORDER BY $COL_ID ASC", null)
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Mahasiswa(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        nama = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAMA)),
                        nim = cursor.getString(cursor.getColumnIndexOrThrow(COL_NIM)),
                        prodi = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODI)),
                        email = cursor.getString(cursor.getColumnIndexOrThrow(COL_EMAIL))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun updateMahasiswa(mahasiswa: Mahasiswa): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_NAMA, mahasiswa.nama)
            put(COL_NIM, mahasiswa.nim)
            put(COL_PRODI, mahasiswa.prodi)
            put(COL_EMAIL, mahasiswa.email)
        }
        return db.update(TABLE_NAME, values, "$COL_ID=?", arrayOf(mahasiswa.id.toString()))
    }

    fun deleteMahasiswa(id: Int): Int {
        val db = writableDatabase
        return db.delete(TABLE_NAME, "$COL_ID=?", arrayOf(id.toString()))
    }

    fun searchMahasiswa(keyword: String): MutableList<Mahasiswa> {
        val list = mutableListOf<Mahasiswa>()
        val db = readableDatabase
        val query = "SELECT * FROM $TABLE_NAME WHERE $COL_NAMA LIKE ? OR $COL_NIM LIKE ? ORDER BY $COL_ID ASC"
        val filter = "%$keyword%"
        val cursor = db.rawQuery(query, arrayOf(filter, filter))

        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Mahasiswa(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        nama = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAMA)),
                        nim = cursor.getString(cursor.getColumnIndexOrThrow(COL_NIM)),
                        prodi = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODI)),
                        email = cursor.getString(cursor.getColumnIndexOrThrow(COL_EMAIL))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun isNimExists(nim: String, excludeId: Int? = null): Boolean {
        val db = readableDatabase
        val query = if (excludeId == null) {
            "SELECT * FROM $TABLE_NAME WHERE $COL_NIM = ?"
        } else {
            "SELECT * FROM $TABLE_NAME WHERE $COL_NIM = ? AND $COL_ID != ?"
        }
        val args = if (excludeId == null) arrayOf(nim) else arrayOf(nim, excludeId.toString())
        val cursor = db.rawQuery(query, args)
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }
}
