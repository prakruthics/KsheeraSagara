package com.ksheerasagara.app.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import com.ksheerasagara.app.util.Assistant
import com.ksheerasagara.app.util.LocalLang
import com.ksheerasagara.app.util.tr
import com.ksheerasagara.app.viewmodel.KsState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.imePadding

private data class Msg(val text: String, val mine: Boolean)

@Composable
fun ChatScreen(state: KsState) {
    val lang = LocalLang.current
    var input by remember { mutableStateOf("") }

    val greeting = tr("ai_greeting")

    val messages = remember {
        mutableStateListOf(
            Msg(greeting, false)
        )
    }

    val list = rememberLazyListState()

    fun send(q: String) {
        if (q.isBlank()) return
        messages += Msg(q, true)
        messages += Msg(
            Assistant.reply(lang, q, state.cows, state.milk, state.expenses),
            false
        )
        input = ""
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            list.animateScrollToItem(messages.size - 1)
        }
    }

    val improveProfit = tr("q_improve_profit")
    val bestCow = tr("q_best_cow")
    val reduceCost = tr("q_reduce_cost")
    val yieldTips = tr("q_yield_tips")
    val marketInfo = tr("q_market_info")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF1A6B3C), Color(0xFF4CAF50))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Star, null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    tr("nav_chat"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Online • Ready to help",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF4CAF50)
                )
            }
        }

        // Quick action chips — scrollable
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 10.dp)
        ) {
            val chips = listOf(
                improveProfit to Icons.Default.TrendingUp,
                bestCow to Icons.Default.Stars,
                reduceCost to Icons.Default.MoneyOff,
                yieldTips to Icons.Default.Nature,
                marketInfo to Icons.Default.ShoppingCart,
            )
            items(chips) { (label, icon) ->
                AssistChip(
                    onClick = { send(label) },
                    label = {
                        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    },
                    leadingIcon = {
                        Icon(icon, null, modifier = Modifier.size(16.dp))
                    },
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        // Messages
        LazyColumn(
            state = list,
            modifier = Modifier
                .weight(1f)
                .animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages) { m ->
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = if (m.mine) Arrangement.End else Arrangement.Start
                ) {
                    if (!m.mine) {
                        Box(
                            Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Star, null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                    }

                    Box(
                        Modifier
                            .widthIn(max = 280.dp)
                            .clip(
                                RoundedCornerShape(
                                    topStart = 18.dp,
                                    topEnd = 18.dp,
                                    bottomStart = if (m.mine) 18.dp else 4.dp,
                                    bottomEnd = if (m.mine) 4.dp else 18.dp
                                )
                            )
                            .background(
                                if (m.mine)
                                    Brush.linearGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                                        )
                                    )
                                else Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.surfaceVariant,
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
                                    )
                                )
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Text(
                            m.text,
                            color = if (m.mine) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Input area
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                .padding(horizontal = 6.dp, vertical = 4.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text(
                        tr("ask_anything"),
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent
                ),
                shape = RoundedCornerShape(20.dp)
            )

            Spacer(Modifier.width(4.dp))

            FilledIconButton(
                onClick = { send(input) },
                modifier = Modifier.size(42.dp),
                shape = CircleShape
            ) {
                Icon(Icons.Default.Send, null, modifier = Modifier.size(20.dp))
            }
        }
    }
}