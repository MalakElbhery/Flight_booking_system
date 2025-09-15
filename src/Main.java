//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        FlightBookingSystem system = new FlightBookingSystem();
        system.loadUsers("flightbooking/data/users.txt");
        system.loadFlights("flightbooking/data/flights.txt");
        system.loadBookings("flightbooking/data/bookings.txt");

        new MainGUI(system);
    }
}