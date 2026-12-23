package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.MoodAnalysisResult
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.DancingScriptFontFamily
import com.example.ui.theme.DarkInkGold
import com.example.ui.theme.DarkParchmentBorder
import com.example.ui.theme.DarkParchmentSurface
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentDark
import com.example.ui.theme.GoldAccentLight
import com.example.ui.theme.InkBlueBlack
import com.example.ui.theme.InkChestnut
import com.example.ui.theme.InkSepiaDark
import com.example.ui.theme.LeatherBrown
import com.example.ui.theme.LeatherDark
import com.example.ui.theme.LeatherLight
import com.example.ui.theme.LeatherWarm
import com.example.ui.theme.ParchmentDark
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentMedium
import com.example.ui.viewmodel.DiaryViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class MoodOption(
    val name: String,
    val emoji: String,
    val defaultScore: Float,
    val description: String,
    val colorHex: Long
)

val PRESET_MOODS = listOf(
    MoodOption("Glücklich", "☀️", 9.0f, "Voller Lebensfreude und Heiterkeit", 0xFFD4AF37),
    MoodOption("Dankbar", "✨", 8.5f, "Erfüllt von tiefer Wertschätzung", 0xFFC9A84C),
    MoodOption("Friedvoll", "🕊️", 8.0f, "In harmonischer innerer Ruhe", 0xFF6B8E70),
    MoodOption("Hoffnungsvoll", "🌱", 7.5f, "Zuversichtlich und bestärkt", 0xFF88A858),
    MoodOption("Nachdenklich", "🕯️", 6.0f, "Im stillen Betrachten des Erlebten", 0xFFB38F61),
    MoodOption("Nostalgisch", "🍂", 5.0f, "Verweilen in süßen Erinnerungen", 0xFFB07253),
    MoodOption("Melancholisch", "🌧️", 3.5f, "Sanfter Schmerz und Tiefgang", 0xFF6C7A89),
    MoodOption("Aufgewühlt", "⚡", 4.0f, "Bewegt von innerer Unruhe", 0xFFA0522D)
)

val PRESET_EMOTION_TAGS = listOf(
    "Ruhe", "Freude", "Dankbarkeit", "Familie", "Sehnsucht",
    "Hoffnung", "Natur", "Erkenntnis", "Abschied", "Neuanfang"
)

