package org.solvex.solvexnode.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CallingUI(modifier: Modifier = Modifier, dialViaBridge: (String) -> Unit, terminateViaBridge: () -> Unit) {
    var dialNumber by remember { mutableStateOf("") }
    var callActive by remember { mutableStateOf(false) }

    val ExecutiveGold = Color(0xFFD4AF37)
    val ObsidianBlack = Color(0xFF09090B)
    val CrimsonAlert = Color(0xFF991B1B)

    val infiniteTransition = rememberInfiniteTransition(label = "radar")
    val radarRadius by infiniteTransition.animateFloat(
        initialValue = 50f,
        targetValue = 800f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radarRadius"
    )
    val radarAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radarAlpha"
    )

    Box(modifier = modifier.fillMaxSize().background(ObsidianBlack), contentAlignment = Alignment.Center) {
        if (callActive) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = ExecutiveGold.copy(alpha = radarAlpha),
                    radius = radarRadius,
                    style = Stroke(width = 6f)
                )
                drawCircle(
                    color = ExecutiveGold.copy(alpha = radarAlpha * 0.4f),
                    radius = radarRadius * 0.5f,
                    style = Stroke(width = 3f)
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            Text("SAT-LINK TERMINAL", color = ExecutiveGold, fontFamily = FontFamily.Serif, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text("ENCRYPTED AT CMD /dev/radio/", color = Color.Gray, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
            
            Spacer(modifier = Modifier.height(48.dp))
            
            OutlinedTextField(
                value = dialNumber,
                onValueChange = { dialNumber = it },
                label = { Text("TARGET IDENTIFIER", color = ExecutiveGold) },
                textStyle = TextStyle(color = Color.White, fontSize = 20.sp, fontFamily = FontFamily.Monospace, letterSpacing = 2.sp),
                enabled = !callActive,
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = ExecutiveGold,
                    unfocusedBorderColor = Color.DarkGray,
                    cursorColor = ExecutiveGold,
                    containerColor = Color(0xFF141416)
                ),
                modifier = Modifier.fillMaxWidth().shadow(12.dp, RoundedCornerShape(8.dp)).background(Color(0xFF141416))
            )
            
            Spacer(modifier = Modifier.height(64.dp))
            
            if (!callActive) {
                Executive3DButton(
                    text = "INITIATE TRANSMISSION",
                    baseColor = ExecutiveGold,
                    textColor = ObsidianBlack,
                    enabled = dialNumber.isNotBlank()
                ) {
                    dialViaBridge(dialNumber)
                    logEventToConsensusVault("CallingUI_Initiate", "Target: $dialNumber")
                    callActive = true
                }
            } else {
                Executive3DButton(
                    text = "ABORT // DISCONNECT",
                    baseColor = CrimsonAlert,
                    textColor = Color.White,
                    enabled = true
                ) {
                    terminateViaBridge()
                    logEventToConsensusVault("CallingUI_Terminate", "Target: $dialNumber")
                    callActive = false
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                val pulseAlpha by infiniteTransition.animateFloat(
                    initialValue = 0.3f, targetValue = 1f,
                    animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse), label = ""
                )
                Text("CONNECTION LIVE", color = CrimsonAlert.copy(alpha = pulseAlpha), fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            }
        }
    }
}

@Composable
fun Executive3DButton(text: String, baseColor: Color, textColor: Color, enabled: Boolean, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val scale by animateFloatAsState(if (isPressed) 0.95f else 1f, label = "buttonScale")
    val elevation = if (isPressed) 4.dp else 24.dp

    Box(
        modifier = Modifier
            .scale(scale)
            .shadow(if (enabled) elevation else 0.dp, CircleShape)
            .clip(CircleShape)
            .background(
                if (enabled) Brush.verticalGradient(listOf(baseColor, baseColor.copy(alpha = 0.6f))) 
                else Brush.verticalGradient(listOf(Color.DarkGray, Color.Gray))
            )
            .clickable(interactionSource = interactionSource, indication = null, enabled = enabled, onClick = onClick)
            .padding(vertical = 24.dp, horizontal = 48.dp)
            .border(2.dp, if (enabled) baseColor.copy(alpha = 0.8f) else Color.Transparent, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = if (enabled) textColor else Color.Black, fontFamily = FontFamily.Serif, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp, fontSize = 16.sp)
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
                put("hardware", "/dev/radio_bridge")
            })
        }
        
        FileOutputStream(ledgerFile, true).bufferedWriter().use { out ->
            out.append(logEntry.toString() + "\n")
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
