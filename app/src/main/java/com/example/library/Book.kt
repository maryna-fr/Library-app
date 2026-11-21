package com.example.library

/** Реєстраційна картка книги (варіант 13). */
data class Book(
    val regNumber: Int,        // Реєстраційний номер
    val title: String,         // Назва
    val author: String,        // Автор (Прізвище І.П.)
    val place: String,         // Місце видання
    val publisher: String,     // Видавництво
    val year: Int,             // Рік видання
    val pages: Int,            // Кількість сторінок
    val genre: String,         // Жанр
    val about: String,         // Про книгу
    val aboutAuthor: String    // Про автора
)
