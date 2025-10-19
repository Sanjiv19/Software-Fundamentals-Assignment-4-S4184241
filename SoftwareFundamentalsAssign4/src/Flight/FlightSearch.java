package Flight;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Set;

public class FlightSearch {

    private String  departureDate;
    private String  departureAirportCode;
    private boolean emergencyRowSeating;
    private String  returnDate;
    private String  destinationAirportCode;
    private String  seatingClass;
    private int     adultPassengerCount;
    private int     childPassengerCount;
    private int     infantPassengerCount;

    private static final ZoneId ZONE_MELBOURNE = ZoneId.of("Australia/Melbourne");
    private static final DateTimeFormatter DTF =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private static final Set<String> ALLOWED_AIRPORTS =
            Set.of("syd", "mel", "lax", "cdg", "del", "pvg", "doh");
    private static final Set<String> ALLOWED_SEATING =
            Set.of("economy", "premium economy", "business", "first");

    public String  getDepartureDate()        { return departureDate; }
    public String  getDepartureAirportCode() { return departureAirportCode; }
    public boolean isEmergencyRowSeating()   { return emergencyRowSeating; }
    public String  getReturnDate()           { return returnDate; }
    public String  getDestinationAirportCode(){ return destinationAirportCode; }
    public String  getSeatingClass()         { return seatingClass; }
    public int     getAdultPassengerCount()  { return adultPassengerCount; }
    public int     getChildPassengerCount()  { return childPassengerCount; }
    public int     getInfantPassengerCount() { return infantPassengerCount; }

    public boolean runFlightSearch(
            String departureDate,
            String departureAirportCode,
            boolean emergencyRowSeating,
            String returnDate,
            String destinationAirportCode,
            String seatingClass,
            int adultPassengerCount,
            int childPassengerCount,
            int infantPassengerCount
    ) {
        String depDateStr  = safeLowerTrim(departureDate);
        String retDateStr  = safeLowerTrim(returnDate);
        String depAirport  = safeLowerTrim(departureAirportCode);
        String destAirport = safeLowerTrim(destinationAirportCode);
        String seatClass   = safeLowerTrim(seatingClass);

        // Condition 1: total passengers 1–9 and no negative child/infant counts
        if (adultPassengerCount < 0 || childPassengerCount < 0 || infantPassengerCount < 0)
            return false;
        int total = adultPassengerCount + childPassengerCount + infantPassengerCount;
        if (total < 1 || total > 9)
            return false;

        // Condition 2: children not allowed in emergency row or first class
        if (childPassengerCount > 0) {
            if (emergencyRowSeating) return false;
            if ("first".equals(seatClass)) return false;
        }

        // Condition 3: infants not allowed in emergency row or business class
        if (infantPassengerCount > 0) {
            if (emergencyRowSeating) return false;
            if ("business".equals(seatClass)) return false;
        }

        // Condition 4: max two children per adult
        if (childPassengerCount > 2 * adultPassengerCount)
            return false;

        // Condition 5: max one infant per adult
        if (infantPassengerCount > adultPassengerCount)
            return false;

        // Condition 6: departure date cannot be in the past
        LocalDate depDate;
        try {
            depDate = LocalDate.parse(depDateStr, DTF);
        } catch (Exception e) {
            return false;
        }
        LocalDate today = LocalDate.now(ZONE_MELBOURNE);
        if (depDate.isBefore(today))
            return false;

        // Condition 7: strict dd/MM/yyyy date format and valid combination
        LocalDate retDate;
        try {
            retDate = LocalDate.parse(retDateStr, DTF);
        } catch (Exception e) {
            return false;
        }

        // Condition 8: return date cannot be before departure date
        if (retDate.isBefore(depDate))
            return false;

        // Condition 9: seating class must be valid
        if (!ALLOWED_SEATING.contains(seatClass))
            return false;

        // Condition 10: only economy can have emergency row
        if (emergencyRowSeating && !"economy".equals(seatClass))
            return false;

        // Condition 11: airports must be valid and not identical
        if (!ALLOWED_AIRPORTS.contains(depAirport) || !ALLOWED_AIRPORTS.contains(destAirport))
            return false;
        if (depAirport.equals(destAirport))
            return false;

        // all conditions passed → assign values
        this.departureDate         = depDateStr;
        this.departureAirportCode  = depAirport;
        this.emergencyRowSeating   = emergencyRowSeating;
        this.returnDate            = retDateStr;
        this.destinationAirportCode= destAirport;
        this.seatingClass          = seatClass;
        this.adultPassengerCount   = adultPassengerCount;
        this.childPassengerCount   = childPassengerCount;
        this.infantPassengerCount  = infantPassengerCount;

        return true;
    }

    private static String safeLowerTrim(String s) {
        return (s == null) ? null : s.trim().toLowerCase();
    }
}

