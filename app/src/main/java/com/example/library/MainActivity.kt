package com.example.library

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.tabs.TabLayout
import java.text.Collator
import java.util.Calendar
import java.util.Locale

class MainActivity : LoggingActivity() {

    private val allGenres by lazy { getString(R.string.all_genres) }
    private val collator: Collator = Collator.getInstance(Locale.forLanguageTag("uk-UA"))

    private lateinit var tabLayout: TabLayout
    private lateinit var genreRow: View
    private lateinit var genreSpinner: Spinner
    private lateinit var modeGroup: RadioGroup
    private lateinit var tableTitle: TextView
    private lateinit var headerRow: LinearLayout
    private lateinit var recycler: RecyclerView
    private lateinit var emptyView: TextView

    // Результат форми «Реєстраційна картка»
    private val addLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            Toast.makeText(this, R.string.book_saved, Toast.LENGTH_SHORT).show()
        }
    }

    // Предметний каталог: Автор | Жанр | Про книгу | Сторінок
    private val subjectColumns by lazy {
        listOf(
            Column(getString(R.string.col_author), 130) { it.author },
            Column(getString(R.string.col_genre), 110) { it.genre },
            Column(getString(R.string.col_about_book), 230) { it.about },
            Column(getString(R.string.col_pages), 80) { it.pages.toString() }
        )
    }

    // Алфавітний каталог: Автор | Назва | Рік вид. | Місце вид. | Видавництво | Сторінок
    private val alphabetColumns by lazy {
        listOf(
            Column(getString(R.string.col_author), 130) { it.author },
            Column(getString(R.string.col_title), 150) { it.title },
            Column(getString(R.string.col_year), 70) { it.year.toString() },
            Column(getString(R.string.col_place), 90) { it.place },
            Column(getString(R.string.col_publisher), 150) { it.publisher },
            Column(getString(R.string.col_pages), 80) { it.pages.toString() }
        )
    }

    // Нові надходження: Назва | Автор | Вид-во | Сторінок | Про книгу | Про автора
    private val newColumns by lazy {
        listOf(
            Column(getString(R.string.col_title), 150) { it.title },
            Column(getString(R.string.col_author), 130) { it.author },
            Column(getString(R.string.col_publisher_short), 140) { it.publisher },
            Column(getString(R.string.col_pages), 80) { it.pages.toString() },
            Column(getString(R.string.col_about_book), 230) { it.about },
            Column(getString(R.string.col_about_author), 230) { it.aboutAuthor }
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tabLayout = findViewById(R.id.tabLayout)
        genreRow = findViewById(R.id.genreRow)
        genreSpinner = findViewById(R.id.genreSpinner)
        modeGroup = findViewById(R.id.modeGroup)
        tableTitle = findViewById(R.id.tableTitle)
        headerRow = findViewById(R.id.headerRow)
        recycler = findViewById(R.id.recycler)
        emptyView = findViewById(R.id.emptyView)

        recycler.layoutManager = LinearLayoutManager(this)

        listOf(R.string.tab_subject, R.string.tab_alphabet, R.string.tab_new)
            .forEach { tabLayout.addTab(tabLayout.newTab().setText(it)) }

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) = refresh()
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })
        genreSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) = refresh()
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }
        modeGroup.setOnCheckedChangeListener { _, _ -> refresh() }

        findViewById<Button>(R.id.btnAdd).setOnClickListener {
            addLauncher.launch(Intent(this, AddBookActivity::class.java))
        }
        findViewById<Button>(R.id.btnCharts).setOnClickListener {
            Toast.makeText(this, R.string.charts_stub, Toast.LENGTH_SHORT).show()
        }
    }

    // Після повернення з інших вікон (додано, змінено, видалено) оновлюємо таблицю.
    override fun onResume() {
        super.onResume()
        updateGenres()
        refresh()
    }

    private fun updateGenres() {
        val previous = genreSpinner.selectedItem as? String
        val list = listOf(allGenres) + BookRepository.genres()
        genreSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, list)
        val idx = list.indexOf(previous)
        if (idx >= 0) genreSpinner.setSelection(idx)
    }

    private fun refresh() {
        val books = BookRepository.all()
        val tab = tabLayout.selectedTabPosition
        genreRow.visibility = if (tab == 1) View.GONE else View.VISIBLE
        modeGroup.visibility = if (tab == 2) View.VISIBLE else View.GONE

        val selected = genreSpinner.selectedItem as? String
        val genre = if (selected == null || selected == allGenres) null else selected
        fun byGenre(list: List<Book>) = if (genre == null) list else list.filter { it.genre == genre }
        val byAuthor = Comparator<Book> { a, b -> collator.compare(a.author, b.author) }

        when (tab) {
            0 -> show(getString(R.string.tab_subject), subjectColumns, byGenre(books).sortedWith(byAuthor))
            1 -> show(getString(R.string.tab_alphabet), alphabetColumns, books.sortedWith(byAuthor))
            else -> {
                val base = if (modeGroup.checkedRadioButtonId == R.id.modeYear) {
                    val year = Calendar.getInstance().get(Calendar.YEAR)
                    books.filter { it.year == year }
                } else {
                    books.sortedByDescending { it.regNumber }.take(10)
                }
                show(getString(R.string.tab_new), newColumns, byGenre(base).sortedBy { it.title })
            }
        }
    }

    private fun show(title: String, columns: List<Column>, rows: List<Book>) {
        tableTitle.text = title

        headerRow.removeAllViews()
        columns.forEach { headerRow.addView(makeCell(this, it.title, it.widthDp, true)) }

        val totalPx = (columns.sumOf { it.widthDp } * resources.displayMetrics.density).toInt()
        recycler.layoutParams = recycler.layoutParams.apply { width = totalPx }
        recycler.adapter = TableAdapter(columns, rows) { book ->
            startActivity(
                Intent(this, BookDetailsActivity::class.java)
                    .putExtra(BookDetailsActivity.EXTRA_REG, book.regNumber)
            )
        }

        emptyView.visibility = if (rows.isEmpty()) View.VISIBLE else View.GONE
    }
}
