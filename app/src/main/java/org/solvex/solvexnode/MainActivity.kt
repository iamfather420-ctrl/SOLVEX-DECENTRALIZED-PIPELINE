package org.solvex.solvexnode

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Message
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import org.solvex.solvexnode.ui.BrowserView
import org.solvex.solvexnode.ui.CallingUI
import org.solvex.solvexnode.ui.MessagingUI

val ObsidianBlack = Color(0xFF09090B)
val ExecutiveGold = Color(0xFFD4AF37)
val PlatinumGrey = Color(0xFF27272A)
val AlertCrimson = Color(0xFF991B1B)

class MainActivity : ComponentActivity() {
    // In a real implementation this would hold the connected service
    private var agateBridgeService: Any? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AgateCoreApp(agateBridgeService)
        }
    }
}

@Composable
fun AgateCoreApp(agateBridgeService: Any?) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "browser"

    val tabs = listOf(
        Triple("UPLINK", Icons.Filled.Language, "browser"),
        Triple("COMM", Icons.Filled.Call, "calling"),
        Triple("INTEL", Icons.Filled.Message, "messaging")
    )

    Box(modifier = Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(ObsidianBlack, Color.Black))
        )) {
        
        Column(modifier = Modifier.fillMaxSize()) {
            HeaderBar()
            Box(modifier = Modifier.weight(1f)) {
                NavHost(navController = navController, startDestination = "browser") {
                    composable("browser") {
                        BrowserView(modifier = Modifier.fillMaxSize(), agateBridgeService = agateBridgeService)
                    }
                    composable("calling") {
                        CallingUI(
                            modifier = Modifier.fillMaxSize(),
                            dialViaBridge = { /* Invoke agateBridgeService AT_CALL */ },
                            terminateViaBridge = { /* Invoke agateBridgeService AT_HANGUP */ }
                        )
                    }
                    composable("messaging") {
                        MessagingUI(
                            modifier = Modifier.fillMaxSize(),
                            sendPacketViaBridge = { recipient, message -> /* Invoke agateBridgeService dispatch */ }
                        )
                    }
                }
            }
            ExecutiveBottomGrid(
                tabs = tabs,
                currentRoute = currentRoute,
                navController = navController
            )
        }
    }
}

@Composable
fun HeaderBar() {
    Column(
        modifier = Modifier.fillMaxWidth().background(ObsidianBlack).padding(top = 32.dp, bottom = 16.dp, start = 16.dp, end = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val infiniteTransition = rememberInfiniteTransition(label = "pulse")
        val alpha by infiniteTransition.animateFloat(
            initialValue = 0.5f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1500, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "alphaPulse"
        )
        Text("AAEG / EXECUTIVE NODE", color = ExecutiveGold.copy(alpha = alpha), fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text("SECURE PIPELINE // ZERO TRUST", color = Color.Gray, fontSize = 10.sp, fontFamily = FontFamily.Monospace, letterSpacing = 2.sp)
    }
}

@Composable
fun ExecutiveBottomGrid(tabs: List<Triple<String, ImageVector, String>>, currentRoute: String, navController: NavHostController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { tab ->
            val isSelected = currentRoute == tab.third
            val scale by animateFloatAsState(if (isSelected) 1.25f else 1.0f, label = "scale")
            val color by animateColorAsState(if (isSelected) ExecutiveGold else Color.DarkGray, label = "color")

            Column(
                modifier = Modifier
                    .scale(scale)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { 
                        navController.navigate(tab.third) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(tab.second, contentDescription = tab.first, tint = color, modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.height(6.dp))
                Text(tab.first, color = color, fontSize = 9.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                if (isSelected) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(modifier = Modifier.size(4.dp).clip(RoundedCornerShape(2.dp)).background(color))
                }
            }
        }
    }
}
