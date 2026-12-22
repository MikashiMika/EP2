package com.example.seatplanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Seat(
    val id: Int,
    val label: String,
    val occupant: String = "",
    val isBlocked: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                SeatPlannerScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeatPlannerScreen() {
    var rows by remember { mutableIntStateOf(4) }
    var cols by remember { mutableIntStateOf(5) }
    var seats by remember(rows, cols) {
        mutableStateOf(
            List(rows * cols) { index ->
                val r = (index / cols) + 1
                val c = (index % cols) + 1
                Seat(id = index, label = "R${r}C${c}")
            }
        )
    }

    var selectedSeatIndex by remember { mutableStateOf<Int?>(null) }
    var swapSourceIndex by remember { mutableStateOf<Int?>(null) }
    var nameInput by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("จัดเก้าอี้ประชุม", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(onClick = { if (rows > 1) rows-- }) { Text("- แถว") }
                    Text("แถว: $rows", modifier = Modifier.align(Alignment.CenterVertically))
                    Button(onClick = { if (rows < 12) rows++ }) { Text("+ แถว") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(onClick = { if (cols > 1) cols-- }) { Text("- ที่") }
                    Text("คอลัมน์: $cols", modifier = Modifier.align(Alignment.CenterVertically))
                    Button(onClick = { if (cols < 10) cols++ }) { Text("+ ที่") }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E293B), RoundedCornerShape(8.dp))
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("เวที / โต๊ะประธาน", color = Color.White, fontWeight = FontWeight.Medium)
            }

            if (swapSourceIndex != null) {
                val src = seats[swapSourceIndex!!]
                AssistChip(
                    onClick = { swapSourceIndex = null },
                    label = { Text("กำลังย้ายจาก ${src.label} — แตะเก้าอี้ปลายทาง (แตะชิปเพื่อยกเลิก)") }
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val rowChunks = seats.chunked(cols)
                itemsIndexed(rowChunks) { _, rowSeats ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rowSeats.forEach { seat ->
                            val isSelected = selectedSeatIndex == seat.id
                            val bgColor = when {
                                seat.isBlocked -> Color(0xFFE2E8F0)
                                seat.occupant.isNotBlank() -> Color(0xFFDCFCE7)
                                else -> Color(0xFFF8FAFC)
                            }
                            val borderColor = when {
                                swapSourceIndex == seat.id -> Color(0xFFEA580C)
                                isSelected -> Color(0xFF2563EB)
                                else -> Color(0xFF94A3B8)
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(64.dp)
                                    .background(bgColor, RoundedCornerShape(8.dp))
                                    .border(2.dp, borderColor, RoundedCornerShape(8.dp))
                                    .clickable {
                                        val source = swapSourceIndex
                                        if (source != null && source != seat.id) {
                                            val updated = seats.toMutableList()
                                            val a = updated[source]
                                            val b = updated[seat.id]
                                            updated[source] = a.copy(occupant = b.occupant, isBlocked = b.isBlocked)
                                            updated[seat.id] = b.copy(occupant = a.occupant, isBlocked = a.isBlocked)
                                            seats = updated
                                            swapSourceIndex = null
                                        } else {
                                            selectedSeatIndex = seat.id
                                            nameInput = seat.occupant
                                        }
                                    }
                                    .padding(4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(seat.label, fontSize = 11.sp, color = Color(0xFF475569))
                                Text(
                                    text = if (seat.isBlocked) "งดใช้" else seat.occupant.ifBlank { "ว่าง" },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            selectedSeatIndex?.let { idx ->
                val seat = seats[idx]
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("จัดการที่นั่ง ${seat.label}", fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text("ชื่อผู้เข้าร่วมประชุม") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val updated = seats.toMutableList()
                                    updated[idx] = seat.copy(occupant = nameInput.trim(), isBlocked = false)
                                    seats = updated
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("บันทึก") }

                            OutlinedButton(
                                onClick = { swapSourceIndex = idx },
                                modifier = Modifier.weight(1f)
                            ) { Text("สลับที่") }

                            OutlinedButton(
                                onClick = {
                                    val updated = seats.toMutableList()
                                    updated[idx] = seat.copy(isBlocked = !seat.isBlocked, occupant = "")
                                    seats = updated
                                    nameInput = ""
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text(if (seat.isBlocked) "เปิดใช้" else "งดใช้") }
                        }
                    }
                }
            }
        }
    }
}
