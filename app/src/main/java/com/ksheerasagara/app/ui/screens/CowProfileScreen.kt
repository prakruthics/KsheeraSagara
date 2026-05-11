package com.ksheerasagara.app.ui.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ksheerasagara.app.viewmodel.KsVm
import com.ksheerasagara.app.viewmodel.KsState
@Composable
fun CowProfileScreen(
    state: KsState,
    vm: KsVm
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFAF2))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        // TOP CARD

        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF2E7D32)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .size(74.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🐄",
                            fontSize = 34.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {

                        Text(
                            text = "Lakshmi",
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "HF Breed • 4 Years",
                            color = Color.White.copy(alpha = 0.9f)
                        )

                    }

                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    StatItem("152L", "Milk")
                    StatItem("₹5200", "Profit")
                    StatItem("Healthy", "Status")

                }

            }

        }

        Spacer(modifier = Modifier.height(20.dp))

        // QUICK ACTIONS

        Text(
            text = "Quick Actions",
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            ActionCard("Health", "💉")
            ActionCard("Milk", "🥛")
            ActionCard("Pregnancy", "🤰")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // HEALTH REPORTS

        Text(
            text = "Health Reports",
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        HealthCard(
            title = "Vaccination Completed",
            subtitle = "2 days ago",
            color = Color(0xFF4CAF50)
        )

        Spacer(modifier = Modifier.height(10.dp))

        HealthCard(
            title = "Pregnancy Check Due",
            subtitle = "Tomorrow",
            color = Color(0xFFFF9800)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // NOTES

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                Text(
                    text = "Notes",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Lakshmi is producing good milk this month. Monitor fodder intake regularly.",
                    color = Color.Gray
                )

            }

        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
fun StatItem(
    value: String,
    label: String
) {

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = value,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )

        Text(
            text = label,
            color = Color.White.copy(alpha = 0.8f)
        )

    }

}

@Composable
fun ActionCard(
    title: String,
    emoji: String
) {

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(18.dp)
                .width(90.dp)
        ) {

            Text(
                text = emoji,
                fontSize = 30.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = title,
                fontWeight = FontWeight.SemiBold
            )

        }

    }

}

@Composable
fun HealthCard(
    title: String,
    subtitle: String,
    color: Color
) {

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(18.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(color)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column {

                Text(
                    text = title,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = subtitle,
                    color = Color.Gray,
                    fontSize = 13.sp
                )

            }

        }

    }

}