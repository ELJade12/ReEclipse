package jyscos;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Unit tests for the date check in InputHelper (the email and phone checks are
 * tested in CustomerTest).
 *
 * Student number: 21327332
 */
public class InputHelperTest {

    @Test
    public void ordinaryDatesAreAccepted() {
        assertTrue(InputHelper.isValidDate("01/01/2027"));
        assertTrue(InputHelper.isValidDate("30/12/2026"));
        assertTrue(InputHelper.isValidDate("31/12/2027"));
    }

    @Test
    public void thirtyOneDaysAreOnlyAllowedInTheLongMonths() {
        assertTrue(InputHelper.isValidDate("31/01/2027"));
        assertFalse(InputHelper.isValidDate("31/04/2027"));
        assertFalse(InputHelper.isValidDate("31/06/2027"));
        assertFalse(InputHelper.isValidDate("31/09/2027"));
        assertFalse(InputHelper.isValidDate("31/11/2027"));
    }

    @Test
    public void the29thOfFebruaryOnlyExistsInLeapYears() {
        assertTrue(InputHelper.isValidDate("29/02/2028"));    // divisible by 4
        assertTrue(InputHelper.isValidDate("29/02/2000"));    // divisible by 400
        assertFalse(InputHelper.isValidDate("29/02/2027"));   // not a leap year
        assertFalse(InputHelper.isValidDate("29/02/2100"));   // divisible by 100 but not 400
        assertFalse(InputHelper.isValidDate("30/02/2028"));
    }

    @Test
    public void dayAndMonthMustBeInRange() {
        assertFalse(InputHelper.isValidDate("00/01/2027"));
        assertFalse(InputHelper.isValidDate("32/01/2027"));
        assertFalse(InputHelper.isValidDate("01/00/2027"));
        assertFalse(InputHelper.isValidDate("01/13/2027"));
    }

    @Test
    public void theYearMustBeBetween2000And2100() {
        assertTrue(InputHelper.isValidDate("01/01/2000"));
        assertTrue(InputHelper.isValidDate("01/01/2100"));
        assertFalse(InputHelper.isValidDate("01/01/1999"));
        assertFalse(InputHelper.isValidDate("01/01/2101"));
    }

    @Test
    public void theFormatMustBeExactlyDDSlashMMSlashYYYY() {
        assertFalse(InputHelper.isValidDate("1/1/2027"));
        assertFalse(InputHelper.isValidDate("01/01/27"));
        assertFalse(InputHelper.isValidDate("01-01-2027"));
        assertFalse(InputHelper.isValidDate("2027/01/01"));
        assertFalse(InputHelper.isValidDate("01/01/2027/"));
        assertFalse(InputHelper.isValidDate("01/01"));
    }

    @Test
    public void textThatIsNotADateIsRejectedWithoutCrashing() {
        assertFalse(InputHelper.isValidDate(null));
        assertFalse(InputHelper.isValidDate(""));
        assertFalse(InputHelper.isValidDate("ab/cd/efgh"));
        assertFalse(InputHelper.isValidDate("tomorrow"));
    }
}
