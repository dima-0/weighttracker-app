package me.dima.weighttracker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import me.dima.weighttracker.data.AppDatabase
import me.dima.weighttracker.data.DailyEntry

class TrackerViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getInstance(application).dailyEntryDao()

    val entries: StateFlow<List<DailyEntry>> = dao.getAllEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addEntry(entry: DailyEntry) {
        viewModelScope.launch { dao.insert(entry) }
    }

    fun updateEntry(updated: DailyEntry) {
        viewModelScope.launch { dao.update(updated) }
    }

    fun deleteEntry(id: String) {
        viewModelScope.launch { dao.deleteById(id) }
    }

    fun getEntryById(id: String): DailyEntry? = entries.value.find { it.id == id }
}
