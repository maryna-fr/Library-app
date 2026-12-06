package com.example.library

import android.os.Bundle
import android.widget.TextView
import com.google.android.material.tabs.TabLayout

/** Діаграми, побудовані запитами до бази даних (GROUP BY). */
class ChartsActivity : LoggingActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_charts)

        val tabs = findViewById<TabLayout>(R.id.chartTabs)
        listOf(R.string.chart_tab_genre, R.string.chart_tab_year, R.string.chart_tab_place)
            .forEach { tabs.addTab(tabs.newTab().setText(it)) }

        tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) = show(tab.position)
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })
        show(0)
    }

    private fun show(position: Int) {
        val chart = findViewById<ChartView>(R.id.chartView)
        val title = findViewById<TextView>(R.id.chartTitle)
        when (position) {
            0 -> {
                title.text = getString(R.string.chart_title_genre)
                chart.setData(ChartView.Type.BAR, BookRepository.countByGenre())
            }
            1 -> {
                title.text = getString(R.string.chart_title_year)
                chart.setData(ChartView.Type.BAR, BookRepository.countByYear())
            }
            else -> {
                title.text = getString(R.string.chart_title_place)
                chart.setData(ChartView.Type.PIE, BookRepository.countByPlace())
            }
        }
        findViewById<TextView>(R.id.chartTotal).text = getString(R.string.chart_total, BookRepository.count())
    }
}
