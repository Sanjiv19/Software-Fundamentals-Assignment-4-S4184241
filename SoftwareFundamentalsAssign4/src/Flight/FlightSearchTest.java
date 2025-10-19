package Flight;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class FlightSearchTest {

    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private static final String FUTURE_DATE  = LocalDate.now().plusDays(30).format(DTF);
    private static final String FUTURE_DATE2 = LocalDate.now().plusDays(40).format(DTF);
    private static final String PAST_DATE    = LocalDate.now().minusDays(1).format(DTF);

    // Condition 1: total passengers 1–9 and no negative child/infant counts
    @Test
    void testCondition1_PassengerTotalsAndNegatives() {
        FlightSearch fs = new FlightSearch();
        assertNull(fs.getDepartureDate());

        boolean result1 = fs.runFlightSearch(FUTURE_DATE, "mel", false, FUTURE_DATE2, "pvg",
                "economy", 2, -1, 0);
        assertFalse(result1);

        boolean result2 = fs.runFlightSearch(FUTURE_DATE, "mel", false, FUTURE_DATE2, "pvg",
                "economy", 2, 0, -2);
        assertFalse(result2);
    }

    // Condition 2: children not allowed in emergency row or first class
    @Test
    void testCondition2_ChildrenRestrictions() {
        FlightSearch fs = new FlightSearch();
        boolean res1 = fs.runFlightSearch(FUTURE_DATE, "mel", true, FUTURE_DATE2, "pvg",
                "economy", 2, 1, 0);
        assertFalse(res1);

        boolean res2 = fs.runFlightSearch(FUTURE_DATE, "mel", false, FUTURE_DATE2, "pvg",
                "first", 2, 1, 0);
        assertFalse(res2);
    }

    // Condition 3: infants not allowed in emergency row or business class
    @Test
    void testCondition3_InfantRestrictions() {
        FlightSearch fs = new FlightSearch();
        boolean r1 = fs.runFlightSearch(FUTURE_DATE, "mel", true, FUTURE_DATE2, "pvg",
                "economy", 2, 0, 1);
        assertFalse(r1);

        boolean r2 = fs.runFlightSearch(FUTURE_DATE, "mel", false, FUTURE_DATE2, "pvg",
                "business", 2, 0, 1);
        assertFalse(r2);
    }

    // Condition 4: max two children per adult
    @Test
    void testCondition4_ChildrenToAdultRatio() {
        FlightSearch fs = new FlightSearch();
        boolean ok = fs.runFlightSearch(FUTURE_DATE, "mel", false, FUTURE_DATE2, "pvg",
                "economy", 1, 2, 0);
        assertTrue(ok);

        boolean bad = fs.runFlightSearch(FUTURE_DATE, "mel", false, FUTURE_DATE2, "pvg",
                "economy", 1, 3, 0);
        assertFalse(bad);
    }

    // Condition 5: max one infant per adult
    @Test
    void testCondition5_InfantLapRule() {
        FlightSearch fs = new FlightSearch();
        boolean ok = fs.runFlightSearch(FUTURE_DATE, "mel", false, FUTURE_DATE2, "pvg",
                "economy", 1, 0, 1);
        assertTrue(ok);

        boolean bad = fs.runFlightSearch(FUTURE_DATE, "mel", false, FUTURE_DATE2, "pvg",
                "economy", 1, 0, 2);
        assertFalse(bad);
    }

    // Condition 6: departure date cannot be in the past
    @Test
    void testCondition6_DepartureNotPast() {
        FlightSearch fs = new FlightSearch();
        boolean bad = fs.runFlightSearch(PAST_DATE, "mel", false, FUTURE_DATE2, "pvg",
                "economy", 1, 0, 0);
        assertFalse(bad);
    }

 // Condition 7: strict dd/MM/yyyy format and valid leap year
    @Test
    void testCondition7_StrictDateFormat() {
        FlightSearch fs = new FlightSearch();

        // invalid (not leap year)
        boolean bad = fs.runFlightSearch("29/02/2026", "mel", false, "10/03/2026", "pvg",
                "economy", 1, 0, 0);
        assertFalse(bad);

        // valid leap year (2028) with proper return date after departure
        boolean ok = fs.runFlightSearch("29/02/2028", "mel", false, "10/03/2028", "pvg",
                "economy", 1, 0, 0);
        assertTrue(ok);
    }


    // Condition 8: return date cannot be before departure date
    @Test
    void testCondition8_ReturnBeforeDeparture() {
        FlightSearch fs = new FlightSearch();
        LocalDate dep = LocalDate.now().plusDays(20);
        LocalDate ret = dep.minusDays(1);
        boolean bad = fs.runFlightSearch(dep.format(DTF), "mel", false, ret.format(DTF), "pvg",
                "economy", 1, 0, 0);
        assertFalse(bad);
    }

    // Condition 9: seating class must be valid
    @Test
    void testCondition9_SeatingClassValidation() {
        FlightSearch fs = new FlightSearch();
        boolean ok = fs.runFlightSearch(FUTURE_DATE, "mel", false, FUTURE_DATE2, "pvg",
                "premium economy", 1, 0, 0);
        assertTrue(ok);

        boolean bad = fs.runFlightSearch(FUTURE_DATE, "mel", false, FUTURE_DATE2, "pvg",
                "prem eco", 1, 0, 0);
        assertFalse(bad);
    }

    // Condition 10: only economy can have emergency row
    @Test
    void testCondition10_EmergencyRowRestriction() {
        FlightSearch fs = new FlightSearch();
        boolean ok = fs.runFlightSearch(FUTURE_DATE, "mel", true, FUTURE_DATE2, "pvg",
                "economy", 1, 0, 0);
        assertTrue(ok);

        boolean bad = fs.runFlightSearch(FUTURE_DATE, "mel", true, FUTURE_DATE2, "pvg",
                "first", 1, 0, 0);
        assertFalse(bad);
    }

    // Condition 11: airports valid and not identical
    @Test
    void testCondition11_AirportValidation() {
        FlightSearch fs = new FlightSearch();
        boolean ok = fs.runFlightSearch(FUTURE_DATE, "mel", false, FUTURE_DATE2, "pvg",
                "economy", 1, 0, 0);
        assertTrue(ok);

        boolean bad1 = fs.runFlightSearch(FUTURE_DATE, "mel", false, FUTURE_DATE2, "mel",
                "economy", 1, 0, 0);
        assertFalse(bad1);

        boolean bad2 = fs.runFlightSearch(FUTURE_DATE, "xyz", false, FUTURE_DATE2, "pvg",
                "economy", 1, 0, 0);
        assertFalse(bad2);
    }

    // All-valid scenario (covers valid combinations)
    @Test
    void testAllValidCombinations() {
        FlightSearch fs = new FlightSearch();

        // 1: economy with emergency row (no children)
        boolean r1 = fs.runFlightSearch(FUTURE_DATE, "mel", true, FUTURE_DATE2, "pvg",
                "economy", 2, 0, 0);
        assertTrue(r1);

        // 2: economy non-emergency (with child)
        boolean r2 = fs.runFlightSearch(FUTURE_DATE, "mel", false, FUTURE_DATE2, "pvg",
                "economy", 2, 1, 0);
        assertTrue(r2);

        // 3: business non-emergency
        boolean r3 = fs.runFlightSearch(FUTURE_DATE, "mel", false, FUTURE_DATE2, "pvg",
                "business", 2, 0, 0);
        assertTrue(r3);

        // 4: first class non-emergency
        boolean r4 = fs.runFlightSearch(FUTURE_DATE, "mel", false, FUTURE_DATE2, "pvg",
                "first", 2, 0, 0);
        assertTrue(r4);
    }
}
