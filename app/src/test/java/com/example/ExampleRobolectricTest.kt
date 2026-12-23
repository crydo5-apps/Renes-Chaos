package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.domain.SinCityAnalyzer
import com.example.domain.SinCityMotif
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

import androidx.room.Room
import com.example.data.local.AppDatabase
import com.example.data.repository.DiaryRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Rene\'s Chaos", appName)
  }

  @Test
  fun `sin city analyzer detects underworld motif`() {
    val text = "Ich saß im dunklen Hinterzimmer. Das Kokain-Business war mein Business."
    val keySentence = SinCityAnalyzer.detectBestKeySentence(text)
    val motif = SinCityAnalyzer.detectMotif(keySentence, text)
    assertEquals("Das Kokain-Business war mein Business.", keySentence)
    assertEquals(SinCityMotif.UNDERWORLD_BUSINESS, motif)
  }

  @Test
  fun `insert new diary entry with mood and content stores correctly`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val inMemoryDb = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    val repo = DiaryRepository(inMemoryDb.diaryDao())

    val newId = repo.insertNewEntry(
        chapterTitle = "Kapitel 1: Meine Erinnerungen",
        pageTitle = "Erster sonniger Herbsttag",
        content = "Heute spazierte ich durch den goldenen Wald. Die Luft war kühl und klar.",
        mood = "Dankbar",
        moodScore = 8.5f,
        moodKeywords = "Dankbarkeit, Natur, Ruhe",
        inkStyle = "Sepia"
    )

    assertTrue("Inserted page ID must be greater than 0", newId > 0)
    val savedPage = repo.getPageById(newId).first()
    assertNotNull(savedPage)
    assertEquals("Kapitel 1: Meine Erinnerungen", savedPage?.chapterTitle)
    assertEquals("Erster sonniger Herbsttag", savedPage?.pageTitle)
    assertEquals("Heute spazierte ich durch den goldenen Wald. Die Luft war kühl und klar.", savedPage?.content)
    assertEquals("Dankbar", savedPage?.mood)
    assertEquals(8.5f, savedPage?.moodScore ?: 0f, 0.01f)
    assertEquals("Dankbarkeit, Natur, Ruhe", savedPage?.moodKeywords)
    assertEquals("Sepia", savedPage?.inkStyle)

    inMemoryDb.close()
  }
}
