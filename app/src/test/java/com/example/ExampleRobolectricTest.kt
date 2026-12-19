package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.model.LearningData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @Test
  fun readStringFromContext() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Kids Learn", appName)
  }

  @Test
  fun verifyAlphabetDatasetComplete() {
    assertEquals(26, LearningData.alphabetList.size)
    assertEquals('A', LearningData.alphabetList.first().letter)
    assertEquals('Z', LearningData.alphabetList.last().letter)
  }

  @Test
  fun verifyNumbersDatasetComplete() {
    assertEquals(20, LearningData.numbersList.size)
    assertEquals(1, LearningData.numbersList.first().number)
    assertEquals(20, LearningData.numbersList.last().number)
  }

  @Test
  fun verifyStickersAndEncouragementAvailable() {
    assertTrue(LearningData.stickerRewards.isNotEmpty())
    assertTrue(LearningData.correctionPraisePhrases.isNotEmpty())
    assertTrue(LearningData.gentleEncouragements.isNotEmpty())
  }
}
