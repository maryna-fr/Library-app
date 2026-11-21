package com.example.library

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
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.tabs.TabLayout
import java.text.Collator
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private val books = SampleData.books
    private val allGenres = "Усі жанри"
    private val collator: Collator = Collator.getInstance(Locale.forLanguageTag("uk-UA"))

    private lateinit var tabLayout: TabLayout
    private lateinit var genreRow: View
    private lateinit var genreSpinner: Spinner
    private lateinit var modeGroup: RadioGroup
    private lateinit var tableTitle: TextView
    private lateinit var headerRow: LinearLayout
    private lateinit var recycler: RecyclerView
    private lateinit var emptyView: TextView

    // Предметний каталог: Автор | Жанр | Про книгу | Сторінок
    private val subjectColumns = listOf(
        Column("Автор", 130) { it.author },
        Column("Жанр", 110) { it.genre },
        Column("Про книгу", 230) { it.about },
        Column("Сторінок", 80) { it.pages.toString() }
    )

    // Алфавітний каталог: Автор | Назва | Рік вид. | Місце вид. | Видавництво | Сторінок
    private val alphabetColumns = listOf(
        Column("Автор", 130) { it.author },
        Column("Назва", 150) { it.title },
        Column("Рік вид.", 70) { it.year.toString() },
        Column("Місце вид.", 90) { it.place },
        Column("Видавництво", 150) { it.publisher },
        Column("Сторінок", 80) { it.pages.toString() }
    )

    // Нові надходження: Назва | Автор | Вид-во | Сторінок | Про книгу | Про автора
    private val newColumns = listOf(
        Column("Назва", 150) { it.title },
        Column("Автор", 130) { it.author },
        Column("Вид-во", 140) { it.publisher },
        Column("Сторінок", 80) { it.pages.toString() },
        Column("Про книгу", 230) { it.about },
        Column("Про автора", 230) { it.aboutAuthor }
    )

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

        listOf("Предметний каталог", "Алфавітний каталог", "Нові надходження")
            .forEach { tabLayout.addTab(tabLayout.newTab().setText(it)) }

        val genres = listOf(allGenres) + SampleData.genres
        genreSpinner.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, genres
        )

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
            Toast.makeText(this, "Реєстраційна картка — буде в Л.р. 4", Toast.LENGTH_SHORT).show()
        }
        findViewById<Button>(R.id.btnCharts).setOnClickListener {
            Toast.makeText(this, "Діаграми — будуть в Л.р. 5", Toast.LENGTH_SHORT).show()
        }

        refresh()
    }

    private fun refresh() {
        val tab = tabLayout.selectedTabPosition
        genreRow.visibility = if (tab == 1) View.GONE else View.VISIBLE
        modeGroup.visibility = if (tab == 2) View.VISIBLE else View.GONE

        val selected = genreSpinner.selectedItem as? String
        val genre = if (selected == null || selected == allGenres) null else selected
        fun byGenre(list: List<Book>) = if (genre == null) list else list.filter { it.genre == genre }
        val byAuthor = Comparator<Book> { a, b -> collator.compare(a.author, b.author) }
        when (tab) {
            0 -> show("Предметний каталог", subjectColumns, byGenre(books).sortedWith(byAuthor))
            1 -> show("Алфавітний каталог", alphabetColumns, books.sortedWith(byAuthor))
            else -> {
                val base = if (modeGroup.checkedRadioButtonId == R.id.modeYear) {
                    val year = Calendar.getInstance().get(Calendar.YEAR)
                    books.filter { it.year == year }
                } else {
                    books.sortedByDescending { it.regNumber }.take(10)
                }
                show("Нові надходження", newColumns, byGenre(base).sortedBy { it.title })
            }
        }
    }

    private fun show(title: String, columns: List<Column>, rows: List<Book>) {
        tableTitle.text = title

        headerRow.removeAllViews()
        columns.forEach { headerRow.addView(makeCell(this, it.title, it.widthDp, true)) }

        val totalPx = (columns.sumOf { it.widthDp } * resources.displayMetrics.density).toInt()
        recycler.layoutParams = recycler.layoutParams.apply { width = totalPx }
        recycler.adapter = TableAdapter(columns, rows)

        emptyView.visibility = if (rows.isEmpty()) View.VISIBLE else View.GONE
    }
}
