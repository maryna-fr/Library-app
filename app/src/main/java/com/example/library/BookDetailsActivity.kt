package com.example.library

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog

/** Перегляд повної картки книги, редагування та видалення. */
class BookDetailsActivity : LoggingActivity() {

    companion object {
        const val EXTRA_REG = "reg_number"
    }

    private var reg = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_book_details)

        reg = intent.getIntExtra(EXTRA_REG, -1)

        findViewById<Button>(R.id.btnEdit).setOnClickListener {
            startActivity(
                Intent(this, AddBookActivity::class.java).putExtra(AddBookActivity.EXTRA_REG, reg)
            )
        }
        findViewById<Button>(R.id.btnDelete).setOnClickListener { confirmDelete() }
        findViewById<Button>(R.id.btnClose).setOnClickListener { finish() }
    }

    // Після повернення з редагування картка перечитується з сховища.
    override fun onResume() {
        super.onResume()
        bind()
    }

    private fun bind() {
        val b = BookRepository.find(reg)
        if (b == null) { finish(); return }
        fun put(id: Int, value: String) { findViewById<TextView>(id).text = value }
        put(R.id.valReg, b.regNumber.toString())
        put(R.id.valTitle, b.title)
        put(R.id.valAuthor, b.author)
        put(R.id.valGenre, b.genre)
        put(R.id.valPlace, b.place)
        put(R.id.valPublisher, b.publisher)
        put(R.id.valYear, b.year.toString())
        put(R.id.valPages, b.pages.toString())
        put(R.id.valAbout, b.about)
        put(R.id.valAboutAuthor, b.aboutAuthor)
    }

    private fun confirmDelete() {
        val b = BookRepository.find(reg) ?: return
        AlertDialog.Builder(this)
            .setTitle(R.string.confirm_delete_title)
            .setMessage(getString(R.string.confirm_delete_msg, b.title))
            .setPositiveButton(R.string.yes) { _, _ ->
                BookRepository.delete(reg)
                Toast.makeText(this, R.string.book_deleted, Toast.LENGTH_SHORT).show()
                finish()
            }
            .setNegativeButton(R.string.no, null)
            .show()
    }
}
