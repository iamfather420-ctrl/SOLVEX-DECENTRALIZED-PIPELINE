package org.solvex.solvexnode.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessagingUI(modifier: Modifier = Modifier, sendPacketViaBridge: (String, String) -> Unit) {
    var recipient by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    val messageLog = remember { mutableStateListOf<Pair<String, String>>() }

    val ExecutiveGold = Color(0xFFD4AF37)
    val ObsidianBlack = Color(0xFF09090B)
    val GlassGray = Color(0xFF1E1E24)

    Column(modifier = modifier.fillMaxSize().background(ObsidianBlack).padding(16.dp)) {
        Text("CIPHER TEXT LOG /dev/smd0", color = ExecutiveGold, fontFamily = FontFamily.Serif, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedTextField(
            value = recipient,
            onValueChange = { recipient = it },
            label = { Text("RECIPIENT MSISDN", color = Color.Gray) },
            textStyle = TextStyle(color = Color.White, fontFamily = FontFamily.Monospace),
            colors = TextFieldDefaults.outlinedTextFieldColors(
                focusedBorderColor = ExecutiveGold,
                unfocusedBorderColor = GlassGray,
                containerColor = GlassGray.copy(alpha = 0.5f)
            ),
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp))
        )
        Spacer(modifier = Modifier.height(8.dp))
        
        OutlinedTextField(
            value = message,
            onValueChange = { message = it },
            label = { Text("ENCRYPTED PAYLOAD", color = Color.Gray) },
            textStyle = TextStyle(color = Color.White, fontFamily = FontFamily.Monospace),
            colors = TextFieldDefaults.outlinedTextFieldColors(
                focusedBorderColor = ExecutiveGold,
                unfocusedBorderColor = GlassGray,
                containerColor = GlassGray.copy(alpha = 0.5f)
            ),
            modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(4.dp))
        )
        Spacer(modifier = Modifier.height(16.dp))
        
        Button(
            onClick = {
                sendPacketViaBridge(recipient, message)
                logEventToConsensusVault("MessagingUI_Send", "Dest: $recipient - Size: ${message.toByteArray().size} bytes")
                messageLog.add(0, Pair(recipient, message))
                message = ""
            },
            enabled = recipient.isNotBlank() && message.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = ExecutiveGold, contentColor = ObsidianBlack),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth().height(64.dp).shadow(12.dp)
        ) {
            Icon(Icons.Filled.Send, contentDescription = "Send", modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text("AUTHORIZE TRANSMISSION", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, fontSize = 16.sp)
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider(color = ExecutiveGold.copy(alpha = 0.4f), thickness = 2.dp)
        Spacer(modifier = Modifier.height(16.dp))
        
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(messageLog) { log ->
                AnimatedMessageCard(target = log.first, payload = log.second, gold = ExecutiveGold, glass = GlassGray)
            }
        }
    }
}

@Composable
fun AnimatedMessageCard(target: String, payload: String, gold: Color, glass: Color) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = slideInHorizontally(initialOffsetX = { 400 }) + fadeIn()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .background(glass, RoundedCornerShape(12.dp))
                .border(2.dp, gold.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                .padding(16.dp)
                .shadow(4.dp, RoundedCornerShape(12.dp))
        ) {
            Column {
                Text("TO: $target", color = gold, fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(payload, color = Color.White, fontSize = 15.sp, fontFamily = FontFamily.SansSerif)
            }
        }
    }
}

private fun logEventToConsensusVault(action: String, data: String) {
    try {
        val vaultPath = File(System.getProperty("user.home"), ".agate_node/vault")
        if (!vaultPath.exists()) vaultPath.mkdirs()
        
        val ledgerFile = File(vaultPath, "consensus_memory.json")
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        
        val logEntry = JSONObject().apply {
            put("timestamp", timestamp)
            put("status", "SECURE_EXECUTION")
            put("payload", JSONObject().apply {
                put("action", action)
                put("data", data)
                put("hardware", "/dev/smd0_bridge")
            })
        }
        
        FileOutputStream(ledgerFile, true).bufferedWriter().use { out ->
            out.append(logEntry.toString() + "\n")
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
