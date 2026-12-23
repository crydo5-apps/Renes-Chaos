package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.SinCityAnalyzer
import com.example.ui.theme.CinzelFontFamily

private val DialogNoirBg = Color(0xFF0B0B10)
private val DialogCardBg = Color(0xFF16161F)
private val DialogSinYellow = Color(0xFFFFD600)
private val DialogSinRed = Color(0xFFE50914)
private val DialogStarkWhite = Color(0xFFF5F5F5)

/**
 * Dialog allowing the user to:
 * 1. View and tap any sentence extracted from the current diary page
 * 2. Enter or customize any striking sentence ("prägnanter Satz") in the input field
 * 3. Immediately generate & save the matching Sin City Noir image via "Sin City Bild erstellen"
 */
@Composable
fun SinCitySentenceDialog(
    pageContent: String,
    currentSentence: String,
    oddPageNumber: Int,
    hasApiKey: Boolean,
    onSelectSentenceOnly: (String) -> Unit = {},
    onConfirmSentenceAndGenerate: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var customInput by remember(currentSentence) { mutableStateOf(currentSentence) }

    val extractedSentences = remember(pageContent) {
        SinCityAnalyzer.extractAllSentences(pageContent)
    }

    // Example Noir sentences shown as quick inspiration if page has few sentences
    val exampleNoirSentences = remember {
        listOf(
            "Das Chaos war mein treuester Begleiter auf dieser wilden Reise.",
            "Ich stand auf dem Gipfel der Welt und wusste: Ich habe gesiegt!",
            "In den Bergen und der Weite der Natur fand meine Seele endlich Frieden.",
            "Ein kühles Bier mit echten Freunden – mehr brauchte es für das pure Glück nicht.",
            "Mit dem Koffer in der Hand brach ich ins große Unbekannte auf.",
            "Das alte Foto meiner Familie erinnert mich an meine Wurzeln und die Jugendzeit.",
            "Das Kokain-Business war mein Business.",
            "Der V8 heulte durch den nassen Asphalt der Nacht.",
            "Ihr rotes Kleid brannte sich wie Feuer in mein Herz.",
            "Vor dem Abgrund zählt nur noch die nackte Wahrheit.",
            "Bei Vollmond schreibe ich die Chronik meines Lebens.",
            "Der Regen fiel unaufhörlich auf die finsteren Straßenschluchten der Stadt."
        )
    }

    val liveDetectedMotif = remember(customInput) {
        SinCityAnalyzer.detectMotif(customInput)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .border(2.dp, DialogSinYellow, RoundedCornerShape(12.dp))
                .testTag("sin_city_sentence_dialog"),
            shape = RoundedCornerShape(12.dp),
            color = DialogNoirBg
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .background(DialogSinRed, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "UNGERADE SEITE $oddPageNumber",
                                    fontFamily = CinzelFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = DialogStarkWhite
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "SIN CITY ILLUSTRATION",
                                fontFamily = CinzelFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = DialogSinYellow
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Prägnanten Satz auswählen oder frei eingeben",
                            fontSize = 12.sp,
                            color = DialogStarkWhite.copy(alpha = 0.75f)
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_sin_city_dialog_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Schließen",
                            tint = DialogStarkWhite
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Yellow Frank Miller Live Preview Input Box
                Text(
                    text = "PRÄGNANTER SATZ (FRANK MILLER ZITAT-KASTEN):",
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = DialogSinYellow
                )
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = customInput,
                    onValueChange = { customInput = it },
                    textStyle = TextStyle(
                        fontFamily = CinzelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = DialogStarkWhite
                    ),
                    placeholder = {
                        Text(
                            text = "z. B. Das Kokain-Business war mein Business.",
                            color = DialogStarkWhite.copy(alpha = 0.45f),
                            fontSize = 13.sp
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DialogSinYellow,
                        unfocusedBorderColor = DialogStarkWhite.copy(alpha = 0.5f),
                        cursorColor = DialogSinYellow,
                        focusedContainerColor = DialogCardBg,
                        unfocusedContainerColor = DialogCardBg
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sin_city_sentence_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Live Text-to-Image Prompt Preview
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(DialogCardBg)
                        .border(1.dp, DialogSinYellow.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = DialogSinYellow,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "TEXT-TO-IMAGE KI-PROMPT:",
                                fontFamily = CinzelFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = DialogSinYellow
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "„${customInput.ifBlank { "Schreibe oder wähle einen Satz..." }}“",
                            fontFamily = CinzelFontFamily,
                            fontSize = 11.sp,
                            color = DialogStarkWhite,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Stil: Frank Miller Sin City Noir Comic Art · Das Bild wird frisch per KI für diesen Satz erzeugt!",
                            fontSize = 10.sp,
                            color = DialogSinYellow.copy(alpha = 0.85f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // List of Sentences on Current Page
                Text(
                    text = if (extractedSentences.isNotEmpty()) {
                        "SÄTZE DEINER AKTUELLEN BUCHSEITE (${extractedSentences.size}) – ANTIPPEN ZUR AUSWAHL:"
                    } else {
                        "BEISPIEL-SÄTZE & MOTIVE ZUM SOFORTIGEN TESTEN (ANTIPPEN):"
                    },
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = DialogStarkWhite.copy(alpha = 0.9f)
                )

                Spacer(modifier = Modifier.height(6.dp))

                val listToDisplay = if (extractedSentences.isNotEmpty()) {
                    extractedSentences
                } else {
                    exampleNoirSentences
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 230.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(listToDisplay) { index, sentenceItem ->
                        val isSelected = sentenceItem.trim() == customInput.trim()
                        val itemMotif = SinCityAnalyzer.detectMotif(sentenceItem)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) DialogSinYellow else DialogCardBg)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) Color.Black else DialogStarkWhite.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    customInput = sentenceItem
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("sin_city_sentence_item_$index"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.FormatQuote,
                                contentDescription = null,
                                tint = if (isSelected) DialogSinRed else DialogSinYellow,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "„$sentenceItem“",
                                    fontFamily = CinzelFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = if (isSelected) Color.Black else DialogStarkWhite
                                )
                                Text(
                                    text = "${itemMotif.badgeLabel}: ${itemMotif.title}",
                                    fontSize = 10.sp,
                                    color = if (isSelected) Color.Black.copy(alpha = 0.75f) else DialogSinYellow.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action Buttons: "Satz auswählen" & "Bilder erzeugen"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Option 1: Satz auswählen (nur Satz festlegen)
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val finalSentence = customInput.trim()
                            onSelectSentenceOnly(finalSentence)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DialogCardBg,
                            contentColor = DialogSinYellow
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .border(1.5.dp, DialogSinYellow, RoundedCornerShape(8.dp))
                            .testTag("sin_city_select_sentence_only_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = DialogSinYellow,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Satz auswählen",
                            fontFamily = CinzelFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = DialogSinYellow
                        )
                    }

                    // Option 2: Bilder erzeugen (Satz bestätigen & Bild jetzt generieren)
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            val finalSentence = customInput.trim().ifBlank {
                                pageContent.take(80)
                            }
                            onConfirmSentenceAndGenerate(finalSentence)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DialogSinYellow,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(50.dp)
                            .border(2.dp, Color.Black, RoundedCornerShape(8.dp))
                            .testTag("sin_city_create_image_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = DialogSinRed,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "KI-Bild erzeugen",
                            fontFamily = CinzelFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            color = Color.Black
                        )
                    }
                }
            }
        }
    }
}
