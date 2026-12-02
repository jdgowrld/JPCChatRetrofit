package com.example.gamesretrofit.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gamesretrofit.network.RetrofitClient
import com.example.gamesretrofit.viewmodel.ChatViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: ChatViewModel,
    onLoginSuccess: () -> Unit
) {
    val context = LocalContext.current
    var username by remember { mutableStateOf("") }
    var showUrlDialog by remember { mutableStateOf(false) }
    var urlInput by remember { mutableStateOf(RetrofitClient.API_URL) }
    var tiempoUltimoClic by remember { mutableLongStateOf(0L) }

    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearError()
        }
    }

    Scaffold(
        containerColor = Color(0xFF121212),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF18181A),
                    titleContentColor = Color.White
                ),
                title = { Text("Chat Kotlin / Laravel") },
                actions = {
                    IconButton(
                        onClick = {
                            val tiempoActual = System.currentTimeMillis()
                            if (tiempoActual - tiempoUltimoClic > 1000) {
                                tiempoUltimoClic = tiempoActual
                                urlInput = RetrofitClient.API_URL
                                showUrlDialog = true
                            }
                        }
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = "Configurar IP", tint = Color.White)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E22))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Login",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF25D366)
                    )

                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Nombre User") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            val tiempoActual = System.currentTimeMillis()
                            if (tiempoActual - tiempoUltimoClic > 1000) {
                                tiempoUltimoClic = tiempoActual
                                viewModel.login(username, onLoginSuccess)
                            }
                        },
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF25D366),
                            contentColor = Color.Black
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.Black, strokeWidth = 2.dp)
                        } else {
                            Text("Ingresar", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showUrlDialog) {
        AlertDialog(
            onDismissRequest = { showUrlDialog = false },
            title = { Text("URL del Servidor API") },
            text = {
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text("Ej. http://192.168.1.7:8000/api/") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val tiempoActual = System.currentTimeMillis()
                        if (tiempoActual - tiempoUltimoClic > 1000) {
                            tiempoUltimoClic = tiempoActual
                            if (urlInput.isNotBlank()) {
                                RetrofitClient.updateBaseUrl(urlInput.trim())
                                showUrlDialog = false
                                Toast.makeText(context, "URL actualizada", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        val tiempoActual = System.currentTimeMillis()
                        if (tiempoActual - tiempoUltimoClic > 1000) {
                            tiempoUltimoClic = tiempoActual
                            showUrlDialog = false
                        }
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}