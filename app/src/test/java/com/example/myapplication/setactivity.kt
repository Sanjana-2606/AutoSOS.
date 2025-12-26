package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class SetupActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("AutoSOSPrefs", MODE_PRIVATE)

        setContent {

            var police by remember { mutableStateOf("") }
            var hospital by remember { mutableStateOf("") }
            var family by remember { mutableStateOf("") }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text("🚨 Emergency Contacts", fontSize = 24.sp)
                Spacer(Modifier.height(20.dp))

                OutlinedTextField(
                    police, { police = it },
                    label = { Text("Police Number") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    hospital, { hospital = it },
                    label = { Text("Hospital Number") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    family, { family = it },
                    label = { Text("Family Number") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(28.dp))

                Button(
                    onClick = {
                        prefs.edit()
                            .putString("police", police)
                            .putString("hospital", hospital)
                            .putString("family", family)
                            .apply()

                        startActivity(
                            Intent(this@SetupActivity, AutoSOSMonitorActivity::class.java)
                        )
                        finish()
                    },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Red
                    )
                ) {
                    Text("START AUTO SOS 🚨", fontSize = 16.sp)
                }
            }
        }
    }
}
}