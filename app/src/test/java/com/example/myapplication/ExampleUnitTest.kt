package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class SetupActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            SetupScreen()
        }
    }

    @Composable
    fun SetupScreen() {
        var name by remember { mutableStateOf("") }
        var emergencyNumber by remember { mutableStateOf("") }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.Center
        ) {

            Text(text = "One-Time Setup", style = MaterialTheme.typography.headlineMedium)

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Your Name") }
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = emergencyNumber,
                onValueChange = { emergencyNumber = it },
                label = { Text("Emergency Contact Number") }
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(onClick = {
                // TEMP: move to main screen
                startActivity(Intent(this@SetupActivity, MainActivity::class.java))
                finish()
            }) {
                Text("Save & Continue")
            }
        }
    }
}
