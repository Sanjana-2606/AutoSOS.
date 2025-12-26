package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

class SetupActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("AutoSOSPrefs", MODE_PRIVATE)
        if (prefs.getBoolean("step2_done", false)) {
            startActivity(Intent(this, AutoSOSMonitorActivity::class.java))
            finish()
            return
        }

        setContent {
            var police by remember { mutableStateOf("") }
            var hospital by remember { mutableStateOf("") }
            var fam1 by remember { mutableStateOf("") }
            var fam2 by remember { mutableStateOf("") }
            var error by remember { mutableStateOf(false) }

            Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {

                OutlinedTextField(police, { police = it; error = false }, label = { Text("Police") }, isError = error && police.isBlank())
                OutlinedTextField(hospital, { hospital = it; error = false }, label = { Text("Hospital") }, isError = error && hospital.isBlank())
                OutlinedTextField(fam1, { fam1 = it; error = false }, label = { Text("Family 1") }, isError = error && fam1.isBlank())
                OutlinedTextField(fam2, { fam2 = it; error = false }, label = { Text("Family 2") }, isError = error && fam2.isBlank())

                if (error) Text("Required to fill all fields", color = MaterialTheme.colorScheme.error)

                Button(onClick = {
                    if (police.isBlank() || hospital.isBlank() || fam1.isBlank() || fam2.isBlank())
                        error = true
                    else {
                        prefs.edit()
                            .putString("police", police)
                            .putString("hospital", hospital)
                            .putString("family1", fam1)
                            .putString("family2", fam2)
                            .putBoolean("step2_done", true)
                            .apply()

                        startActivity(Intent(this@SetupActivity, AutoSOSMonitorActivity::class.java))
                        finish()
                    }
                }) { Text("Save ➡") }
            }
        }
    }
}
