package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.model.CbcCalculator
import com.example.model.LabProfile
import com.example.pdf.CbcPdfGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("CBC Lab PDF", appName)
    }

    @Test
    fun `generate sample cbc pdf creates non empty file`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val file = CbcPdfGenerator.generatePdfFile(
            context = context,
            input = CbcCalculator.sampleReport(),
            profile = LabProfile()
        )
        assertTrue(file.exists())
        assertTrue(file.length() > 100L)
    }
}
