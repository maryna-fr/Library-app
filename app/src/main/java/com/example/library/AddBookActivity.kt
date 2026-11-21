package com.example.library

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import java.util.Calendar

/** Реєстраційна картка: додавання нової книги або редагування існуючої. */
class AddBookActivity : LoggingActivity() {

    companion object {
        const val EXTRA_REG = "reg_number"          // вхід: номер книги для редагування
        const val EXTRA_RESULT_REG = "result_reg"   // вихід: номер збереженої книги
    }

    private var editReg = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_book)

        editReg = intent.getIntExtra(EXTRA_REG, -1)
        val editing = editReg != -1

        findViewById<TextView>(R.id.tvFormTitle).setText(
            if (editing) R.string.form_title_edit else R.string.form_title_add
        )

        val genreView = findViewById<AutoCompleteTextView>(R.id.etGenre)
        genreView.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, BookRepository.genres())
        )
        genreView.threshold = 0
        genreView.setOnClickListener { genreView.showDropDown() }

        val regField = findViewById<EditText>(R.id.etReg)
        if (editing) {
            regField.isEnabled = false // реєстраційний номер не змінюється
            // Під час повороту екрана текст відновлюють самі поля, тому заповнюємо лише при першому запуску.
            if (savedInstanceState == null) fill(BookRepository.find(editReg))
        } else if (savedInstanceState == null) {
            regField.setText(BookRepository.nextRegNumber().toString())
        }

        findViewById<Button>(R.id.btnSave).setOnClickListener { save() }
        findViewById<Button>(R.id.btnCancel).setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }
    }

    private fun fill(b: Book?) {
        if (b == null) { finish(); return }
        set(R.id.etReg, b.regNumber.toString())
        set(R.id.etTitle, b.title)
        set(R.id.etAuthor, b.author)
        set(R.id.etPlace, b.place)
        set(R.id.etPublisher, b.publisher)
        set(R.id.etYear, b.year.toString())
        set(R.id.etPages, b.pages.toString())
        set(R.id.etGenre, b.genre)
        set(R.id.etAbout, b.about)
        set(R.id.etAboutAuthor, b.aboutAuthor)
    }

    private fun set(id: Int, value: String) = findViewById<EditText>(id).setText(value)

    private fun save() {
        var ok = true

        fun text(id: Int): String {
            val et = findViewById<EditText>(id)
            val t = et.text.toString().trim()
            if (t.isEmpty()) {
                et.error = getString(R.string.err_required)
                ok = false
            }
            return t
        }

        val regText = text(R.id.etReg)
        val title = text(R.id.etTitle)
        val author = text(R.id.etAuthor)
        val place = text(R.id.etPlace)
        val publisher = text(R.id.etPublisher)
        val yearText = text(R.id.etYear)
        val pagesText = text(R.id.etPages)
        val genre = text(R.id.etGenre)
        val about = text(R.id.etAbout)
        val aboutAuthor = text(R.id.etAboutAuthor)

        val reg = regText.toIntOrNull()
        if (regText.isNotEmpty()) {
            if (reg == null || reg <= 0) {
                findViewById<EditText>(R.id.etReg).error = getString(R.string.err_reg_num)
                ok = false
            } else if (editReg == -1 && BookRepository.exists(reg)) {
                findViewById<EditText>(R.id.etReg).error = getString(R.string.err_reg_dup)
                ok = false
            }
        }

        val year = yearText.toIntOrNull()
        val maxYear = Calendar.getInstance().get(Calendar.YEAR) + 1
        if (yearText.isNotEmpty() && (year == null || year !in 1000..maxYear)) {
            findViewById<EditText>(R.id.etYear).error = getString(R.string.err_year)
            ok = false
        }

        val pages = pagesText.toIntOrNull()
        if (pagesText.isNotEmpty() && (pages == null || pages <= 0)) {
            findViewById<EditText>(R.id.etPages).error = getString(R.string.err_pages)
            ok = false
        }

        if (!ok) return

        val book = Book(reg!!, title, author, place, publisher, year!!, pages!!, genre, about, aboutAuthor)
        if (editReg == -1) BookRepository.add(book) else BookRepository.update(book)

        setResult(RESULT_OK, Intent().putExtra(EXTRA_RESULT_REG, book.regNumber))
        finish()
    }
}
