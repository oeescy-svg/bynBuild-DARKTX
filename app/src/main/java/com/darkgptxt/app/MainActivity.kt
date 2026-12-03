package com.darkgptxt.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.darkgptxt.app.data.ChatViewModel

private val Ink = Color(0xFF090B12)
private val Panel = Color(0xFF171B28)
private val Accent = Color(0xFF8B5CF6)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DarkGPTApp() }
    }
}

@Composable
fun DarkGPTApp(vm: ChatViewModel = androidx.lifecycle.viewmodel.compose.viewModel()) {
    var user by remember { mutableStateOf(FirebaseAuth.getInstance().currentUser) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent, background = Ink, surface = Panel,
            onBackground = Color.White, onSurface = Color.White
        )
    ) {
        if (user == null) {
            Column(
                Modifier.fillMaxSize().background(Ink).padding(24.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text("DARK GPT XT", style = MaterialTheme.typography.headlineLarge)
                Text("Sign in or create your account", color = Color.LightGray)
                Spacer(Modifier.height(24.dp))
                OutlinedTextField(
                    value = email, onValueChange = { email = it },
                    modifier = Modifier.fillMaxWidth(), label = { Text("Email") },
                    singleLine = true
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = password, onValueChange = { password = it },
                    modifier = Modifier.fillMaxWidth(), label = { Text("Password") },
                    singleLine = true
                )
                error?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        error = null
                        if (email.isBlank() || password.length < 6) {
                            error = "Enter a valid email and a password with at least 6 characters."
                        } else {
                            busy = true
                            FirebaseAuth.getInstance().signInWithEmailAndPassword(email.trim(), password)
                                .addOnCompleteListener { task ->
                                    busy = false
                                    if (task.isSuccessful) user = FirebaseAuth.getInstance().currentUser
                                    else error = task.exception?.localizedMessage ?: "Sign-in failed."
                                }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(), enabled = !busy
                ) { Text(if (busy) "Please wait…" else "Sign in") }
                OutlinedButton(
                    onClick = {
                        error = null
                        if (email.isBlank() || password.length < 6) {
                            error = "Enter a valid email and a password with at least 6 characters."
                        } else {
                            busy = true
                            FirebaseAuth.getInstance().createUserWithEmailAndPassword(email.trim(), password)
                                .addOnCompleteListener { task ->
                                    busy = false
                                    if (task.isSuccessful) user = FirebaseAuth.getInstance().currentUser
                                    else error = task.exception?.localizedMessage ?: "Account creation failed."
                                }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(), enabled = !busy
                ) { Text("Create account") }
                Spacer(Modifier.height(12.dp))
                Text("Use your own account. Never share your password.", color = Color.Gray,
                    style = MaterialTheme.typography.labelSmall)
            }
        } else {
            ChatScreen(vm = vm, onSignOut = {
                FirebaseAuth.getInstance().signOut()
                user = null
                password = ""
            })
        }
    }
}

@Composable
private fun ChatScreen(vm: ChatViewModel, onSignOut: () -> Unit) {
    var input by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().background(Ink).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("DARK GPT XT", style = MaterialTheme.typography.headlineSmall)
                Text("Your all-in-one AI assistant", color = Color.LightGray)
            }
            Surface(color = Accent.copy(alpha = .18f), shape = RoundedCornerShape(50)) {
                Text("PREMIUM • $5/mo", Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    color = Color(0xFFC4B5FD))
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onSignOut) { Text("Sign out") }
        }
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(vm.messages) { message ->
                Surface(
                    color = if (message.fromUser) Color(0xFF29213D) else Panel,
                    shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()
                ) { Text(message.text, Modifier.padding(14.dp)) }
            }
        }
        if (vm.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = input, onValueChange = { input = it },
                modifier = Modifier.weight(1f), placeholder = { Text("Ask DARK GPT XT…") },
                maxLines = 4
            )
            IconButton(
                onClick = {
                    val prompt = input.trim()
                    if (prompt.isNotEmpty()) { input = ""; vm.send(prompt) }
                }, enabled = !vm.loading
            ) { Icon(Icons.Default.Send, contentDescription = "Send") }
        }
        Spacer(Modifier.height(8.dp))
        Text("AI can make mistakes. Do not share passwords or private keys.",
            style = MaterialTheme.typography.labelSmall, color = Color.Gray)
    }
}
