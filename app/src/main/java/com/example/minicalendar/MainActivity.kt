package com.example.minicalendar

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CalendarView
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import org.json.JSONArray
import java.time.LocalDate
import java.time.ZoneId

class MainActivity : Activity() {

    private val prefs by lazy { getSharedPreferences("events", MODE_PRIVATE) }
    private val events = mutableListOf<String>()
    private lateinit var adapter: ArrayAdapter<String>
    private var selectedDate: LocalDate = LocalDate.now()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val calendar = findViewById<CalendarView>(R.id.calendar)
        val list = findViewById<ListView>(R.id.eventList)

        savedInstanceState?.getString(KEY_DATE)?.let { selectedDate = LocalDate.parse(it) }
        calendar.date = selectedDate.atStartOfDay(ZoneId.systemDefault())
            .toInstant().toEpochMilli()

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, events)
        list.adapter = adapter
        list.emptyView = findViewById<TextView>(R.id.emptyView)

        calendar.setOnDateChangeListener { _, year, month, day ->
            selectedDate = LocalDate.of(year, month + 1, day) // month is 0-based
            loadEvents()
        }
        findViewById<Button>(R.id.addButton).setOnClickListener { showAddDialog() }
        list.setOnItemClickListener { _, _, position, _ -> confirmDelete(position) }

        loadEvents()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_DATE, selectedDate.toString())
    }

    private fun loadEvents() {
        val json = JSONArray(prefs.getString(selectedDate.toString(), "[]"))
        events.clear()
        for (i in 0 until json.length()) events.add(json.getString(i))
        adapter.notifyDataSetChanged()
    }

    private fun saveEvents() {
        prefs.edit().putString(selectedDate.toString(), JSONArray(events).toString()).apply()
        adapter.notifyDataSetChanged()
    }

    private fun showAddDialog() {
        val input = EditText(this).apply {
            setHint(R.string.event_hint)
            setSingleLine()
        }
        AlertDialog.Builder(this)
            .setTitle(selectedDate.toString())
            .setView(input)
            .setPositiveButton(R.string.add_event) { _, _ ->
                val title = input.text.toString().trim()
                if (title.isNotEmpty()) {
                    events.add(title)
                    saveEvents()
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun confirmDelete(position: Int) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_event)
            .setMessage(events[position])
            .setPositiveButton(R.string.delete) { _, _ ->
                events.removeAt(position)
                saveEvents()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private companion object {
        const val KEY_DATE = "selectedDate"
    }
}
