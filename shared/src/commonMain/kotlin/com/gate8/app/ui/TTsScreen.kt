package com.gate8.app.ui
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.gate8.app.network.Gate8ApiClient

data class KokoroVoice(val id: String, val displayName: String, val description: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview
fun TtsScreen() {

    val apiClient = remember { Gate8ApiClient() }
    val scope = rememberCoroutineScope()

    // State variables
    var textInput by remember { mutableStateOf("The future belongs to those who believe in the beauty of their dreams.") }
    var speedValue by remember { mutableFloatStateOf(1.0f) }
    var loadingState by remember { mutableStateOf(false) }
    var generatedFilename by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val availableVoices = listOf(
        KokoroVoice("am_michael", "Michael (US)", "English Male • Powered by Kokoro"),
        KokoroVoice("af_bella", "Bella (US)", "English Female • Powered by Kokoro")
    )
    var selectedVoice by remember { mutableStateOf(availableVoices[0]) }
    var isVoiceDropdownExpanded by remember { mutableStateOf(false) }

    val maxChars = 5000

    // Theme Colors matching the design
    val primaryPurple = Color(0xFF6B4CD9)
    val lightPurple = Color(0xFFF3F0FF)
    val bgLight = Color(0xFFFAFAFC)
    val textDark = Color(0xFF1E1E1E)
    val textMuted = Color(0xFF757575)
    val successGreen = Color(0xFF2E7D32)
    val successBg = Color(0xFFE8F5E9)

    Surface(modifier = Modifier.fillMaxSize(), color = bgLight) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // --- HEADER SECTION (Unchanged) ---
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("TTS Hub", color = primaryPurple, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Surface(color = successBg, shape = RoundedCornerShape(12.dp)) {
                        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(modifier = Modifier.size(8.dp).background(successGreen, CircleShape))
                            Text("Online", color = successGreen, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Text("Local AI Speech Synthesis", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = textDark)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.Computer, contentDescription = null, modifier = Modifier.size(16.dp), tint = textMuted)
                    Text("Mac Mini", color = textMuted, fontSize = 13.sp)
                    Text("•", color = textMuted)
                    Box(modifier = Modifier.size(6.dp).background(successGreen, CircleShape))
                    Text("Connected", color = successGreen, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }

            // --- TEXT INPUT SECTION ---
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Text", color = textDark, fontWeight = FontWeight.Medium)
                    Text("${textInput.length} characters", color = textMuted, fontSize = 13.sp)
                }
                OutlinedTextField(
                    value = textInput,
                    onValueChange = { if (it.length <= maxChars) textInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = Color.Transparent, focusedContainerColor = Color.Transparent,
                        unfocusedBorderColor = Color(0xFFE0E0E0), focusedBorderColor = primaryPurple
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
                Text("${textInput.length} / $maxChars characters", color = textMuted, fontSize = 12.sp)
            }

            // --- INTERACTIVE VOICE SELECTOR ---
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Voice", color = textDark, fontWeight = FontWeight.Medium)
                Box {
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable { isVoiceDropdownExpanded = true },
                        color = lightPurple, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, Color(0xFFE5DEFF))
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(40.dp).background(Color(0xFFD1C4FF), CircleShape), contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = primaryPurple)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(selectedVoice.displayName, fontWeight = FontWeight.Bold, color = textDark)
                                Text(selectedVoice.description, fontSize = 12.sp, color = textMuted)
                            }
                            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = textMuted)
                        }
                    }

                    // The actual Dropdown Menu
                    DropdownMenu(
                        expanded = isVoiceDropdownExpanded,
                        onDismissRequest = { isVoiceDropdownExpanded = false },
                        modifier = Modifier.fillMaxWidth(0.9f).background(Color.White)
                    ) {
                        availableVoices.forEach { voice ->
                            DropdownMenuItem(
                                text = { Text(voice.displayName, fontWeight = FontWeight.Bold, color = textDark) },
                                onClick = {
                                    selectedVoice = voice
                                    isVoiceDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // --- SPEED CONTROL ---
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Speed", color = textDark, fontWeight = FontWeight.Medium)
                    Surface(color = lightPurple, shape = RoundedCornerShape(8.dp)) {
                        Text("${((speedValue * 10).roundToInt() / 10.0)}x", color = primaryPurple, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), fontWeight = FontWeight.Bold)
                    }
                }
                Slider(
                    value = speedValue,
                    onValueChange = { speedValue = it },
                    valueRange = 0.5f..2.0f,
                    colors = SliderDefaults.colors(thumbColor = primaryPurple, activeTrackColor = primaryPurple, inactiveTrackColor = Color(0xFFE0E0E0))
                )
            }

            // --- ERROR BANNER ---
            errorMessage?.let { message ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer), shape = RoundedCornerShape(12.dp)) {
                    Text(text = message, modifier = Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodySmall)
                }
            }

            // --- INTERACTIVE GENERATE BUTTON ---
            Button(
                onClick = {
                    errorMessage = null
                    loadingState = true
                    scope.launch {
                        try {
                            val response = apiClient.generateSpeech(
                                text = textInput,
                                voice = selectedVoice.id,
                                speed = speedValue
                            )
                            if (response != null && response.status == "success") {
                                generatedFilename = response.filename
                            } else {
                                errorMessage = "Server failed to generate speech."
                            }
                        } catch (e: Exception) {
                            errorMessage = "Couldn't reach the TTS server. Retry."
                        } finally {
                            loadingState = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                enabled = textInput.isNotBlank() && !loadingState,
                colors = ButtonDefaults.buttonColors(containerColor = primaryPurple, disabledContainerColor = primaryPurple.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (loadingState) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Generating...", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generate Speech", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }

            // --- DYNAMIC LAST GENERATED CARD ---
            generatedFilename?.let { filename ->
                Divider(color = Color(0xFFEBEBEB), thickness = 1.dp)

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.AccessTime, contentDescription = null, modifier = Modifier.size(18.dp), tint = textDark)
                            Text("Last Generated", fontWeight = FontWeight.Bold, color = textDark)
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color(0xFFF0F0F0))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                                Box(modifier = Modifier.size(48.dp).background(lightPurple, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = primaryPurple)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(filename, fontWeight = FontWeight.Bold, color = textDark)
                                        Surface(color = successBg, shape = RoundedCornerShape(6.dp)) {
                                            Text("Ready", color = successGreen, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                    }
                                }
                            }
                            // Action Buttons
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { /* Play Logic */ }, modifier = Modifier.weight(1f), border = BorderStroke(1.dp, lightPurple), shape = RoundedCornerShape(8.dp)) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = primaryPurple, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Play", color = primaryPurple)
                                }
                                OutlinedButton(onClick = { /* Download Logic */ }, modifier = Modifier.weight(1f), border = BorderStroke(1.dp, lightPurple), shape = RoundedCornerShape(8.dp)) {
                                    Icon(Icons.Outlined.Download, contentDescription = null, tint = primaryPurple, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Save", color = primaryPurple)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}