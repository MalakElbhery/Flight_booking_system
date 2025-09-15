import java.time.LocalDateTime;
import java.util.HashMap;
public class Flight {
    private String flightno;
    private String from;
    private String to;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private String airline;

    private HashMap<String, Double> seatPrices = new HashMap<>();
    private HashMap<String, Integer> seatAvailability = new HashMap<>();

    public Flight(String flightno, String from, String to, LocalDateTime departureTime, LocalDateTime arrivalTime, String airline) {
        this.flightno = flightno;
        this.from = from;
        this.to = to;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.airline = airline;
    }

    public String getFlightno() { return flightno; }
    public String getFrom() { return from; }
    public String getTo() { return to; }
    public LocalDateTime getDateTime() { return departureTime; }
    public LocalDateTime getArrivalTime() { return arrivalTime; }
    public String getAirline() { return airline; }
    public HashMap<String, Double> getSeatPrices() { return seatPrices; }
    public HashMap<String, Integer> getSeatAvailability() { return seatAvailability; }

    @Override
    public String toString() {
        return flightno + " | " + from + " ➔ " + to + " @ " + departureTime;
    }
}
