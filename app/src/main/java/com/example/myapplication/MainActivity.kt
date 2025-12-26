package com.example.myapplication

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("AutoSOSPrefs", MODE_PRIVATE)
        if (prefs.getBoolean("step1_done", false)) {
            startActivity(Intent(this, SetupActivity::class.java))
            finish()
            return
        }

        requestPermissionsIfNeeded()

        setContent {
            var name by remember { mutableStateOf("") }
            var phone by remember { mutableStateOf("") }
            var error by remember { mutableStateOf(false) }

            Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {

                OutlinedTextField(name, { name = it; error = false }, label = { Text("Name") }, isError = error && name.isBlank())
                OutlinedTextField(phone, { phone = it; error = false }, label = { Text("Phone") }, isError = error && phone.isBlank())

                if (error) Text("Required to fill all fields", color = MaterialTheme.colorScheme.error)

                Button(onClick = {
                    if (name.isBlank() || phone.isBlank()) error = true
                    else {
                        prefs.edit()
                            .putString("name", name)
                            .putString("phone", phone)
                            .putBoolean("step1_done", true)
                            .apply()

                        startActivity(Intent(this@MainActivity, SetupActivity::class.java))
                        finish()
                    }
                }) { Text("Next ➡") }
            }
        }
    }

    private fun requestPermissionsIfNeeded() {
        val permissions = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.SEND_SMS,
            Manifest.permission.CALL_PHONE
        )

        val needed = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (needed.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, needed.toTypedArray(), 100)
        }
    }
}
