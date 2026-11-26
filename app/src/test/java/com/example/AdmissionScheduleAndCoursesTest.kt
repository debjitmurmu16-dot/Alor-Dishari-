package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import com.example.data.AdmissionMode
import com.example.data.AdmissionScheduleHelper
import com.example.data.AppLanguage
import com.example.data.InstitutionCatalog
import com.example.data.InstitutionInfo
import com.example.ui.screens.CoursesScreen
import com.example.ui.theme.AlorDishariTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.net.URLDecoder
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AdmissionScheduleAndCoursesTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun istTimeMillis(
        year: Int,
        monthZeroBased: Int,
        day: Int,
        hour: Int,
        minute: Int,
        second: Int
    ): Long = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata")).apply {
        clear()
        set(year, monthZeroBased, day, hour, minute, second)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    @Test
    fun `catalog preserves unique courses and applies requested batch updates`() {
        val courses = InstitutionCatalog.officialCourses
        assertEquals(courses.size, courses.map { it.id }.toSet().size)

        val bramhastra = courses.first { it.id == "class_x_madhyamik_2026_27" }
        assertEquals("BRAMHASTRA BATCH", bramhastra.batchName)
        assertEquals("ONGOING", bramhastra.batchStatus)
        assertEquals(999L, bramhastra.priceInr)
        assertEquals("Join Bramhāstra Batch", bramhastra.ctaLabel)

        val xiXii = courses.first { it.id == "class_xi_xii_english_batch" }
        assertEquals(AdmissionMode.DIRECT_ENQUIRY, xiXii.admissionMode)
        assertEquals("Enquire Now", xiXii.ctaLabel)

        val shaktiman = courses.first { it.id == "alor_dishari_master_course" }
        assertEquals("SHAKTIMAN COURSE", shaktiman.title)
        assertEquals(1L, shaktiman.priceInr)

        val vToIx = courses.filter {
            it.id in setOf(
                "class_v_2027_28",
                "class_vi_2027_28",
                "class_vii_2027_28",
                "class_viii_2027_28",
                "class_ix_2027_28"
            )
        }
        assertEquals(5, vToIx.size)
        assertTrue(vToIx.all { it.admissionMode == AdmissionMode.SCHEDULED_DEC_5 })
    }

    @Test
    fun `class xi xii enquiry url uses configured teacher contact and exact message`() {
        val url = InstitutionInfo.buildClassXiXiiWhatsAppUrl()
        assertTrue(url.startsWith("https://wa.me/918145614076?text="))
        val encoded = url.substringAfter("?text=")
        val decoded = URLDecoder.decode(encoded, "UTF-8")
        assertEquals(
            "Hello Sir, I am interested in joining the Class XI–XII course at ALOR DISHARI English Tuition. Please share the batch details, fees, schedule and admission information.",
            decoded
        )
    }

    @Test
    fun `countdown before Dec 5 2026 IST is closed and transitions open automatically on Dec 5 2026 IST`() {
        val oneSecondBeforeOpen = istTimeMillis(2026, Calendar.DECEMBER, 4, 23, 59, 59)
        val beforeCountdown = AdmissionScheduleHelper.getClassVToIxCountdown(oneSecondBeforeOpen)
        assertFalse(beforeCountdown.isOpen)
        assertEquals(0L, beforeCountdown.days)
        assertEquals(0L, beforeCountdown.hours)
        assertEquals(0L, beforeCountdown.minutes)
        assertEquals(1L, beforeCountdown.seconds)

        val twoDaysBeforeOpen = istTimeMillis(2026, Calendar.DECEMBER, 3, 0, 0, 0)
        val twoDaysCountdown = AdmissionScheduleHelper.getClassVToIxCountdown(twoDaysBeforeOpen)
        assertFalse(twoDaysCountdown.isOpen)
        assertEquals(2L, twoDaysCountdown.days)

        val exactOpenInstant = istTimeMillis(2026, Calendar.DECEMBER, 5, 0, 0, 0)
        assertTrue(AdmissionScheduleHelper.isClassVToIxAdmissionOpen(exactOpenInstant))
        val openCountdown = AdmissionScheduleHelper.getClassVToIxCountdown(exactOpenInstant)
        assertTrue(openCountdown.isOpen)
        assertEquals("Admissions Open", openCountdown.formatted())
    }

    @Test
    fun `courses screen shows coming soon before Dec 5 2026 and hides v to ix enroll button`() {
        val nov26Ist = istTimeMillis(2026, Calendar.NOVEMBER, 26, 22, 24, 55)
        composeTestRule.setContent {
            AlorDishariTheme {
                CoursesScreen(
                    language = AppLanguage.EN,
                    isSignedIn = true,
                    userProfile = null,
                    courseOverrides = emptyList(),
                    enrollments = emptyList(),
                    payments = emptyList(),
                    onRequireSignIn = {},
                    onSubmitPayment = { _, _, _, _ -> },
                    nowMillisOverride = nov26Ist
                )
            }
        }
        composeTestRule.waitForIdle()

        val list = composeTestRule.onNodeWithTag("courses_lazy_list")
        composeTestRule.onNodeWithText("Admissions for Classes V–IX will begin on 5 December 2026.").assertIsDisplayed()

        list.performScrollToNode(hasTestTag("enroll_btn_class_x_madhyamik_2026_27"))
        composeTestRule.onNodeWithTag("enroll_btn_class_x_madhyamik_2026_27").assertIsDisplayed().assertIsEnabled()
        composeTestRule.onNodeWithText("Join Bramhāstra Batch").assertIsDisplayed()

        list.performScrollToNode(hasTestTag("enquire_btn_class_xi_xii_english_batch"))
        composeTestRule.onNodeWithTag("enquire_btn_class_xi_xii_english_batch").assertIsDisplayed().assertIsEnabled()

        list.performScrollToNode(hasTestTag("coming_soon_note_class_ix_2027_28"))
        composeTestRule.onNodeWithTag("coming_soon_note_class_ix_2027_28").assertIsDisplayed()
        composeTestRule.onNodeWithTag("enroll_btn_class_ix_2027_28").assertDoesNotExist()

        list.performScrollToNode(hasTestTag("course_card_alor_dishari_master_course"))
        composeTestRule.onNodeWithTag("course_card_alor_dishari_master_course").assertIsDisplayed()
    }

    @Test
    fun `courses screen enables class v to ix admissions automatically on Dec 5 2026 IST`() {
        val dec5Ist = istTimeMillis(2026, Calendar.DECEMBER, 5, 0, 0, 1)
        composeTestRule.setContent {
            AlorDishariTheme {
                CoursesScreen(
                    language = AppLanguage.EN,
                    isSignedIn = true,
                    userProfile = null,
                    courseOverrides = emptyList(),
                    enrollments = emptyList(),
                    payments = emptyList(),
                    onRequireSignIn = {},
                    onSubmitPayment = { _, _, _, _ -> },
                    nowMillisOverride = dec5Ist
                )
            }
        }
        composeTestRule.waitForIdle()

        val list = composeTestRule.onNodeWithTag("courses_lazy_list")
        list.performScrollToNode(hasTestTag("enroll_btn_class_ix_2027_28"))
        composeTestRule.onNodeWithTag("enroll_btn_class_ix_2027_28").assertIsDisplayed().assertIsEnabled()

        list.performScrollToNode(hasTestTag("enroll_btn_class_v_2027_28"))
        composeTestRule.onNodeWithTag("enroll_btn_class_v_2027_28").assertIsDisplayed().assertIsEnabled()
    }
}
