package com.example.battery

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val viewModel: BatteryViewModel by viewModels()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _: Boolean -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    BatteryDashboard(
                        viewModel = viewModel,
                        onStartService = { startMonitorService() },
                        onStopService = { stopMonitorService() }
                    )
                }
            }
        }
    }

    private fun startMonitorService() {
        val sessionId = System.currentTimeMillis()
        viewModel.startNewSession(sessionId)
        val intent = Intent(this, BatteryMonitorService::class.java).apply {
            putExtra("SESSION_ID", sessionId)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }

    private fun stopMonitorService() {
        val intent = Intent(this, BatteryMonitorService::class.java).apply {
            action = "STOP_SERVICE"
        }
        startService(intent)
    }
}

@Composable
fun BatteryDashboard(
    viewModel: BatteryViewModel,
    onStartService: () -> Unit,
    onStopService: () -> Unit
) {
    val sessions by viewModel.allSessions.collectAsState()
    val logs by viewModel.currentSessionLogs.collectAsState()

    var isMonitoring by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Battery Monitor", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(onClick = { 
                isMonitoring = true
                onStartService()
            }, enabled = !isMonitoring) {
                Text("Start Session")
            }
            Button(onClick = { 
                isMonitoring = false
                onStopService()
            }, enabled = isMonitoring) {
                Text("Stop Session")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val maxW = logs.maxOfOrNull { it.wattage } ?: 0f
        val minW = logs.minOfOrNull { it.wattage } ?: 0f
        val avgW = if (logs.isNotEmpty()) logs.map { it.wattage }.average().toFloat() else 0f

        Text("Stats (Selected Session)", style = MaterialTheme.typography.titleMedium)
        Text("Max: ${"%.2f".format(maxW)} W")
        Text("Min: ${"%.2f".format(minW)} W")
        Text("Avg: ${"%.2f".format(avgW)} W")

        Spacer(modifier = Modifier.height(16.dp))
        
        Text("Graph", style = MaterialTheme.typography.titleMedium)
        WattageGraph(logs, modifier = Modifier.fillMaxWidth().height(200.dp))

        Spacer(modifier = Modifier.height(16.dp))
        
        Text("History Sessions", style = MaterialTheme.typography.titleMedium)
        val dateFormat = SimpleDateFormat("MMM dd, HH:mm:ss", Locale.getDefault())
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(sessions) { session ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Text(text = dateFormat.format(Date(session)), modifier = Modifier.weight(1f))
                    Button(onClick = { viewModel.selectSession(session) }) {
                        Text("View")
                    }
                }
            }
        }
    }
}

@Composable
fun WattageGraph(logs: List<BatteryLog>, modifier: Modifier = Modifier) {
    if (logs.isEmpty()) {
        Box(modifier = modifier) {
            Text("No data to graph")
        }
        return
    }

    val maxWattage = (logs.maxOfOrNull { it.wattage } ?: 10f).coerceAtLeast(10f)
    val minTime = logs.first().timestamp
    val maxTime = logs.last().timestamp
    val textMeasurer = rememberTextMeasurer()

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        val timeRange = (maxTime - minTime).toFloat().coerceAtLeast(1f)
        val path = Path()

        logs.forEachIndexed { index, log ->
            val x = ((log.timestamp - minTime) / timeRange) * width
            val y = height - ((log.wattage / maxWattage) * height)

            if (index == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }

        drawPath(
            path = path,
            color = Color.Blue,
            style = Stroke(width = 4f)
        )
        
        // Draw Max Y Axis Label
        drawText(
            textMeasurer = textMeasurer,
            text = "${"%.1f".format(maxWattage)} W",
            topLeft = Offset(0f, 0f),
            style = TextStyle(color = Color.Gray, fontSize = 12.sp)
        )
        
        // Draw Min Y Axis Label
        drawText(
            textMeasurer = textMeasurer,
            text = "0 W",
            topLeft = Offset(0f, height - 40f),
            style = TextStyle(color = Color.Gray, fontSize = 12.sp)
        )
    }
}
