package com.example.myapplication

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.*
import android.net.Uri
import android.os.*
import android.telephony.SmsManager
import android.view.Gravity
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.LocationServices
import kotlin.math.abs

class AutoSOSMonitorActivity : ComponentActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accel = FloatArray(3)
    private var gyro = FloatArray(3)
    private var triggered = false

    private lateinit var police: String
    private lateinit var hospital: String
    private lateinit var fam1: String
    private lateinit var fam2: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("AutoSOSPrefs", MODE_PRIVATE)
        val name = prefs.getString("name", "Rider") ?: "Rider"

        police = prefs.getString("police", "112") ?: "112"
        hospital = prefs.getString("hospital", "108") ?: "108"
        fam1 = prefs.getString("family1", "") ?: ""
        fam2 = prefs.getString("family2", "") ?: ""

        ActivityCompat.requestPermissions(this, arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.SEND_SMS,
            Manifest.permission.CALL_PHONE
        ), 1)

        val tv = TextView(this).apply {
            text = "Hello $name 👋\nHave a Safe Ride 🏍️\nMonitoring Active..."
            gravity = Gravity.CENTER
            textSize = 18f
        }
        setContentView(tv)

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        sensorManager.registerListener(this,
            sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER),
            SensorManager.SENSOR_DELAY_NORMAL)
        sensorManager.registerListener(this,
            sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE),
            SensorManager.SENSOR_DELAY_NORMAL)
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (triggered) return

        if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) accel = event.values
        if (event.sensor.type == Sensor.TYPE_GYROSCOPE) gyro = event.values

        val tilt = abs(accel[0]) > 7 || abs(accel[1]) > 7
        val still = abs(gyro[0]) < 0.2 && abs(gyro[1]) < 0.2

        if (tilt && still) {
            triggered = true
            emergencyFlow()
        }
    }

    private fun emergencyFlow() {
        call(fam1)
        Handler(Looper.getMainLooper()).postDelayed({ call(fam1) }, 5000)
        Handler(Looper.getMainLooper()).postDelayed({ sendAlerts() }, 10000)
    }

    private fun sendAlerts() {
        val locClient = LocationServices.getFusedLocationProviderClient(this)
        locClient.lastLocation.addOnSuccessListener { loc ->
            val link = "https://maps.google.com/?q=${loc?.latitude},${loc?.longitude}"
            val msg = "🚨 Accident Detected!\nLocation: $link"

            val sms = getSystemService(SmsManager::class.java)
            listOf(fam1, fam2).forEach { sms.sendTextMessage(it, null, msg, null, null) }

            call(police)
            call(hospital)
        }
    }

    private fun call(num: String) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
            == PackageManager.PERMISSION_GRANTED)
            startActivity(Intent(Intent.ACTION_CALL, Uri.parse("tel:$num")))
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
