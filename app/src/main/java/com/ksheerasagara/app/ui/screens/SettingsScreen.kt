package com.ksheerasagara.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ksheerasagara.app.util.tr

@Composable
fun SettingsScreen(
    lang: String,
    onLang: (String) -> Unit,
    dark: Boolean,
    onToggleDark: () -> Unit,
    onReset: () -> Unit
) {

    val context = LocalContext.current

    var confirm by remember {
        mutableStateOf(false)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFEFF1FF))
            .padding(16.dp),

        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        item {

            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.85f)
                )
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),

                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFF7B61FF),
                                        Color(0xFF3B82F6)
                                    )
                                )
                            ),

                        contentAlignment = Alignment.Center
                    ) {

                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            "Guest User",
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            "Securely back up your data to the cloud.",
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                    }

                    IconButton(onClick = {}) {

                        Icon(
                            Icons.Default.Edit,
                            contentDescription = null,
                            tint = Color(0xFF3B82F6)
                        )
                    }
                }
            }
        }

        item {

            SettingsSwitchCard(
                icon = "☀️",
                title = "Dark Mode",
                checked = dark,
                onChecked = {
                    onToggleDark()
                }
            )
        }

        item {

            SettingsCard(
                icon = "🌐",
                title = "Language"
            ) {

                if (lang == "en") {
                    onLang("kn")
                } else {
                    onLang("en")
                }
            }
        }

        item {

            SettingsCard(
                icon = "⭐",
                title = "Rate Us"
            ) {

                val intent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=com.ksheerasagara.app")
                )

                context.startActivity(intent)
            }
        }

        item {

            SettingsCard(
                icon = "📲",
                title = "Share App"
            ) {

                val shareIntent = Intent(Intent.ACTION_SEND)

                shareIntent.type = "text/plain"

                shareIntent.putExtra(
                    Intent.EXTRA_TEXT,
                    "Download Ksheera-Sagara App"
                )

                context.startActivity(
                    Intent.createChooser(
                        shareIntent,
                        "Share App"
                    )
                )
            }
        }

        item {

            SettingsCard(
                icon = "🔒",
                title = "Privacy Policy"
            ) {

                val intent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://google.com")
                )

                context.startActivity(intent)
            }
        }

        item {

            SettingsCard(
                icon = "📄",
                title = "Terms of Use"
            ) {

                val intent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://google.com")
                )

                context.startActivity(intent)
            }
        }

        item {

            SettingsCard(
                icon = "✉️",
                title = "Contact Us"
            ) {

                val intent = Intent(Intent.ACTION_SENDTO)

                intent.data =
                    Uri.parse("mailto:ksheerasagara@gmail.com")

                context.startActivity(intent)
            }
        }

        item {

            SettingsCard(
                icon = "👤",
                title = "Log out"
            ) {

            }
        }

        item {

            OutlinedButton(
                onClick = {
                    confirm = true
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),

                shape = RoundedCornerShape(18.dp),

                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.Red
                )
            ) {

                Icon(
                    Icons.Default.DeleteForever,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    tr("reset_data"),
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }

    if (confirm) {

        AlertDialog(
            onDismissRequest = {
                confirm = false
            },

            icon = {

                Icon(
                    Icons.Default.Warning,
                    contentDescription = null,
                    tint = Color.Red
                )
            },

            title = {

                Text(
                    tr("reset_data"),
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Text(
                    "Are you sure? This will permanently delete all data."
                )
            },

            confirmButton = {

                Button(
                    onClick = {

                        onReset()
                        confirm = false
                    },

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Red
                    ),

                    shape = RoundedCornerShape(14.dp)
                ) {

                    Text("Delete")
                }
            },

            dismissButton = {

                OutlinedButton(
                    onClick = {
                        confirm = false
                    },

                    shape = RoundedCornerShape(14.dp)
                ) {

                    Text("Cancel")
                }
            },

            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
fun SettingsCard(
    icon: String,
    title: String,
    onClick: () -> Unit = {}
) {

    Card(
        onClick = onClick,

        shape = RoundedCornerShape(22.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.85f)
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),

            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = icon,
                fontSize = 22.sp
            )

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = title,
                fontSize = 17.sp,
                modifier = Modifier.weight(1f)
            )

            Icon(
                Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.Gray
            )
        }
    }
}

@Composable
fun SettingsSwitchCard(
    icon: String,
    title: String,
    checked: Boolean,
    onChecked: (Boolean) -> Unit
) {

    Card(
        shape = RoundedCornerShape(22.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.85f)
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),

            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = icon,
                fontSize = 22.sp
            )

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = title,
                fontSize = 17.sp,
                modifier = Modifier.weight(1f)
            )

            Switch(
                checked = checked,
                onCheckedChange = onChecked
            )
        }
    }
}