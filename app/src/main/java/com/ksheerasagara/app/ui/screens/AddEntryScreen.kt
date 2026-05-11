package com.ksheerasagara.app.ui.screens

import com.ksheerasagara.app.data.entity.MilkEntry
import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ksheerasagara.app.data.entity.Expense
import com.ksheerasagara.app.ui.components.KsCard
import com.ksheerasagara.app.ui.components.SectionHeader
import com.ksheerasagara.app.util.tr
import com.ksheerasagara.app.viewmodel.KsState
import com.ksheerasagara.app.viewmodel.KsVm
import java.text.SimpleDateFormat
import java.util.*
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEntryScreen(state: KsState, vm: KsVm) {
    var tab by remember { mutableStateOf(0) }
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Premium tab selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(tr("add_milk") to 0, tr("add_expense") to 1).forEach { (label, idx) ->
                val selected = tab == idx
                Button(
                    onClick = { tab = idx },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selected) MaterialTheme.colorScheme.primary
                        else Color.Transparent,
                        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = if (selected) 2.dp else 0.dp
                    ),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    Icon(
                        if (idx == 0) Icons.Default.Opacity else Icons.Default.Receipt,
                        null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(label, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        if (tab == 0) MilkForm(state, vm) else ExpenseForm(state, vm)
    }
}

@Composable
private fun MilkForm(state: KsState, vm: KsVm) {
    var liters by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    var snf by remember { mutableStateOf("") }
    var rate by remember { mutableStateOf("") }
    var cowId by remember { mutableStateOf(state.cows.firstOrNull()?.id ?: 0L) }
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val snack = remember { SnackbarHostState() }

    val voice = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val txt = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
            val n = txt.filter { it.isDigit() || it == '.' }
            if (n.isNotEmpty() && liters.isEmpty()) liters = n
        }
    }

    KsCard {
        SectionHeader(
            title = tr("add_milk"),
            icon = Icons.Default.Opacity
        )
        Spacer(Modifier.height(12.dp))

        CowDropdown(state, cowId) { cowId = it }
        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                liters, { liters = it },
                label = { Text(tr("liters")) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
            FilledTonalIconButton(
                onClick = {
                    val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    }
                    voice.launch(i)
                },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.Default.Mic, contentDescription = tr("voice"))
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                fat, { fat = it },
                label = { Text(tr("fat")) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
            OutlinedTextField(
                snf, { snf = it },
                label = { Text(tr("snf")) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
        }

        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            rate, { rate = it },
            label = { Text(tr("rate")) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )

        val l = liters.toDoubleOrNull() ?: 0.0
        val r = rate.toDoubleOrNull() ?: 0.0

        Spacer(Modifier.height(14.dp))

        // Amount preview card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.AttachMoney, null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    tr("amount"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "₹${"%.2f".format(l * r)}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                if (l > 0 && r > 0 && cowId > 0) {
                    vm.addMilk(
                        MilkEntry(
                            date = today, cowId = cowId, liters = l,
                            fat = fat.toDoubleOrNull() ?: 0.0, snf = snf.toDoubleOrNull() ?: 0.0,
                            rate = r, amount = l * r
                        )
                    )
                    liters = ""; fat = ""; snf = ""; rate = ""
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(vertical = 14.dp)
        ) {
            Icon(Icons.Default.Done, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(tr("save"), fontWeight = FontWeight.SemiBold)
        }
    }
    SnackbarHost(snack)
}

@Composable
private fun ExpenseForm(state: KsState, vm: KsVm) {
    var amount by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var cat by remember { mutableStateOf("fodder") }
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }

    KsCard {
        SectionHeader(
            title = tr("add_expense"),
            icon = Icons.Default.Receipt
        )
        Spacer(Modifier.height(12.dp))

        CategoryDropdown(cat) { cat = it }
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            amount, { amount = it },
            label = { Text(tr("amount")) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            leadingIcon = {
                Icon(Icons.Default.AttachMoney, null, modifier = Modifier.size(18.dp))
            }
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            notes, { notes = it },
            label = { Text(tr("notes")) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            minLines = 2
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                val a = amount.toDoubleOrNull() ?: 0.0
                if (a > 0) {
                    vm.addExpense(Expense(date = today, category = cat, amount = a, notes = notes.ifBlank { null }))
                    amount = ""; notes = ""
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(vertical = 14.dp)
        ) {
            Icon(Icons.Default.Save, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(tr("save"), fontWeight = FontWeight.SemiBold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CowDropdown(state: KsState, cowId: Long, onPick: (Long) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val name = state.cows.firstOrNull { it.id == cowId }?.name ?: "—"
    ExposedDropdownMenuBox(expanded = open, onExpandedChange = { open = !open }) {
        OutlinedTextField(
            value = name, onValueChange = {}, readOnly = true,
            label = { Text(tr("cow")) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(open) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )
        ExposedDropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            state.cows.forEach { c ->
                DropdownMenuItem(
                    text = { Text(c.name) },
                    onClick = { onPick(c.id); open = false },
                    leadingIcon = { Text("🐄") }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDropdown(cat: String, onPick: (String) -> Unit) {
    val opts = listOf("fodder", "medical", "labor", "electricity", "other")
    val icons = mapOf(
        "fodder" to "🌾",
        "medical" to "💊",
        "labor" to "👷",
        "electricity" to "⚡",
        "other" to "📦"
    )
    var open by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = open, onExpandedChange = { open = !open }) {
        OutlinedTextField(
            value = "${icons[cat] ?: ""} ${tr(cat)}",
            onValueChange = {},
            readOnly = true,
            label = { Text(tr("category")) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(open) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )
        ExposedDropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            opts.forEach { o ->
                DropdownMenuItem(
                    text = { Text("${icons[o] ?: ""} ${tr(o)}") },
                    onClick = { onPick(o); open = false }
                )
            }
        }
    }
}
