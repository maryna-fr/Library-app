package com.example.library

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Вбудована база даних SQLite (файл library.db у пам'яті застосунку).
 * Таблиця books — реєстраційні картки книг. При першому запуску
 * заповнюється початковими даними з SampleData.
 */
class LibraryDbHelper(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE (
                reg_number   INTEGER PRIMARY KEY,
                title        TEXT NOT NULL,
                author       TEXT NOT NULL,
                place        TEXT NOT NULL,
                publisher    TEXT NOT NULL,
                year         INTEGER NOT NULL,
                pages        INTEGER NOT NULL,
                genre        TEXT NOT NULL,
                about        TEXT NOT NULL,
                about_author TEXT NOT NULL
            )
            """.trimIndent()
        )
        SampleData.books.forEach { db.insert(TABLE, null, it.toValues()) }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE")
        onCreate(db)
    }

    // ---------- Запис ----------

    /** Додає картку книги. Повертає false, якщо такий реєстраційний номер уже є. */
    fun insert(book: Book): Boolean =
        writableDatabase.insert(TABLE, null, book.toValues()) != -1L

    fun update(book: Book) {
        writableDatabase.update(TABLE, book.toValues(), "reg_number = ?", arrayOf(book.regNumber.toString()))
    }

    fun delete(reg: Int) {
        writableDatabase.delete(TABLE, "reg_number = ?", arrayOf(reg.toString()))
    }

    /** Наступний вільний реєстраційний номер (для форми з Л.р. 4). */
    fun nextRegNumber(): Int =
        readableDatabase.rawQuery("SELECT COALESCE(MAX(reg_number), 1000) + 1 FROM $TABLE", null)
            .use { if (it.moveToFirst()) it.getInt(0) else 1001 }

    // ---------- Читання ----------

    fun getAll(): List<Book> =
        readableDatabase.query(TABLE, null, null, null, null, null, "reg_number")
            .use { c -> buildList { while (c.moveToNext()) add(c.toBook()) } }

    fun find(reg: Int): Book? =
        readableDatabase.query(TABLE, null, "reg_number = ?", arrayOf(reg.toString()), null, null, null)
            .use { if (it.moveToFirst()) it.toBook() else null }

    fun getGenres(): List<String> =
        readableDatabase.rawQuery("SELECT DISTINCT genre FROM $TABLE ORDER BY genre", null)
            .use { c -> buildList { while (c.moveToNext()) add(c.getString(0)) } }

    fun count(): Int =
        readableDatabase.rawQuery("SELECT COUNT(*) FROM $TABLE", null)
            .use { if (it.moveToFirst()) it.getInt(0) else 0 }

    // ---------- Статистика для діаграм ----------

    /** Кількість книг за жанрами (від найбільшої до найменшої). */
    fun countByGenre(): List<Pair<String, Int>> = groupCount("genre", "COUNT(*) DESC, genre")

    /** Кількість книг за роками видання (за зростанням року). */
    fun countByYear(): List<Pair<String, Int>> = groupCount("year", "year")

    /** Кількість книг за місцем видання. */
    fun countByPlace(): List<Pair<String, Int>> = groupCount("place", "COUNT(*) DESC, place")

    // column і orderBy — лише внутрішні константи вище, не ввід користувача.
    private fun groupCount(column: String, orderBy: String): List<Pair<String, Int>> =
        readableDatabase.rawQuery(
            "SELECT $column, COUNT(*) FROM $TABLE GROUP BY $column ORDER BY $orderBy", null
        ).use { c -> buildList { while (c.moveToNext()) add(c.getString(0) to c.getInt(1)) } }

    // ---------- Перетворення ----------

    private fun Book.toValues() = ContentValues().apply {
        put("reg_number", regNumber)
        put("title", title)
        put("author", author)
        put("place", place)
        put("publisher", publisher)
        put("year", year)
        put("pages", pages)
        put("genre", genre)
        put("about", about)
        put("about_author", aboutAuthor)
    }

    private fun Cursor.toBook() = Book(
        regNumber = getInt(getColumnIndexOrThrow("reg_number")),
        title = getString(getColumnIndexOrThrow("title")),
        author = getString(getColumnIndexOrThrow("author")),
        place = getString(getColumnIndexOrThrow("place")),
        publisher = getString(getColumnIndexOrThrow("publisher")),
        year = getInt(getColumnIndexOrThrow("year")),
        pages = getInt(getColumnIndexOrThrow("pages")),
        genre = getString(getColumnIndexOrThrow("genre")),
        about = getString(getColumnIndexOrThrow("about")),
        aboutAuthor = getString(getColumnIndexOrThrow("about_author"))
    )

    companion object {
        private const val DB_NAME = "library.db"
        private const val DB_VERSION = 1
        private const val TABLE = "books"
    }
}
