package com.example.library

import android.content.Context

/**
 * Сховище книг. У Л.р. 4 це був список у пам'яті, у Л.р. 5 дані зберігаються
 * у вбудованій базі SQLite (LibraryDbHelper). Публічний інтерфейс не змінився,
 * тому вікна з Л.р. 4 працюють без змін.
 */
object BookRepository {
    private lateinit var db: LibraryDbHelper

    /** Викликається з LoggingActivity.onCreate; повторні виклики безпечні. */
    fun init(context: Context) {
        if (!::db.isInitialized) db = LibraryDbHelper(context)
    }

    fun all(): List<Book> = db.getAll()
    fun find(reg: Int): Book? = db.find(reg)
    fun exists(reg: Int): Boolean = db.find(reg) != null
    fun nextRegNumber(): Int = db.nextRegNumber()
    fun genres(): List<String> = db.getGenres()
    fun count(): Int = db.count()

    fun add(book: Book) { db.insert(book) }
    fun update(book: Book) = db.update(book)
    fun delete(reg: Int) = db.delete(reg)

    // Статистика для діаграм (запити GROUP BY)
    fun countByGenre() = db.countByGenre()
    fun countByYear() = db.countByYear()
    fun countByPlace() = db.countByPlace()
}
