package com.ksheerasagara.app.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ksheerasagara.app.ui.components.*
import com.ksheerasagara.app.util.Analytics
import com.ksheerasagara.app.util.tr
import com.ksheerasagara.app.viewmodel.KsState
import com.ksheerasagara.app.viewmodel.KsVm

@Composable
fun CowsScreen(state: KsState, vm: KsVm) {
    var name by remember { mutableStateOf("") }
    var breed by remember { mutableStateOf("") }
    val best = Analytics.bestCow(state.cows, state.milk)
    val cowProf = Analytics.cowProfitability(state.cows, state.milk, state.expenses, Analytics.thisMonthKey())

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        /* ── Add Cow Form ── */
        KsCard {
            SectionHeader(
                title = tr("cow"),
                icon = Icons.Default.Pets
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    name,
                    { name = it },
                    label = { Text("Name") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    breed,
                    { breed = it },
                    label = { Text("Breed") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        vm.addCow(name.trim(), breed.ifBlank { null })
                        name = ""
                        breed = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 14.dp)
            ) {
                Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(tr("save"), fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(16.dp))

        /* ── Cow List ── */
        if (state.cows.isEmpty()) {
            EmptyState(tr("no_data"))
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.animateContentSize()
            ) {
                items(state.cows, key = { it.id }) { c ->
                    val total = state.milk.filter { it.cowId == c.id }.sumOf { it.amount }
                    val liters = state.milk.filter { it.cowId == c.id }.sumOf { it.liters }
                    val isBest = best?.id == c.id
                    val cp = cowProf.firstOrNull { it.cow.id == c.id }

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isBest)
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                            else MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Avatar
                            Box(
                                Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            if (isBest) listOf(Color(0xFFF5C842), Color(0xFFFFE082))
                                            else listOf(
                                                MaterialTheme.colorScheme.primaryContainer,
                                                MaterialTheme.colorScheme.surfaceVariant
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🐄", fontSize = 22.sp)
                            }

                            Spacer(Modifier.width(14.dp))

                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        c.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (isBest) {
                                        Spacer(Modifier.width(6.dp))
                                        Text("⭐", fontSize = 14.sp)
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    "${c.breed ?: "-"} • ${"%.1f".format(liters)} L • ₹${"%.0f".format(total)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (cp != null && cp.totalLiters > 0) {
                                    Spacer(Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            if (cp.profitPerLiter >= 0) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                                            null,
                                            tint = if (cp.profitPerLiter >= 0) Color(0xFF2E7D32) else Color(0xFFB23A48),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            "₹${"%.1f".format(cp.profitPerLiter)}/L",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (cp.profitPerLiter >= 0) Color(0xFF2E7D32) else Color(0xFFB23A48)
                                        )
                                    }
                                }
                            }

                            FilledTonalIconButton(
                                onClick = { vm.deleteCow(c) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Default.Delete, null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
