package kg.iuca.laboratorywork6.data

import android.util.Patterns
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

enum class Priority { LOW, MEDIUM, HIGH }
enum class Filter { ALL, ACTIVE, DONE }

data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val priority: Priority,
    var isDone: Boolean = false
)

// Паттерн "Команда" для действий пользователя
sealed interface UiAction {
    data class SetTaskName(val name: String) : UiAction
    data class SetPriority(val priority: Priority) : UiAction
    object AddTask : UiAction
    data class DeleteTask(val id: String) : UiAction
    data class ToggleTask(val id: String) : UiAction
    data class SetFilter(val filter: Filter) : UiAction
}

data class UiState(
    val taskName: String = "",
    val selectedPriority: Priority = Priority.MEDIUM,
    val filter: Filter = Filter.ALL,
    val tasks: List<Task> = emptyList(),
    val filteredTasks: List<Task> = emptyList(),
    val activeCount: Int = 0,
    val error: String? = null
)

class TodoViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init { updateFilteredTasks() }

    fun onAction(action: UiAction) {
        when (action) {
            is UiAction.SetTaskName -> _uiState.update { it.copy(taskName = action.name, error = null) }
            is UiAction.SetPriority -> _uiState.update { it.copy(selectedPriority = action.priority) }
            UiAction.AddTask -> addTask()
            is UiAction.DeleteTask -> _uiState.update { it.copy(tasks = it.tasks.filterNot { t -> t.id == action.id }) }
            is UiAction.ToggleTask -> toggleTask(action.id)
            is UiAction.SetFilter -> _uiState.update { it.copy(filter = action.filter) }
        }
        updateFilteredTasks()
    }

    private fun addTask() {
        val state = _uiState.value
        val trimmed = state.taskName.trim()
        if (trimmed.isEmpty()) {
            _uiState.update { it.copy(error = "Название не может быть пустым") }
            return
        }
        if (trimmed.length > 100) {
            _uiState.update { it.copy(error = "Слишком длинное название") }
            return
        }
        val newTask = Task(title = trimmed, priority = state.selectedPriority)
        _uiState.update { it.copy(tasks = listOf(newTask) + it.tasks, taskName = "", error = null) }
    }

    private fun toggleTask(id: String) {
        _uiState.update {
            it.copy(tasks = it.tasks.map { t -> if (t.id == id) t.copy(isDone = !t.isDone) else t })
        }
    }

    private fun updateFilteredTasks() {
        val state = _uiState.value
        val filtered = when (state.filter) {
            Filter.ALL -> state.tasks
            Filter.ACTIVE -> state.tasks.filterNot { it.isDone }
            Filter.DONE -> state.tasks.filter { it.isDone }
        }
        _uiState.update { it.copy(filteredTasks = filtered, activeCount = state.tasks.count { !it.isDone }) }
    }
}