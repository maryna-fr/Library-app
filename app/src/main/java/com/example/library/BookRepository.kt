package com.example.library

/** Сховище книг у пам'яті. У Л.р. 5 його буде замінено на базу даних Room. */
object BookRepository {
    private val items = SampleData.books.toMutableList()

    fun all(): List<Book> = items.toList()
    fun find(reg: Int): Book? = items.firstOrNull { it.regNumber == reg }
    fun exists(reg: Int): Boolean = items.any { it.regNumber == reg }
    fun nextRegNumber(): Int = (items.maxOfOrNull { it.regNumber } ?: 1000) + 1
    fun genres(): List<String> = items.map { it.genre }.distinct().sorted()

    fun add(book: Book) { items.add(book) }

    fun update(book: Book) {
        val i = items.indexOfFirst { it.regNumber == book.regNumber }
        if (i >= 0) items[i] = book
    }

    fun delete(reg: Int) { items.removeAll { it.regNumber == reg } }
}
