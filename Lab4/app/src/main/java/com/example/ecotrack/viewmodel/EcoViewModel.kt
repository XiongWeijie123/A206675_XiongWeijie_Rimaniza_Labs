package com.example.ecotrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecotrack.data.EcoEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Lab 4 - Task 2 (ViewModel Integration).
 *
 * This is the app-wide data layer. It is created once for the Activity, so the
 * *same* instance is handed to every destination in the NavHost. That is why the
 * name typed on Home, the litres logged on Home, the list on Stats and the totals
 * on Goals/Profile always agree with each other.
 *
 * Because it is a ViewModel, it also survives configuration changes: rotating the
 * device or switching dark mode destroys and recreates the Activity, but this
 * object (and everything inside it) is retained by the ViewModelStore.
 */
class EcoViewModel : ViewModel() {

    /** Name the user typed on the Home screen. */
    private val _trackerName = MutableStateFlow("")
    val trackerName: StateFlow<String> = _trackerName.asStateFlow()

    /** Every [EcoEntry] logged so far, newest last. */
    private val _entries = MutableStateFlow<List<EcoEntry>>(emptyList())
    val entries: StateFlow<List<EcoEntry>> = _entries.asStateFlow()

    /** Derived state: the ViewModel exposes it so no screen has to re-do the maths. */
    val totalLitres: StateFlow<Int> = _entries
        .map { list -> list.sumOf { entry -> entry.litres } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0
        )

    private var nextId = 1

    fun updateTrackerName(name: String) {
        _trackerName.value = name.trim()
    }

    /** Adds a new entry. Ignores invalid input so the UI stays consistent. */
    fun logEntry(activity: String, litres: Int, note: String) {
        if (litres <= 0) return
        val entry = EcoEntry(
            id = nextId++,
            activity = activity,
            litres = litres,
            note = note.trim(),
            dateLabel = todayLabel()
        )
        _entries.value = _entries.value + entry
    }

    /** Used by the detail screen: the route only carries the id, the ViewModel owns the object. */
    fun entryById(id: Int): EcoEntry? = _entries.value.firstOrNull { it.id == id }

    /** Clears today's log. Called from Home (RESET) and from Profile. */
    fun resetToday() {
        _entries.value = emptyList()
        nextId = 1
    }

    private fun todayLabel(): String =
        SimpleDateFormat("EEE, d MMM yyyy", Locale.ENGLISH).format(Date())

    companion object {
        const val DAILY_GOAL_LITRES = 20
    }
}
