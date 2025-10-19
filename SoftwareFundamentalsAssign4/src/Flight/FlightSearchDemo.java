package Flight;

public class FlightSearchDemo {
    public static void main(String[] args) {

        FlightSearch fs = new FlightSearch();

        boolean valid = fs.runFlightSearch(
                "25/12/2025", "mel", false,
                "02/01/2026", "pvg", "economy",
                2, 1, 0
        );

        System.out.println("Test 1 (Valid): " + valid);
        if (valid) {
            System.out.println("Departure: " + fs.getDepartureDate());
            System.out.println("Return: " + fs.getReturnDate());
            System.out.println("From: " + fs.getDepartureAirportCode() + " → " + fs.getDestinationAirportCode());
            System.out.println("Seating: " + fs.getSeatingClass());
            System.out.println("Passengers: " +
                    (fs.getAdultPassengerCount() + fs.getChildPassengerCount() + fs.getInfantPassengerCount()));
        }

        boolean invalid = fs.runFlightSearch(
                "25/12/2025", "mel", true,
                "02/01/2026", "pvg", "business",
                2, 1, 0
        );

        System.out.println("\nTest 2 (Invalid): " + invalid);
        if (!invalid) {
            System.out.println("Attributes remain unchanged (validation failed).");
        }
    }
}