val WRITING_PROMPTS = listOf(
    "Was hat mich heute tief berührt?",
    "Welche Begegnung schenkte mir ein Lächeln?",
    "Wofür bin ich heute von Herzen dankbar?",
    "Welche Gedanken lassen mich heute nicht los?"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NewDiaryEntryScreen(
    viewModel: DiaryViewModel,
    onNavigateBack: () -> Unit,
    onEntrySaved: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val isDark = isSystemInDarkTheme()

    BackHandler {
        onNavigateBack()
    }

    // State
    var entryTitle by remember { mutableStateOf("") }
    var entryContent by remember { mutableStateOf("") }
    var selectedChapter by remember { mutableStateOf("Kapitel 1: Meine Erinnerungen") }
    var selectedMood by remember { mutableStateOf(PRESET_MOODS[4]) } // Default "Nachdenklich"
    var moodScore by remember { mutableFloatStateOf(6.0f) }
    val selectedKeywords = remember { mutableStateListOf<String>() }
    var selectedInk by remember { mutableStateOf("Sepia") }
    var isSaving by remember { mutableStateOf(false) }

    // Date formatted
    val currentDateFormatted = remember {
        SimpleDateFormat("EEEE, d. MMMM yyyy", Locale.GERMAN).format(Date())
    }

    // Speech recognition handling
    var isListening by remember { mutableStateOf(false) }
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            isListening = true
            viewModel.speechHelper.startListening(
                onFinalResult = { spokenText ->
                    entryContent = if (entryContent.isBlank()) {
                        spokenText
                    } else {
                        "${entryContent.trimEnd()} $spokenText"
                    }
                    isListening = false
                },
                onError = {
                    isListening = false
                }
            )
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Mikrofon-Berechtigung ist für Spracheingabe erforderlich.")
            }
        }
    }

    val toggleDictation = {
        if (isListening) {
            viewModel.speechHelper.stopListening()
            isListening = false
        } else {
            val hasPerm = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED

            if (hasPerm) {
                isListening = true
                viewModel.speechHelper.startListening(
                    onFinalResult = { spokenText ->
                        entryContent = if (entryContent.isBlank()) {
                            spokenText
                        } else {
                            "${entryContent.trimEnd()} $spokenText"
                        }
                        isListening = false
                    },
                    onError = {
                        isListening = false
                    }
                )
            } else {
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    // Colors
    val cardBackground = if (isDark) DarkParchmentSurface else ParchmentLight
    val cardBorder = if (isDark) DarkParchmentBorder else ParchmentDark
    val textPrimary = if (isDark) DarkInkGold else InkSepiaDark
    val textSecondary = if (isDark) GoldAccentLight.copy(alpha = 0.8f) else LeatherBrown

    val inkTextColor = when (selectedInk) {
        "BlueBlack" -> if (isDark) Color(0xFF90B4CE) else InkBlueBlack
        "Chestnut" -> if (isDark) Color(0xFFD4A373) else InkChestnut
        else -> if (isDark) DarkInkGold else InkSepiaDark
    }

    val wordCount = remember(entryContent) {
        if (entryContent.isBlank()) 0 else entryContent.trim().split(Regex("\\s+")).size
    }
    val charCount = entryContent.length

    val executeSave = {
        if (entryContent.trim().isBlank()) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            scope.launch {
                snackbarHostState.showSnackbar("Bitte schreibe ein paar Zeilen für diesen Tagebucheintrag.")
            }
        } else {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            isSaving = true
            viewModel.saveNewDiaryEntry(
                title = entryTitle.ifBlank { "Tagebucheintrag vom ${SimpleDateFormat("d. MMM", Locale.GERMAN).format(Date())}" },
                content = entryContent,
                mood = selectedMood.name,
                moodScore = moodScore,
                moodKeywords = selectedKeywords.joinToString(", "),
                chapterTitle = selectedChapter.ifBlank { "Kapitel 1: Meine Erinnerungen" },
                inkStyle = selectedInk,
                onSuccess = { newId ->
                    isSaving = false
                    onEntrySaved(newId)
                }
            )
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        containerColor = if (isDark) Color(0xFF120B07) else LeatherDark,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            // Elegant Vintage Header
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = if (isDark) Color(0xFF1E110A) else LeatherBrown,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onNavigateBack,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Zurück zum Tagebuch",
                                tint = GoldAccentLight
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        Column {
                            Text(
                                text = "Neuer Tagebucheintrag",
                                fontFamily = CinzelFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = GoldAccentLight,
                                maxLines = 1
                            )
                            Text(
                                text = currentDateFormatted,
                                fontSize = 12.sp,
                                color = GoldAccent.copy(alpha = 0.85f),
                                maxLines = 1
                            )
                        }
                    }

                    // Quick Top Save Icon
                    IconButton(
                        onClick = { executeSave() },
                        enabled = !isSaving,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("top_save_button")
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = GoldAccent,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Speichern",
                                tint = GoldAccentLight
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Section 1: Entry Meta (Chapter & Entry Title)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = cardBackground,
                border = androidx.compose.foundation.BorderStroke(1.dp, cardBorder),
                shadowElevation = 3.dp
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "TITEL & KAPITEL",
                        fontFamily = CinzelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = textSecondary,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = entryTitle,
                        onValueChange = { entryTitle = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("entry_title_input"),
                        placeholder = {
                            Text(
                                text = "Titel des Eintrags (z. B. Ein warmer Herbstabend)",
                                color = textSecondary.copy(alpha = 0.6f),
                                fontSize = 14.sp
                            )
                        },
                        textStyle = TextStyle(
                            fontFamily = CinzelFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = textPrimary
                        ),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldAccent,
                            unfocusedBorderColor = cardBorder,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Chapter input / preset chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val chapters = listOf(
                            "Kapitel 1: Meine Erinnerungen",
                            "Kapitel 2: Die Jugendjahre",
                            "Kapitel 3: Große Entscheidungen",
                            "Kapitel 4: Besondere Begegnungen"
                        )
                        chapters.forEach { chapter ->
                            val isSelected = selectedChapter == chapter
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (isSelected) LeatherWarm else cardBackground,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isSelected) GoldAccent else cardBorder
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedChapter = chapter
                                    }
                            ) {
                                Text(
                                    text = chapter,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) GoldAccentLight else textSecondary
                                )
                            }
                        }
                    }
                }
            }

            // Section 2: Mood Selector (Core Requirement)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mood_selector"),
                shape = RoundedCornerShape(14.dp),
                color = cardBackground,
                border = androidx.compose.foundation.BorderStroke(1.dp, cardBorder),
                shadowElevation = 3.dp
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Mood,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "STIMMUNG & SEELENLAGE",
                                fontFamily = CinzelFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = textSecondary,
                                letterSpacing = 1.sp
                            )
                        }

                        // Selected Mood preview pill
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(selectedMood.colorHex).copy(alpha = 0.2f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(selectedMood.colorHex))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = selectedMood.emoji, fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = selectedMood.name,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Horizontal Scrolling Mood Carousel
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PRESET_MOODS.forEach { mood ->
                            val isSelected = selectedMood.name == mood.name
                            val moodColor = Color(mood.colorHex)

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) moodColor.copy(alpha = 0.25f) else (if (isDark) Color(0xFF1E1510) else ParchmentMedium),
                                border = androidx.compose.foundation.BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) moodColor else cardBorder
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedMood = mood
                                        moodScore = mood.defaultScore
                                    }
                                    .testTag("mood_chip_${mood.name.lowercase()}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                        .width(76.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = mood.emoji,
                                        fontSize = 24.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = mood.name,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) textPrimary else textSecondary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Mood Description Banner
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = (if (isDark) Color(0xFF1A110B) else Color(0xFFEFE6D4))
                    ) {
                        Text(
                            text = "„${selectedMood.description}“",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            fontSize = 12.sp,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                            color = textSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Mood Score Intensity Slider
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Gefühlsintensität",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = textSecondary
                            )
                            Text(
                                text = String.format(Locale.GERMAN, "%.1f / 10", moodScore),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldAccent
                            )
                        }

                        Slider(
                            value = moodScore,
                            onValueChange = { moodScore = it },
                            valueRange = 1.0f..10.0f,
                            steps = 17, // increments of 0.5
                            colors = SliderDefaults.colors(
                                thumbColor = GoldAccent,
                                activeTrackColor = GoldAccent,
                                inactiveTrackColor = cardBorder
                            ),
                            modifier = Modifier.testTag("mood_score_slider")
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Emotion Keywords Tag Selector
                    Text(
                        text = "Schlüsselgefühle hinzufügen:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = textSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PRESET_EMOTION_TAGS.forEach { tag ->
                            val isTagSelected = selectedKeywords.contains(tag)
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isTagSelected) LeatherWarm else Color.Transparent,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isTagSelected) GoldAccent else cardBorder
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (isTagSelected) {
                                            selectedKeywords.remove(tag)
                                        } else {
                                            selectedKeywords.add(tag)
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isTagSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = GoldAccentLight,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = tag,
                                        fontSize = 11.sp,
                                        color = if (isTagSelected) GoldAccentLight else textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section 3: Text Area (Core Requirement)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = cardBackground,
                border = androidx.compose.foundation.BorderStroke(1.2.dp, cardBorder),
                shadowElevation = 4.dp
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Toolbar above text area: Ink color selector & Dictation
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Ink color selector
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Tinte:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = textSecondary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            listOf(
                                Triple("Sepia", "Sepia", InkSepiaDark),
                                Triple("BlueBlack", "Blau", InkBlueBlack),
                                Triple("Chestnut", "Kastanie", InkChestnut)
                            ).forEach { (key, label, dotColor) ->
                                val isInkSelected = selectedInk == key
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 3.dp)
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(dotColor)
                                        .border(
                                            width = if (isInkSelected) 2.5.dp else 1.dp,
                                            color = if (isInkSelected) GoldAccent else cardBorder,
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            selectedInk = key
                                        }
                                )
                            }
                        }

                        // Speech Dictation Button
                        Button(
                            onClick = toggleDictation,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isListening) Color(0xFF8A241F) else LeatherWarm,
                                contentColor = GoldAccentLight
                            ),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .height(36.dp)
                                .testTag("mic_dictate_button")
                        ) {
                            Icon(
                                imageVector = if (isListening) Icons.Default.MicOff else Icons.Default.Mic,
                                contentDescription = if (isListening) "Aufnahme stoppen" else "Diktieren",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isListening) "Lausche..." else "Sprechen",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Writing Inspiration Prompts
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        WRITING_PROMPTS.forEach { prompt ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isDark) Color(0xFF1E1510) else ParchmentMedium,
                                border = androidx.compose.foundation.BorderStroke(0.8.dp, cardBorder),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        entryContent = if (entryContent.isBlank()) {
                                            "$prompt\n\n"
                                        } else {
                                            "${entryContent.trimEnd()}\n\n$prompt\n\n"
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = GoldAccent,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = prompt,
                                        fontSize = 11.sp,
                                        color = textSecondary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // The Main Text Area
                    OutlinedTextField(
                        value = entryContent,
                        onValueChange = { entryContent = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .testTag("entry_content_input"),
                        placeholder = {
                            Text(
                                text = "Schreibe deine Gedanken nieder...\nWas hat dich heute bewegt?\nWelche Erinnerung soll niemals verblassen?",
                                color = textSecondary.copy(alpha = 0.55f),
                                fontSize = 15.sp,
                                lineHeight = 22.sp
                            )
                        },
                        textStyle = TextStyle(
                            fontFamily = FontFamily.Serif,
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            color = inkTextColor
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldAccent,
                            unfocusedBorderColor = cardBorder,
                            focusedContainerColor = (if (isDark) Color(0xFF1B120B) else ParchmentLight),
                            unfocusedContainerColor = (if (isDark) Color(0xFF1B120B) else ParchmentLight)
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Word count & Character count stats
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isListening) "🔴 Mikrofon aktiv – sprich frei..." else "Federbereit",
                            fontSize = 11.sp,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                            color = if (isListening) Color(0xFF8A241F) else textSecondary.copy(alpha = 0.7f)
                        )

                        Text(
                            text = "$wordCount Wörter • $charCount Zeichen",
                            fontSize = 11.sp,
                            color = textSecondary.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            // Section 4: The 'Save' Button (Core Requirement)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 12.dp)
                    .shadow(elevation = 8.dp, shape = RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                color = Color.Transparent
            ) {
                Button(
                    onClick = { executeSave() },
                    enabled = !isSaving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .background(
                            brush = Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF8F6824),
                                    Color(0xFFC89D4D),
                                    Color(0xFF8F6824)
                                )
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .testTag("save_entry_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        disabledContainerColor = Color(0xFF382013).copy(alpha = 0.6f)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color(0xFF1E100A),
                            strokeWidth = 2.5.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Wird im Tagebuch verewigt...",
                            fontFamily = CinzelFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color(0xFF1E100A)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = null,
                            tint = Color(0xFF1E100A),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Eintrag im Tagebuch verewigen",
                            fontFamily = CinzelFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color(0xFF1E100A)
                        )
                    }
                }
            }
        }
    }
}
