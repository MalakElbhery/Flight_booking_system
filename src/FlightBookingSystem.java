import java.io.*;
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FlightBookingSystem {
    private List<User> users = new ArrayList<>();
    private List<Flight> flights = new ArrayList<>();
    private List<Booking> bookings = new ArrayList<>();

    //  Users
    public void loadUsers(String filepath) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filepath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                String id = parts[0];
                String username = parts[1];
                String password = parts[2];

                if (id.startsWith("ADM")) {
                    users.add(new Administrator(id, username, password));
                } else if (id.startsWith("A")) {
                    users.add(new Agent(id, username, password));
                } else if (id.startsWith("C")) {

                    if (parts.length == 6) {
                        String fullName = parts[3];
                        String email = parts[4];
                        String phone = parts[5];
                        users.add(new Customer(id, username, password, fullName, email, phone));
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading users: " + e.getMessage());
        }
    }


    public void saveUser(Customer customer, String path) {
        try (FileWriter fw = new FileWriter(path, true)) {
            fw.write(String.format("%s,%s,%s,%s,%s,%s\n",
                    customer.getId(), customer.getUsername(), customer.getPassword(),
                    customer.getFullName(), customer.getEmail(), customer.getPhone()));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void saveUser(Agent agent, String path) {
        try (FileWriter fw = new FileWriter(path, true)) {
            fw.write(String.format("%s,%s,%s,%s,%s,%s\n",
                    agent.getId(), agent.getUsername(), agent.getPassword()));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void saveUser(Administrator administrator, String path) {
        try (FileWriter fw = new FileWriter(path, true)) {
            fw.write(String.format("%s,%s,%s,%s,%s,%s\n",
                    administrator.getId(), administrator.getUsername(), administrator.getPassword()));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void addUser(User user) {
        users.add(user);
    }

    public User login(String username, String password) {
        for (User user : users) {
            if (user.login(username, password)) {
                return user;
            }
        }
        return null;
    }

    public List<User> getAllUsers() {
        return users;
    }

    // Flights
    public void loadFlights(String filePath) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 12) {
                    String flightNo = parts[0];
                    String airline = parts[1];
                    String from = parts[2];
                    String to = parts[3];
                    LocalDateTime departureTime = LocalDateTime.parse(parts[4]);
                    LocalDateTime arrivalTime = LocalDateTime.parse(parts[5]);

                    double econPrice = Double.parseDouble(parts[6]);
                    double busPrice = Double.parseDouble(parts[7]);
                    double firstPrice = Double.parseDouble(parts[8]);

                    int econSeats = Integer.parseInt(parts[9]);
                    int busSeats = Integer.parseInt(parts[10]);
                    int firstSeats = Integer.parseInt(parts[11]);

                    Flight flight = new Flight(flightNo, from, to, departureTime, arrivalTime, airline);
                    flight.getSeatPrices().put("Economy", econPrice);
                    flight.getSeatPrices().put("Business", busPrice);
                    flight.getSeatPrices().put("First", firstPrice);

                    flight.getSeatAvailability().put("Economy", econSeats);
                    flight.getSeatAvailability().put("Business", busSeats);
                    flight.getSeatAvailability().put("First", firstSeats);

                    flights.add(flight);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    public Flight getFlightByNumber(String flightNo) {
        for (Flight f : flights) {
            if (f.getFlightno().equals(flightNo)) {
                return f;
            }
        }
        return null;
    }

    public List<Flight> getAllFlights() {
        return flights;
    }

    // -------------------- Bookings --------------------
    public void addBooking(Booking booking) {
        bookings.add(booking);
        saveBooking(booking, "flightbooking/data/bookings.txt");
    }

    public void saveBooking(Booking booking, String path) {
        try (FileWriter writer = new FileWriter(path, true)) {
            String ref = booking.getPayment() != null ? booking.getPayment().getReferenceNumber() : "N/A";
            String status = booking.getStatus();
            String seatClass = booking.getSeatClass() != null ? booking.getSeatClass() : "N/A";
            writer.write(booking.getCustomer().getId() + "," +
                    booking.getFlight().getFlightno() + "," +
                    status + "," +
                    seatClass + "," +
                    ref + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    public void saveAllBookings() {
        try (FileWriter writer = new FileWriter("flightbooking/data/bookings.txt", false)) {
            for (Booking booking : bookings) {
                String ref = booking.getPayment() != null ? booking.getPayment().getReferenceNumber() : "N/A";
                String status = booking.getStatus();
                String seatClass = booking.getSeatClass() != null ? booking.getSeatClass() : "N/A";
                String method = booking.getPayment() != null ? booking.getPayment().getMethod().name() : "N/A";
                writer.write(booking.getCustomer().getId() + "," +
                        booking.getFlight().getFlightno() + "," +
                        status + "," +
                        seatClass + "," +
                        ref + "," + method + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }





    public List<Booking> getBookingsByUser(Customer user) {
        List<Booking> result = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.getCustomer().getId().equals(user.getId())) {
                result.add(b);
            }
        }
        return result;
    }

    public void loadBookings(String path) {
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 6) {
                    Customer c = getCustomerById(parts[0]);
                    Flight f = getFlightByNumber(parts[1]);
                    if (c != null && f != null) {
                        Booking booking = new Booking(c, f);
                        booking.setStatus(parts[2]);
                        booking.setSeatClass(parts[3]);
                        String ref = parts[4];
                        String methodStr = parts[5];
                        if (!ref.equals("N/A") && !methodStr.equals("N/A")) {
                            Payment payment = new Payment(ref, c.getId() + "-" + f.getFlightno(), 1000, PaymentMethod.valueOf(methodStr));
                            booking.setPayment(payment);
                        }
                        bookings.add(booking);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }






    private User findUserById(String id) {
        for (User user : users) {
            if (user.getId().equals(id)) {
                return user;
            }
        }
        return null;
    }
    public List<Booking> getAllBookings() {
        return bookings;
    }
    public String generateCustomerId() {
        long count = users.stream().filter(u -> u instanceof Customer).count();
        return "C" +(count + 1);
    }

    public String generateAgentId() {
        long count = users.stream().filter(u -> u instanceof Agent).count();
        return "A"+ (count + 1);
    }

    public String generateAdminId() {
        long count = users.stream().filter(u -> u instanceof Administrator).count();
        return "ADM" + (count + 1);
    }

    public void cancelBooking(Booking booking) {
        bookings.remove(booking);
        try (FileWriter fw = new FileWriter("flightbooking/data/bookings.txt", false)) {
            for (Booking b : bookings) {
                fw.write(b.getCustomer().getId() + "," +
                        b.getFlight().getFlightno() + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public Customer getCustomerById(String id) {
        for (User user : users) {
            if (user instanceof Customer && user.getId().equals(id)) {
                return (Customer) user;
            }
        }
        return null;
    }
    public void savePassengers(Booking booking) {
        try (FileWriter fw = new FileWriter("flightbooking/data/passengers.txt", true)) {
            for (Passenger p : booking.getPassengers()) {
                fw.write(booking.getCustomer().getId() + "," +
                        booking.getFlight().getFlightno() + "," +
                        p.getName() + "," +
                        p.getPassportNumber() + "," +
                        p.getDateOfBirth() + "," +
                        p.getSpecialRequest() + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
