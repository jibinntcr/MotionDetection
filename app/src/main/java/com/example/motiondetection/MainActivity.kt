package com.example.motiondetection

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.motiondetection.ui.theme.MotionDetectionTheme

// BITS Pilani Colors
val BITS_Blue = Color(0xFF003366)
val BITS_Yellow = Color(0xFFFFD700)

class MainActivity : ComponentActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null

    // State variables for real-time UI updates
    private var xVal by mutableStateOf(0f)
    private var yVal by mutableStateOf(0f)
    private var zVal by mutableStateOf(0f)
    private var statusText by mutableStateOf("Device is Stable")

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // TASK 1 & 2: Get SensorManager and Accelerometer
        sensorManager = getSystemService(SensorManager::class.java)
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        enableEdgeToEdge()
        setContent {
            MotionDetectionTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = { Text("CS 15 | SDPD MOTION", color = Color.White, fontWeight = FontWeight.Bold) },
                            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = BITS_Blue)
                        )
                    },
                    bottomBar = {
                        BottomAppBar(containerColor = BITS_Blue) {
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text("Developed by SDPD Faculty Team", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                            }
                        }
                    }
                ) { innerPadding ->
                    MotionDisplay(xVal, yVal, zVal, statusText, Modifier.padding(innerPadding))
                }
            }
        }
    }

    // TASK 4: Register listener to start monitoring
    override fun onResume() {
        super.onResume()
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    // TASK 5: Unregister listener to save battery
    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    // TASK 3: Listen to real-time hardware changes
    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            xVal = it.values[0] // Left / Right
            yVal = it.values[1] // Up / Down
            zVal = it.values[2] // Forward / Backward

            // Logic: Detect strong movement (Shake)
            statusText = if (xVal > 10 || yVal > 10 || zVal > 10) {
                "DEVICE IS MOVING"
            } else {
                "Device is Stable"
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}

@Composable
fun MotionDisplay(x: Float, y: Float, z: Float, status: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BITS_Blue, Color.Black))),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.padding(24.dp).fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
            border = androidx.compose.foundation.BorderStroke(1.dp, BITS_Yellow.copy(alpha = 0.2f))
        ) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Hardware: Accelerometer", color = BITS_Yellow, fontWeight = FontWeight.Bold)
                Text("Real-time X, Y, Z Analysis", color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp)

                Spacer(modifier = Modifier.height(30.dp))

                SensorRow("X-Axis:", x)
                SensorRow("Y-Axis:", y)
                SensorRow("Z-Axis:", z)

                Spacer(modifier = Modifier.height(30.dp))

                Text(
                    text = status,
                    color = if (status == "Device is Stable") Color.Gray else BITS_Yellow,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
            }
        }
    }
}

@Composable
fun SensorRow(label: String, value: Float) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.White)
        Text("%.2f".format(value), color = BITS_Yellow, fontWeight = FontWeight.Bold)
    }
}