package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import android.content.res.Configuration
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import com.example.data.auth.AuthManager
import com.example.ui.components.GoogleLogoIcon
import com.example.ui.components.GoogleSignInCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.DiaryEntity
import com.example.ui.components.AudioWaveformIndicator
import com.example.ui.components.MoodTimelineDialog
import com.example.ui.components.ParchmentPage
import com.example.ui.components.PdfExportDialog
import com.example.ui.components.ReminderSettingsDialog
import com.example.ui.components.SinCityPage
import com.example.ui.components.SinCitySentenceDialog
import com.example.ui.components.SuggestionCard
import com.example.ui.components.VintageBottomToolbar
import com.example.ui.components.VoiceSelectionDialog
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentDark
import com.example.ui.theme.GoldAccentLight
import com.example.ui.theme.LeatherDark
import com.example.ui.theme.LeatherWarm
import com.example.ui.viewmodel.DiaryViewModel
import kotlinx.coroutines.launch
import java.util.Locale

private enum class BookSpreadMode {
    SPREAD_BOTH,
    LEFT_PARCHMENT,
    RIGHT_SIN_CITY
}

@Composable
fun DiaryScreen(
    viewModel: DiaryViewModel,
    modifier: Modifier = Modifier,
    onNavigateToNewEntry: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val allPages by viewModel.allPages.collectAsStateWithLifecycle()
    val currentPageIndex by viewModel.currentPageIndex.collectAsStateWithLifecycle()
    val currentPage by viewModel.currentPage.collectAsStateWithLifecycle()
    val currentText by viewModel.currentText.collectAsStateWithLifecycle()
    val activeSuggestions by viewModel.activeSuggestions.collectAsStateWithLifecycle()
    val isWritingAnimation by viewModel.isWritingAnimation.collectAsStateWithLifecycle()

    val pageToDisplay = currentPage ?: DiaryEntity(
        chapterTitle = "Kapitel 1: Meine Erinnerungen",
        pageTitle = "Erste Seite",
        content = currentText,
        pageNumber = 1
    )

    val isListening by viewModel.speechHelper.isListening.collectAsStateWithLifecycle()
    val soundLevel by viewModel.speechHelper.soundLevel.collectAsStateWithLifecycle()
    val partialSpeech by viewModel.speechHelper.partialResult.collectAsStateWithLifecycle()
    val languageTag by viewModel.speechHelper.currentLanguageTag.collectAsStateWithLifecycle()

    val isSpeaking by viewModel.ttsHelper.isSpeaking.collectAsStateWithLifecycle()
    val availableVoices by viewModel.ttsHelper.availableVoiceProfiles.collectAsStateWithLifecycle()
    val selectedVoiceId by viewModel.ttsHelper.selectedVoiceId.collectAsStateWithLifecycle()

    val showChapterDialog by viewModel.showChapterDialog.collectAsStateWithLifecycle()
    val showVoiceDialog by viewModel.showVoiceDialog.collectAsStateWithLifecycle()
    val showGeminiLiveDialog by viewModel.showGeminiLiveDialog.collectAsStateWithLifecycle()
    val showReminderDialog by viewModel.showReminderDialog.collectAsStateWithLifecycle()
    val showMoodDialog by viewModel.showMoodDialog.collectAsStateWithLifecycle()
    val showExportDialog by viewModel.showExportDialog.collectAsStateWithLifecycle()
    val showSummaryDialog by viewModel.showSummaryDialog.collectAsStateWithLifecycle()
    val summaryContent by viewModel.summaryContent.collectAsStateWithLifecycle()
    val isExportingPdf by viewModel.isExportingPdf.collectAsStateWithLifecycle()
    val exportStatusMessage by viewModel.exportStatusMessage.collectAsStateWithLifecycle()
    val pdfIntent by viewModel.pdfIntent.collectAsStateWithLifecycle()
    val reminderSettings by viewModel.reminderSettings.collectAsStateWithLifecycle()

    val sinCitySentence by viewModel.sinCitySentence.collectAsStateWithLifecycle()
    val sinCityMotif by viewModel.sinCityMotif.collectAsStateWithLifecycle()
    val sinCityAiBitmap by viewModel.sinCityAiBitmap.collectAsStateWithLifecycle()
    val isGeneratingSinCityImage by viewModel.isGeneratingSinCityImage.collectAsStateWithLifecycle()
    val showSinCitySentenceDialog by viewModel.showSinCitySentenceDialog.collectAsStateWithLifecycle()

    val oddPageNumber = (pageToDisplay.pageNumber * 2 - 1).coerceAtLeast(1)
    var spreadMode by rememberSaveable { mutableStateOf(BookSpreadMode.SPREAD_BOTH) }
    val isIllustrationHidden = spreadMode == BookSpreadMode.LEFT_PARCHMENT

    val authManager = remember { AuthManager(context) }
    val currentUser by authManager.currentUser.collectAsStateWithLifecycle()
    var showAccountDialog by remember { mutableStateOf(false) }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    var isToolbarCollapsed by rememberSaveable { mutableStateOf(false) }
    var isToolbarCompact by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(isLandscape) {
        if (isLandscape) {
            isToolbarCompact = true
        }
    }

    val liveChatMessages by viewModel.liveChatMessages.collectAsStateWithLifecycle()
    val isLoadingGeminiLive by viewModel.isLoadingGeminiLive.collectAsStateWithLifecycle()

    val exportMarkdown by viewModel.exportMarkdown.collectAsStateWithLifecycle()

    // Handle export share intent (Plain text / Markdown)
    LaunchedEffect(exportMarkdown) {
        exportMarkdown?.let { text ->
            val sendIntent: Intent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, text)
                putExtra(Intent.EXTRA_TITLE, "Mein Leben – Das Tagebuch (Export)")
                type = "text/plain"
            }
            val shareIntent = Intent.createChooser(sendIntent, "Tagebuch teilen")
            context.startActivity(shareIntent)
            viewModel.clearExportMarkdown()
        }
    }

    // Handle PDF export intent (Share or View/Print)
    LaunchedEffect(pdfIntent) {
        pdfIntent?.let { intent ->
            try {
                if (intent.action == Intent.ACTION_SEND) {
                    val chooser = Intent.createChooser(intent, "Tagebuch als Pergament-PDF teilen")
                    context.startActivity(chooser)
                } else {
                    context.startActivity(intent)
                }
            } catch (e: Exception) {
                try {
                    val chooser = Intent.createChooser(intent, "Tagebuch-PDF öffnen")
                    context.startActivity(chooser)
                } catch (ex: Exception) {
                    scope.launch {
                        snackbarHostState.showSnackbar("Keine passende App zum Öffnen von PDF-Dateien gefunden.")
                    }
                }
            }
            viewModel.clearPdfIntent()
        }
    }

    // Permission launcher for microphone
    val pendingMicAction = remember { androidx.compose.runtime.mutableStateOf<(() -> Unit)?>(null) }
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            pendingMicAction.value?.invoke()
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Mikrofon-Berechtigung ist für Spracheingabe erforderlich.")
            }
        }
        pendingMicAction.value = null
    }

    // Permission launcher for Android 13+ POST_NOTIFICATIONS
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            scope.launch {
                snackbarHostState.showSnackbar("Benachrichtigungen sind aktiv.")
            }
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Benachrichtigungen wurden deaktiviert. Du kannst sie in den Android-Einstellungen erlauben.")
            }
        }
    }

    // Request notification permission once if enabled and targeting Android 13+
    /*LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permissionCheck = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            )
            if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }*/

    fun executeWithMicPermission(action: () -> Unit) {
        val permissionCheck = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        )
        if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
            action()
        } else {
            pendingMicAction.value = action
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        containerColor = LeatherDark,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            AnimatedVisibility(
                visible = !isToolbarCollapsed,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut()
            ) {
                VintageBottomToolbar(
                    isListening = isListening,
                    isSpeaking = isSpeaking,
                    languageTag = languageTag,
                    onToggleListen = {
                        executeWithMicPermission {
                            viewModel.toggleSpeechRecognition()
                        }
                    },
                    onOpenGeminiLive = {
                        executeWithMicPermission {
                            viewModel.openGeminiLive()
                        }
                    },
                    onToggleReadAloud = { viewModel.toggleReadAloud() },
                    onOpenVoiceSettings = { viewModel.openVoiceDialog() },
                    onToggleLanguage = { viewModel.toggleSpeechLanguage() },
                    onSummarizeChapter = { viewModel.openSummaryDialog() },
                    isLandscape = isLandscape,
                    isCompactMode = isToolbarCompact,
                    onToggleCompactMode = { isToolbarCompact = !isToolbarCompact },
                    onCollapseToolbar = { isToolbarCollapsed = true }
                )
            }
        },
        floatingActionButton = {
            if (!isLandscape || isToolbarCollapsed) {
                androidx.compose.material3.ExtendedFloatingActionButton(
                    onClick = onNavigateToNewEntry,
                    icon = {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Create,
                            contentDescription = "Neuer Eintrag",
                            tint = Color(0xFF1E100A)
                        )
                    },
                    text = {
                        Text(
                            text = "Neuer Eintrag",
                            fontFamily = CinzelFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E100A),
                            fontSize = 13.sp
                        )
                    },
                    containerColor = GoldAccentLight,
                    contentColor = Color(0xFF1E100A),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .padding(bottom = if (isToolbarCollapsed) 16.dp else 64.dp)
                        .testTag("fab_new_entry")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Floating handle to re-expand the toolbar when retracted / weggefahren
            AnimatedVisibility(
                visible = isToolbarCollapsed,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 6.dp)
            ) {
                Surface(
                    onClick = { isToolbarCollapsed = false },
                    color = LeatherDark,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(1.2.dp, GoldAccentLight),
                    shadowElevation = 10.dp,
                    modifier = Modifier.testTag("expand_toolbar_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowUp,
                            contentDescription = "Sprachleiste ausfahren",
                            tint = GoldAccentLight,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Sprachleiste ausfahren",
                            fontFamily = CinzelFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = GoldAccentLight
                        )
                    }
                }
            }
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Book Spread View Mode Bar (Doppelseite | Nur Text / Schreibfokus | Nur Illustration)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val modes = listOf(
                        Triple(BookSpreadMode.SPREAD_BOTH, "📖 Buch & Bild", "mode_spread_both_btn"),
                        Triple(BookSpreadMode.LEFT_PARCHMENT, "✍️ Nur Text (Fokus)", "mode_left_parchment_btn"),
                        Triple(BookSpreadMode.RIGHT_SIN_CITY, "🖼️ Bild (S. $oddPageNumber)", "mode_right_sincity_btn")
                    )
                    modes.forEach { (mode, label, tag) ->
                        val isSelected = spreadMode == mode
                        val isSinCityTab = mode == BookSpreadMode.RIGHT_SIN_CITY
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                                .background(
                                    when {
                                        isSelected && isSinCityTab -> Color(0xFFFFD600)
                                        isSelected -> LeatherWarm
                                        else -> Color(0xFF1E110A)
                                    }
                                )
                                .border(
                                    width = 1.dp,
                                    color = when {
                                        isSelected && isSinCityTab -> Color.Black
                                        isSelected -> GoldAccentLight
                                        else -> GoldAccentDark.copy(alpha = 0.5f)
                                    },
                                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                                )
                                .clickable { spreadMode = mode }
                                .padding(vertical = 6.dp, horizontal = 4.dp)
                                .testTag(tag),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontFamily = CinzelFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                maxLines = 1,
                                color = when {
                                    isSelected && isSinCityTab -> Color.Black
                                    isSelected -> GoldAccentLight
                                    isSinCityTab -> Color(0xFFFFD600)
                                    else -> GoldAccent
                                }
                            )
                        }
                    }

                    // Direct Quick Toggle to hide or show illustrations
                    IconButton(
                        onClick = {
                            spreadMode = if (isIllustrationHidden) BookSpreadMode.SPREAD_BOTH else BookSpreadMode.LEFT_PARCHMENT
                        },
                        modifier = Modifier
                            .size(34.dp)
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                            .background(if (isIllustrationHidden) LeatherWarm else Color(0xFF1E110A))
                            .border(
                                1.dp,
                                if (isIllustrationHidden) GoldAccentLight else GoldAccentDark.copy(alpha = 0.5f),
                                androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                            )
                            .testTag("toggle_illustrations_btn")
                    ) {
                        Icon(
                            imageVector = if (isIllustrationHidden) Icons.Default.Image else Icons.Default.VisibilityOff,
                            contentDescription = if (isIllustrationHidden) "Illustrationen einblenden" else "Illustrationen ausblenden (Schreibfokus)",
                            tint = if (isIllustrationHidden) GoldAccent else GoldAccentLight,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Google Login / Account Button
                    IconButton(
                        onClick = { showAccountDialog = true },
                        modifier = Modifier
                            .size(34.dp)
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                            .background(if (currentUser != null) Color(0xFF2C241B) else Color(0xFF1E110A))
                            .border(
                                1.dp,
                                if (currentUser != null) Color(0xFF4CAF50) else GoldAccentDark.copy(alpha = 0.5f),
                                androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                            )
                            .testTag("google_account_btn")
                    ) {
                        if (currentUser != null) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "Google Konto: ${currentUser?.displayName}",
                                tint = GoldAccentLight,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            GoogleLogoIcon(modifier = Modifier.size(16.dp))
                        }
                    }
                }

                if (showAccountDialog) {
                    androidx.compose.ui.window.Dialog(onDismissRequest = { showAccountDialog = false }) {
                        GoogleSignInCard(
                            authManager = authManager,
                            currentUser = currentUser,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Main Book Area (Responsive Open Book Spread)
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    val isWideScreen = maxWidth >= 580.dp

                    val requestReminderWithPerm: () -> Unit = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            val perm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            )
                            if (perm != PackageManager.PERMISSION_GRANTED) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }
                        viewModel.openReminderDialog()
                    }

                    when (spreadMode) {
                        BookSpreadMode.LEFT_PARCHMENT -> {
                            ParchmentPage(
                                currentPage = pageToDisplay,
                                totalPages = allPages.size.coerceAtLeast(1),
                                content = currentText,
                                onContentChange = { viewModel.onTextChanged(it) },
                                onChapterClick = { viewModel.openChapterDialog() },
                                onPreviousPage = { viewModel.previousPage() },
                                onNextPage = { viewModel.nextPage() },
                                onNewPage = onNavigateToNewEntry,
                                onDeletePage = { viewModel.deleteCurrentPage() },
                                onExportMarkdown = { viewModel.openExportDialog() },
                                onOpenReminder = requestReminderWithPerm,
                                onOpenMoodTimeline = { viewModel.openMoodDialog() },
                                onToggleIllustrations = {
                                    spreadMode = if (isIllustrationHidden) BookSpreadMode.SPREAD_BOTH else BookSpreadMode.LEFT_PARCHMENT
                                },
                                isIllustrationHidden = isIllustrationHidden,
                                isWritingAnimation = isWritingAnimation
                            )
                        }

                        BookSpreadMode.RIGHT_SIN_CITY -> {
                            SinCityPage(
                                currentPage = pageToDisplay,
                                keySentence = sinCitySentence,
                                motif = sinCityMotif,
                                oddPageNumber = oddPageNumber,
                                aiBitmap = sinCityAiBitmap,
                                isGeneratingImage = isGeneratingSinCityImage,
                                onOpenSentenceSelector = { viewModel.openSinCitySentenceDialog() },
                                onGenerateSinCityImage = { viewModel.triggerSinCityImageGeneration() },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }

                        BookSpreadMode.SPREAD_BOTH -> {
                            if (isWideScreen) {
                                // Side-by-side Open Book Spread on tablets / landscape
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ParchmentPage(
                                        currentPage = pageToDisplay,
                                        totalPages = allPages.size.coerceAtLeast(1),
                                        content = currentText,
                                        onContentChange = { viewModel.onTextChanged(it) },
                                        onChapterClick = { viewModel.openChapterDialog() },
                                        onPreviousPage = { viewModel.previousPage() },
                                        onNextPage = { viewModel.nextPage() },
                                        onNewPage = onNavigateToNewEntry,
                                        onDeletePage = { viewModel.deleteCurrentPage() },
                                        onExportMarkdown = { viewModel.openExportDialog() },
                                        onOpenReminder = requestReminderWithPerm,
                                        onOpenMoodTimeline = { viewModel.openMoodDialog() },
                                        onToggleIllustrations = {
                                            spreadMode = if (isIllustrationHidden) BookSpreadMode.SPREAD_BOTH else BookSpreadMode.LEFT_PARCHMENT
                                        },
                                        isIllustrationHidden = isIllustrationHidden,
                                        isWritingAnimation = isWritingAnimation,
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                    )
                                    SinCityPage(
                                        currentPage = pageToDisplay,
                                        keySentence = sinCitySentence,
                                        motif = sinCityMotif,
                                        oddPageNumber = oddPageNumber,
                                        aiBitmap = sinCityAiBitmap,
                                        isGeneratingImage = isGeneratingSinCityImage,
                                        onOpenSentenceSelector = { viewModel.openSinCitySentenceDialog() },
                                        onGenerateSinCityImage = { viewModel.triggerSinCityImageGeneration() },
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .padding(end = 8.dp, top = 6.dp, bottom = 6.dp)
                                    )
                                }
                            } else {
                                // Compact Portrait Open Book Spread: Left Parchment (top) + Right Odd Sin City Page (bottom)
                                Column(modifier = Modifier.fillMaxSize()) {
                                    ParchmentPage(
                                        currentPage = pageToDisplay,
                                        totalPages = allPages.size.coerceAtLeast(1),
                                        content = currentText,
                                        onContentChange = { viewModel.onTextChanged(it) },
                                        onChapterClick = { viewModel.openChapterDialog() },
                                        onPreviousPage = { viewModel.previousPage() },
                                        onNextPage = { viewModel.nextPage() },
                                        onNewPage = onNavigateToNewEntry,
                                        onDeletePage = { viewModel.deleteCurrentPage() },
                                        onExportMarkdown = { viewModel.openExportDialog() },
                                        onOpenReminder = requestReminderWithPerm,
                                        onOpenMoodTimeline = { viewModel.openMoodDialog() },
                                        onToggleIllustrations = {
                                            spreadMode = if (isIllustrationHidden) BookSpreadMode.SPREAD_BOTH else BookSpreadMode.LEFT_PARCHMENT
                                        },
                                        isIllustrationHidden = isIllustrationHidden,
                                        isWritingAnimation = isWritingAnimation,
                                        modifier = Modifier
                                            .weight(0.54f)
                                            .fillMaxWidth()
                                    )
                                    SinCityPage(
                                        currentPage = pageToDisplay,
                                        keySentence = sinCitySentence,
                                        motif = sinCityMotif,
                                        oddPageNumber = oddPageNumber,
                                        aiBitmap = sinCityAiBitmap,
                                        isGeneratingImage = isGeneratingSinCityImage,
                                        onOpenSentenceSelector = { viewModel.openSinCitySentenceDialog() },
                                        onGenerateSinCityImage = { viewModel.triggerSinCityImageGeneration() },
                                        modifier = Modifier
                                            .weight(0.46f)
                                            .fillMaxWidth()
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Floating Speech Waveform Indicator (when dictating in diary)
            AnimatedVisibility(
                visible = isListening,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
            ) {
                AudioWaveformIndicator(
                    isListening = true,
                    soundLevel = soundLevel,
                    partialText = partialSpeech,
                    languageTag = languageTag
                )
            }

            // Always-Active AI Text Improvement Suggestions Floating Card
            activeSuggestions.firstOrNull()?.let { suggestion ->
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + slideInVertically { -it / 2 },
                    exit = fadeOut() + slideOutVertically { -it / 2 },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 10.dp)
                ) {
                    SuggestionCard(
                        suggestion = suggestion,
                        onApply = { viewModel.applySuggestion(suggestion) },
                        onDismiss = { viewModel.dismissSuggestion(suggestion) }
                    )
                }
            }
        }
    }

    // --- Dialogs ---

    // 1. Gemini Live Biographer Mode
    if (showGeminiLiveDialog) {
        GeminiLiveDialog(
            chatMessages = liveChatMessages,
            isListening = isListening,
            isSpeaking = isSpeaking,
            isLoadingAi = isLoadingGeminiLive,
            soundLevel = soundLevel,
            partialSpeech = partialSpeech,
            languageTag = languageTag,
            onStartListening = {
                executeWithMicPermission {
                    viewModel.startLiveSpeech()
                }
            },
            onStopListening = { viewModel.stopLiveSpeech() },
            onSendManualText = { viewModel.handleLiveInput(it) },
            onApplyToDiary = { viewModel.applyLiveSuggestionToDiary(it) },
            onClose = { viewModel.closeGeminiLive() }
        )
    }

    // 2. Voice Selection Dialog (5 female voices)
    if (showVoiceDialog) {
        VoiceSelectionDialog(
            availableVoices = availableVoices,
            selectedVoiceId = selectedVoiceId,
            onSelectVoice = { viewModel.selectVoiceProfile(it) },
            onTestVoice = { viewModel.testVoiceProfile(it) },
            onDismiss = { viewModel.closeVoiceDialog() }
        )
    }

    // 3. Chapter List & Settings Dialog
    if (showChapterDialog) {
        val reminderTimeString = String.format(
            Locale.GERMAN,
            "%02d:%02d",
            reminderSettings.hour,
            reminderSettings.minute
        )
        ChapterListDialog(
            pages = allPages,
            currentPageId = currentPage?.id ?: 0L,
            onSelectPage = { viewModel.selectPage(it) },
            onAddChapter = { viewModel.addNewPage(it) },
            onSetInkStyle = { viewModel.setInkStyle(it) },
            currentInkStyle = currentPage?.inkStyle ?: "Sepia",
            hasApiKey = viewModel.hasValidGeminiKey(),
            onOpenReminderSettings = {
                viewModel.closeChapterDialog()
                viewModel.openReminderDialog()
            },
            onOpenMoodTimeline = {
                viewModel.closeChapterDialog()
                viewModel.openMoodDialog()
            },
            onOpenExportDialog = {
                viewModel.closeChapterDialog()
                viewModel.openExportDialog()
            },
            reminderTimeString = reminderTimeString,
            isReminderEnabled = reminderSettings.isEnabled,
            onDismiss = { viewModel.closeChapterDialog() }
        )
    }

    // 4. Daily Reminder Settings Dialog
    if (showReminderDialog) {
        ReminderSettingsDialog(
            currentSettings = reminderSettings,
            onSaveSettings = { enabled, hour, minute ->
                viewModel.saveReminderSettings(enabled, hour, minute)
                scope.launch {
                    if (enabled) {
                        val timeStr = String.format(Locale.GERMAN, "%02d:%02d", hour, minute)
                        snackbarHostState.showSnackbar("Tägliche Erinnerung für $timeStr Uhr eingerichtet.")
                    } else {
                        snackbarHostState.showSnackbar("Tägliche Erinnerung deaktiviert.")
                    }
                }
            },
            onTestNotification = {
                // Ensure notification permission is requested before firing test
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val perm = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    )
                    if (perm != PackageManager.PERMISSION_GRANTED) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
                viewModel.triggerTestNotification()
                scope.launch {
                    snackbarHostState.showSnackbar("Probe-Benachrichtigung gesendet!")
                }
            },
            onDismiss = { viewModel.closeReminderDialog() }
        )
    }

    // 5. Emotional Mood Timeline & Seelen-Chronik Dialog
    if (showMoodDialog) {
        MoodTimelineDialog(
            pages = allPages,
            currentPageId = currentPage?.id ?: 0L,
            hasApiKey = viewModel.hasValidGeminiKey(),
            onSelectPage = { viewModel.selectPage(it) },
            onReanalyzeCurrentPage = {
                viewModel.reanalyzeCurrentPage()
                scope.launch {
                    snackbarHostState.showSnackbar("Stimmung wird neu analysiert…")
                }
            },
            onDismiss = { viewModel.closeMoodDialog() }
        )
    }

    // 6. Pergament PDF & Text Export Dialog
    if (showExportDialog) {
        PdfExportDialog(
            currentPage = pageToDisplay,
            totalPagesCount = allPages.size.coerceAtLeast(1),
            isExporting = isExportingPdf,
            exportStatusMessage = exportStatusMessage,
            onExportPdf = { scope, action ->
                viewModel.exportPdf(scope, action)
            },
            onExportMarkdown = {
                viewModel.closeExportDialog()
                viewModel.exportToMarkdown()
            },
            onDismiss = { viewModel.closeExportDialog() }
        )
    }

    // 7. Chapter Summary Dialog
    if (showSummaryDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.closeSummaryDialog() },
            title = { Text(text = "Zusammenfassung der Lebensgeschichte") },
            text = { Text(text = summaryContent) },
            confirmButton = {
                TextButton(onClick = { viewModel.closeSummaryDialog() }) {
                    Text("Schließen")
                }
            }
        )
    }

    // 8. Sin City Key Sentence Selection & Custom Input Dialog
    if (showSinCitySentenceDialog) {
        SinCitySentenceDialog(
            pageContent = currentText,
            currentSentence = sinCitySentence,
            oddPageNumber = oddPageNumber,
            hasApiKey = viewModel.hasValidGeminiKey(),
            onSelectSentenceOnly = { chosenSentence ->
                viewModel.selectSinCitySentenceOnly(chosenSentence)
                scope.launch {
                    snackbarHostState.showSnackbar("Satz für Seite $oddPageNumber übernommen.")
                }
            },
            onConfirmSentenceAndGenerate = { chosenSentence ->
                viewModel.selectOrEnterSinCitySentence(chosenSentence)
                scope.launch {
                    snackbarHostState.showSnackbar("Sin City Illustration für Seite $oddPageNumber wird erstellt…")
                }
            },
            onDismiss = { viewModel.closeSinCitySentenceDialog() }
        )
    }
}
