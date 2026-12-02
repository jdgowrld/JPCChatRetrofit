package com.example.gamesretrofit.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gamesretrofit.data.MessageDTO
import com.example.gamesretrofit.viewmodel.ChatViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsState()
    val messages by viewModel.messages.collectAsState()
    val cooldownSeconds by viewModel.cooldownSeconds.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var messageText by remember { mutableStateOf("") }
    var tiempoUltimoClic by remember { mutableLongStateOf(0L) }
    val listState = rememberLazyListState()

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearError()
        }
    }

    // Polling híbrido: carga inicial y actualización periódica cada 2.5s mientras la pantalla está activa
    LaunchedEffect(currentUser?.id) {
        viewModel.loadMessages(silent = false)
        while (isActive) {
            delay(2500L)
            viewModel.loadMessages(silent = true)
        }
    }

    // Auto-scroll al último mensaje cuando llegan mensajes nuevos
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        containerColor = Color(0xFF0B141A),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1F2C34),
                    titleContentColor = Color.White
                ),
                title = {
                    Column {
                        Text("Sala General", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(
                            text = "Conectado como: ${currentUser?.username ?: ""}",
                            fontSize = 12.sp,
                            color = Color(0xFF25D366)
                        )
                    }
                },
                actions = {
                    // Botón manual GET del pizarrón
                    IconButton(
                        onClick = {
                            val tiempoActual = System.currentTimeMillis()
                            if (tiempoActual - tiempoUltimoClic > 1000) {
                                tiempoUltimoClic = tiempoActual
                                viewModel.loadMessages(silent = false)
                            }
                        }
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "GET Mensajes", tint = Color.White)
                    }
                    IconButton(
                        onClick = {
                            val tiempoActual = System.currentTimeMillis()
                            if (tiempoActual - tiempoUltimoClic > 1000) {
                                tiempoUltimoClic = tiempoActual
                                viewModel.logout()
                                onLogout()
                            }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Salir", tint = Color(0xFFEF5350))
                    }
                }
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1F2C34))
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    placeholder = { Text("Escribe un mensaje...") },
                    maxLines = 3,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))

                val canSend = cooldownSeconds == 0 && messageText.isNotBlank()
                Button(
                    onClick = {
                        val tiempoActual = System.currentTimeMillis()
                        if (tiempoActual - tiempoUltimoClic > 1000) {
                            tiempoUltimoClic = tiempoActual
                            viewModel.sendMessage(messageText) {
                                messageText = ""
                            }
                        }
                    },
                    enabled = canSend,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF25D366),
                        contentColor = Color.Black,
                        disabledContainerColor = Color(0xFF2A3942),
                        disabledContentColor = Color.LightGray
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    if (cooldownSeconds > 0) {
                        Text("${cooldownSeconds}s", fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "POST Mensaje")
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val isMine = msg.user_id == currentUser?.id
                MessageBubble(message = msg, isMine = isMine)
            }
        }
    }
}

@Composable
fun MessageBubble(message: MessageDTO, isMine: Boolean) {
    val senderName = message.user?.username ?: "Usuario"
    val alignment = if (isMine) Alignment.End else Alignment.Start
    val bubbleColor = if (isMine) Color(0xFF005C4B) else Color(0xFF202C33)
    val nameColor = if (isMine) Color(0xFF80CBC4) else Color(0xFFFFB74D)
    val bubbleShape = if (isMine) {
        RoundedCornerShape(topStart = 16.dp, topEnd = 4.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
    } else {
        RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Surface(
            color = bubbleColor,
            shape = bubbleShape,
            modifier = Modifier.widthIn(min = 110.dp, max = 290.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text(
                    text = "$senderName say:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = nameColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = message.content,
                    fontSize = 15.sp,
                    color = Color.White
                )
            }
        }
    }
}
