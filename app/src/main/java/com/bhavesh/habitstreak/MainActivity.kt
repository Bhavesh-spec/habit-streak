package com.bhavesh.habitstreak

import android.app.Application
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import java.time.LocalDate
import kotlinx.coroutines.flow.*

data class Habit(val name: String, val days: Set<Long> = emptySet())

fun streak(days: Set<Long>, today: Long): Int {
    var day = if (today in days) today else today - 1
    var count = 0
    while (day in days) { count++; day-- }
    return count
}

class HabitViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("habits", Context.MODE_PRIVATE)
    private val _habits = MutableStateFlow(
        prefs.all.map { (name, value) ->
            Habit(name, value.toString().split(",").mapNotNull { it.toLongOrNull() }.toSet())
        }.sortedBy { it.name }
    )
    val habits = _habits.asStateFlow()

    fun add(name: String) {
        val clean = name.trim()
        if (clean.isNotEmpty() && _habits.value.none { it.name == clean }) save(Habit(clean))
    }

    fun markDone(habit: Habit) = save(habit.copy(days = habit.days + LocalDate.now().toEpochDay()))

    private fun save(habit: Habit) {
        prefs.edit().putString(habit.name, habit.days.joinToString(",")).apply()
        _habits.update { list -> (list.filterNot { it.name == habit.name } + habit).sortedBy { it.name } }
    }
}

class MainActivity : ComponentActivity() {
    private val vm: HabitViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { Surface(Modifier.fillMaxSize()) { HabitScreen(vm) } } }
    }
}

@Composable
fun HabitScreen(vm: HabitViewModel) {
    val habits by vm.habits.collectAsState()
    var name by remember { mutableStateOf("") }
    val today = LocalDate.now().toEpochDay()

    Column(Modifier.safeDrawingPadding().padding(16.dp)) {
        Text("Habit Streak", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("New habit") })
        Button(onClick = { vm.add(name); name = "" }) { Text("Add") }
        LazyColumn {
            items(habits, key = { it.name }) { h ->
                ListItem(
                    headlineContent = { Text(h.name) },
                    supportingContent = { Text("Streak: ${streak(h.days, today)} days") },
                    trailingContent = {
                        Button(onClick = { vm.markDone(h) }, enabled = today !in h.days) { Text("Done") }
                    }
                )
            }
        }
    }
}
