package me.dima.weighttracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.dima.weighttracker.data.AppDatabase
import me.dima.weighttracker.data.model.DailyEntry
import me.dima.weighttracker.viewmodel.model.filter.CurrentYearFilter
import me.dima.weighttracker.viewmodel.model.filter.IFilter
import me.dima.weighttracker.viewmodel.usecase.FilterUseCase
import kotlin.collections.emptyList

class TrackerViewModel(
    application: Application,
    filterUseCase: FilterUseCase
) : AndroidViewModel(application) {

    private val dao = AppDatabase.getInstance(application).dailyEntryDao()

    private val _filters: MutableStateFlow<List<IFilter>> = MutableStateFlow(listOf(CurrentYearFilter()))
    private val _entries: Flow<List<DailyEntry>> = dao.getAllEntries()

    val filters: StateFlow<List<IFilter>> = _filters.asStateFlow()
    val entries: StateFlow<List<DailyEntry>> = _entries.
            combine(_filters) {latestEntries, latestFilter ->
                filterUseCase(latestEntries, latestFilter)
                    .map { it }
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateHistoryFilters(update: List<IFilter>) {
        _filters.update { update }
    }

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