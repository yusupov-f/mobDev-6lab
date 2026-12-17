@file:OptIn(ExperimentalMaterial3Api::class)

package kg.iuca.laboratorywork6

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kg.iuca.laboratorywork6.data.*

@Composable
fun TodoScreen(viewModel: TodoViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MaterialTheme(
        colorScheme = darkColorScheme(),
        typography = Typography(
            bodyMedium = Typography().bodyMedium.copy(fontWeight = FontWeight.Normal)
        )
    ) {
        Scaffold(
            topBar = { TodoTopAppBar(title = "Планировщик задач", activeCount = uiState.activeCount) },
            content = { padding ->
                Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
                    TaskInputForm(
                        taskName = uiState.taskName,
                        onNameChange = { viewModel.onAction(UiAction.SetTaskName(it)) },
                        selectedPriority = uiState.selectedPriority,
                        onPriorityChange = { viewModel.onAction(UiAction.SetPriority(it)) },
                        onAdd = { viewModel.onAction(UiAction.AddTask) },
                        error = uiState.error
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FilterBar(currentFilter = uiState.filter, onFilterSelected = { viewModel.onAction(UiAction.SetFilter(it)) })
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (uiState.filteredTasks.isEmpty()) {
                            EmptyState(filter = uiState.filter)
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                items(uiState.filteredTasks, key = { it.id }) { task ->
                                    TaskItem(
                                        task = task,
                                        onToggle = { viewModel.onAction(UiAction.ToggleTask(task.id)) },
                                        onDelete = { viewModel.onAction(UiAction.DeleteTask(task.id)) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        )
    }
}

@Composable
fun TodoTopAppBar(title: String, activeCount: Int) {
    TopAppBar(
        title = { Text(text = title, fontSize = 20.sp, fontWeight = FontWeight.Bold) },
        actions = {
            Box(contentAlignment = Alignment.CenterEnd) {
                Text(
                    text = "$activeCount активн.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = 12.dp)
                )
            }
        }
    )
}

@Composable
fun TaskInputForm(
    taskName: String, onNameChange: (String) -> Unit,
    selectedPriority: Priority, onPriorityChange: (Priority) -> Unit,
    onAdd: () -> Unit, error: String?
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = taskName,
                onValueChange = onNameChange,
                placeholder = { Text("Новая задача...", fontSize = 14.sp) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                isError = error != null,
                supportingText = error?.let { { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) } }
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = onAdd,
                modifier = Modifier.size(48.dp),
                colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Добавить", tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("Приоритет:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Priority.entries.forEach { p ->
                FilterChip(
                    selected = p == selectedPriority,
                    onClick = { onPriorityChange(p) },
                    label = {
                        Text(
                            text = when(p) {
                                Priority.LOW -> "Низкий"
                                Priority.MEDIUM -> "Средний"
                                Priority.HIGH -> "Высокий"
                            },
                            fontSize = 12.sp
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = when(p) {
                            Priority.LOW -> Color(0xFF4CAF50).copy(alpha = 0.25f)
                            Priority.MEDIUM -> Color(0xFFFFC107).copy(alpha = 0.25f)
                            Priority.HIGH -> Color(0xFFF44336).copy(alpha = 0.25f)
                        },
                        selectedLabelColor = when(p) {
                            Priority.LOW -> Color(0xFF4CAF50)
                            Priority.MEDIUM -> Color(0xFFFFC107)
                            Priority.HIGH -> Color(0xFFF44336)
                        }
                    )
                )
            }
        }
    }
}

@Composable
fun FilterBar(currentFilter: Filter, onFilterSelected: (Filter) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        Filter.entries.forEach { filter ->
            FilterChip(
                selected = filter == currentFilter,
                onClick = { onFilterSelected(filter) },
                label = { Text(when(filter) { Filter.ALL -> "Все"; Filter.ACTIVE -> "Активные"; Filter.DONE -> "Выполненные" }) }
            )
        }
    }
}

@Composable
fun TaskItem(task: Task, onToggle: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = task.isDone, onCheckedChange = { onToggle() })
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = task.title,
                textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = when(task.priority) {
                    Priority.LOW -> "Низкий"
                    Priority.MEDIUM -> "Средний"
                    Priority.HIGH -> "Высокий"
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = when(task.priority) {
                    Priority.LOW -> Color(0xFF4CAF50)
                    Priority.MEDIUM -> Color(0xFFFFC107)
                    Priority.HIGH -> Color(0xFFF44336)
                }
            )
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Удалить",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun EmptyState(filter: Filter) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.EventNote, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = when(filter) {
                    Filter.ALL -> "Нет задач"
                    Filter.ACTIVE -> "Нет активных задач"
                    Filter.DONE -> "Нет выполненных задач"
                },
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewTaskItem() {
    MaterialTheme {
        TaskItem(Task(title = "Купить молоко", priority = Priority.MEDIUM, isDone = false), {}, {})
    }
}

@Preview(showBackground = true, name = "Пустое состояние")
@Composable
fun PreviewEmptyState() {
    MaterialTheme {
        EmptyState(Filter.ALL)
    }
}
