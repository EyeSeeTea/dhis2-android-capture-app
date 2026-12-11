package org.dhis2.commons.periods.data

import org.hisp.dhis.android.core.period.PeriodType
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Date
import java.util.GregorianCalendar
import java.util.Locale

// EyeSeeTea customization - Session format ui like in server year-nextYear
class PeriodLabelProviderTest {
    private val periodLabelProvider = PeriodLabelProvider()

    @Test
    fun `Should label a yearly period as year and next year`() {
        assertEquals("2027-2028", yearlyLabelFor2027(forTags = false))
    }

    @Test
    fun `Should tag a yearly period as year and next year`() {
        assertEquals("2027-2028", yearlyLabelFor2027(forTags = true))
    }

    private fun yearlyLabelFor2027(forTags: Boolean) =
        periodLabelProvider(
            periodType = PeriodType.Yearly,
            periodId = "2027",
            periodStartDate = date(2027, GregorianCalendar.JANUARY, 1),
            periodEndDate = date(2027, GregorianCalendar.DECEMBER, 31),
            locale = Locale.ENGLISH,
            forTags = forTags,
        )

    private fun date(
        year: Int,
        month: Int,
        day: Int,
    ): Date = GregorianCalendar(year, month, day).time
}
