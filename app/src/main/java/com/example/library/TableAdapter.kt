package com.example.library

import android.content.Context
import android.graphics.Typeface
import android.text.TextUtils
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/** Опис одного стовпця таблиці: заголовок, ширина (dp) і що показувати. */
data class Column(val title: String, val widthDp: Int, val value: (Book) -> String)

fun makeCell(context: Context, text: String, widthDp: Int, header: Boolean): TextView {
    val density = context.resources.displayMetrics.density
    return TextView(context).apply {
        layoutParams = LinearLayout.LayoutParams(
            (widthDp * density).toInt(), ViewGroup.LayoutParams.MATCH_PARENT
        )
        this.text = text
        textSize = 13f
        setTextColor(0xFF000000.toInt())
        val pad = (6 * density).toInt()
        setPadding(pad, pad, pad, pad)
        maxLines = if (header) 1 else 3
        ellipsize = TextUtils.TruncateAt.END
        gravity = if (header) Gravity.CENTER else Gravity.CENTER_VERTICAL
        setBackgroundResource(if (header) R.drawable.cell_header else R.drawable.cell_border)
        if (header) setTypeface(typeface, Typeface.BOLD)
    }
}

class TableAdapter(
    private val columns: List<Column>,
    private val rows: List<Book>,
    private val onRowClick: (Book) -> Unit
) : RecyclerView.Adapter<TableAdapter.RowHolder>() {

    class RowHolder(val row: LinearLayout) : RecyclerView.ViewHolder(row)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RowHolder {
        val row = LinearLayout(parent.context).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
            columns.forEach { addView(makeCell(context, "", it.widthDp, false)) }
        }
        return RowHolder(row)
    }

    override fun onBindViewHolder(holder: RowHolder, position: Int) {
        val book = rows[position]
        columns.forEachIndexed { i, col ->
            (holder.row.getChildAt(i) as TextView).text = col.value(book)
        }
        holder.row.setOnClickListener { onRowClick(book) }
    }

    override fun getItemCount() = rows.size
}
