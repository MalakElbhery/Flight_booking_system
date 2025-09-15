import java.util.ArrayList;
import java.util.List;
public class Booking {
    private Customer customer;
    private Flight flight;
    private String status = "Pending";
    private String referenceNumber;
    private String seatClass;



    public Booking(Customer customer, Flight flight) {
        this.customer = customer;
        this.flight = flight;
        this.status = "Pending";
        this.referenceNumber = generateReferenceNumber();
    }


    public Customer getCustomer() {
        return customer;
    }

    public Flight getFlight() {
        return flight;
    }

    public String getStatus() {
        return status;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setFlight(Flight flight) {
        this.flight = flight;
    }

    @Override
    public String toString() {
        return "Flight: " + flight.getFlightno() +
                " | " + flight.getFrom() + " → " + flight.getTo() +
                " @ " + flight.getDateTime() +
                " | Customer: " + customer.getFullName() +
                " (ID: " + customer.getId() + ")"+
                " | Status: " + status;
    }

    private String generateReferenceNumber() {
        return "BK" + System.currentTimeMillis();
    }

    private List<Passenger> passengers = new ArrayList<>();

    public void addPassenger(Passenger p) {
        passengers.add(p);
    }

    public List<Passenger> getPassengers() {
        return passengers;
    }

    private Payment payment;

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public Payment getPayment() {
        return payment;
    }

    public String getSeatClass() {
        return seatClass;
    }

    public void setSeatClass(String seatClass) {
        this.seatClass = seatClass;
    }


}

