package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DiaryEntity
import com.example.domain.SinCityMotif
import com.example.ui.theme.CinzelFontFamily

private val SinCityYellow = Color(0xFFFFD600)
private val SinCityRed = Color(0xFFE50914)
private val NoirBlack = Color(0xFF050508)
private val NoirCharcoal = Color(0xFF121218)
private val StarkWhite = Color(0xFFF8F8F8)

/**
 * Right-hand book page (every odd page: Ungerade Buchseite 1, 3, 5...)
 * Displays authentic dark Frank Miller "Sin City" Noir graphic novel artwork
 * matched to the striking sentence ("prägnanter Satz") of the current page.
 */
@Composable
fun SinCityPage(
    currentPage: DiaryEntity,
    keySentence: String,
    motif: SinCityMotif,
    oddPageNumber: Int,
    aiBitmap: Bitmap?,
    isGeneratingImage: Boolean,
    onOpenSentenceSelector: () -> Unit,
    onGenerateSinCityImage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    Surface(
        modifier = modifier
            .fillMaxSize()
            .shadow(
                elevation = 14.dp,
                shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 16.dp, bottomEnd = 16.dp)
            )
            .border(
                width = 1.5.dp,
                color = StarkWhite.copy(alpha = 0.88f),
                shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 16.dp, bottomEnd = 16.dp)
            )
            .testTag("sin_city_page_container"),
        shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 16.dp, bottomEnd = 16.dp),
        color = NoirBlack
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(NoirBlack)
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            // Top Control Header: Odd Page Badge + "Satz auswählen" + "Bilder erzeugen"
            val hasGeneratedImage = aiBitmap != null || currentPage.sinCityImagePath.isNotBlank()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .background(if (hasGeneratedImage) SinCityRed else Color(0xFF381515), RoundedCornerShape(3.dp))
                                .padding(horizontal = 5.dp, vertical = 1.5.dp)
                        ) {
                            Text(
                                text = "UNGERADE SEITE $oddPageNumber",
                                fontFamily = CinzelFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                color = StarkWhite
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (hasGeneratedImage) motif.title else "NOIR BILD-ATELIER",
                            fontFamily = CinzelFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = SinCityYellow,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Action Buttons: "Satz auswählen" & "Bilder erzeugen"
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(SinCityYellow)
                            .border(1.dp, Color.Black, RoundedCornerShape(6.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onOpenSentenceSelector()
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("sin_city_choose_sentence_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Prägnanten Satz wählen",
                            tint = Color.Black,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Satz auswählen",
                            fontFamily = CinzelFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = Color.Black
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (hasGeneratedImage) NoirCharcoal else SinCityRed)
                            .border(1.dp, SinCityYellow.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                            .clickable(enabled = !isGeneratingImage) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onGenerateSinCityImage()
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("sin_city_generate_action_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isGeneratingImage) {
                            CircularProgressIndicator(
                                color = SinCityYellow,
                                strokeWidth = 1.8.dp,
                                modifier = Modifier.size(13.dp)
                            )
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Bilder erzeugen",
                                    tint = if (hasGeneratedImage) SinCityYellow else StarkWhite,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = if (hasGeneratedImage) "Neu erzeugen" else "KI-Bild erzeugen",
                                    fontFamily = CinzelFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp,
                                    color = if (hasGeneratedImage) SinCityYellow else StarkWhite
                                )
                            }
                        }
                    }
                }
            }

            // Main Sin City Noir Comic Panel
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .border(2.dp, StarkWhite, RoundedCornerShape(4.dp))
                    .testTag("sin_city_artwork_canvas")
            ) {
                if (hasGeneratedImage && aiBitmap != null) {
                    // 1. Manually Generated High-Resolution Artwork
                    Image(
                        bitmap = aiBitmap.asImageBitmap(),
                        contentDescription = motif.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Deep Noir atmospheric top & bottom shadow vignette
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colorStops = arrayOf(
                                        0.0f to Color.Black.copy(alpha = 0.65f),
                                        0.18f to Color.Transparent,
                                        0.68f to Color.Transparent,
                                        1.0f to Color.Black.copy(alpha = 0.88f)
                                    )
                                )
                            )
                    )

                    // Top Noir Graphic Novel Stamp Overlay
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${motif.subtitle}  ·  ${currentPage.chapterTitle}",
                            fontFamily = CinzelFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp,
                            color = StarkWhite.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Interactive Yellow Frank Miller Quote Box at Bottom
                    if (keySentence.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp)
                                .shadow(10.dp, RoundedCornerShape(2.dp))
                                .background(SinCityYellow, RoundedCornerShape(2.dp))
                                .border(2.5.dp, Color.Black, RoundedCornerShape(2.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onOpenSentenceSelector()
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .testTag("sin_city_quote_box")
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.FormatQuote,
                                            contentDescription = null,
                                            tint = SinCityRed,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = motif.title,
                                            fontFamily = CinzelFontFamily,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 9.sp,
                                            color = Color.Black
                                        )
                                    }
                                    Text(
                                        text = "SATZ ÄNDERN",
                                        fontFamily = CinzelFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 8.sp,
                                        color = Color.Black.copy(alpha = 0.72f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "„${keySentence.trim().removeSurrounding("\"").removeSurrounding("„", "“")}“",
                                    fontFamily = CinzelFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    lineHeight = 15.sp,
                                    color = Color.Black,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                if (isGeneratingImage) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.88f))
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                color = SinCityYellow,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Text(
                                text = "TEXT-TO-IMAGE KI-SYNTHESE...",
                                fontFamily = CinzelFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = SinCityYellow,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Dein Satz wird als Prompt visualisiert:\n„${keySentence.take(75)}“",
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                color = StarkWhite.copy(alpha = 0.9f),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                } else if (!hasGeneratedImage || aiBitmap == null) {
                    // 2. Manual Placeholder / Workshop State (No Image Generated Yet!)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(NoirCharcoal, NoirBlack)
                                )
                            )
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SinCityYellow.copy(alpha = 0.15f))
                                .border(1.5.dp, SinCityYellow, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = SinCityYellow,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "TEXT-TO-IMAGE KI-BILDERZEUGUNG",
                            fontFamily = CinzelFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            letterSpacing = 1.sp,
                            color = SinCityYellow
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Dein geschriebener Satz dient direkt als Prompt. Klicke auf 'Bilder erzeugen', um ein neues, individuelles Sin City Comic-Artwork zu generieren.",
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            color = StarkWhite.copy(alpha = 0.82f),
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        if (keySentence.isNotBlank()) {
                            // Chosen sentence preview box
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(SinCityYellow.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                                    .border(1.dp, SinCityYellow.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Gewählter Satz: „$keySentence“",
                                    fontFamily = CinzelFontFamily,
                                    fontSize = 10.sp,
                                    color = SinCityYellow,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        // Prominent Action Buttons
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onOpenSentenceSelector()
                                },
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                    containerColor = Color.Transparent,
                                    contentColor = SinCityYellow
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .border(1.2.dp, SinCityYellow, RoundedCornerShape(8.dp))
                                    .height(42.dp)
                                    .testTag("workshop_choose_sentence_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    tint = SinCityYellow,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Satz auswählen",
                                    fontFamily = CinzelFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = SinCityYellow
                                )
                            }

                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onGenerateSinCityImage()
                                },
                                enabled = !isGeneratingImage,
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                    containerColor = SinCityYellow,
                                    contentColor = Color.Black
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .border(1.2.dp, Color.Black, RoundedCornerShape(8.dp))
                                    .height(42.dp)
                                    .testTag("workshop_generate_image_btn")
                            ) {
                                if (isGeneratingImage) {
                                    CircularProgressIndicator(
                                        color = Color.Black,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = SinCityRed,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Bilder erzeugen",
                                        fontFamily = CinzelFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 11.sp,
                                        color = Color.Black
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
