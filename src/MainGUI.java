import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.io.FileWriter;
import java.util.UUID;
public class MainGUI {
    private FlightBookingSystem system;

    public MainGUI(FlightBookingSystem system) {
        this.system = system;
        showLoginScreen();
    }
    private boolean isValidPassword(String password) {
        if (password.length() < 6) return false;
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) hasLetter = true;
            if (Character.isDigit(c)) hasDigit = true;
        }
        return hasLetter && hasDigit;
    }


    private void showLoginScreen() {
        JFrame frame = new JFrame("Flight Booking System - Login");
        frame.setSize(400, 250);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new GridLayout(6, 1));

        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JButton loginBtn = new JButton("Login");
        JButton registerBtn = new JButton("Register as Customer");

        frame.add(new JLabel("Username:"));
        frame.add(usernameField);
        frame.add(new JLabel("Password:"));
        frame.add(passwordField);
        frame.add(loginBtn);
        frame.add(registerBtn);

        loginBtn.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());

            User user = system.login(username, password);

            if (user == null) {
                JOptionPane.showMessageDialog(frame, "Invalid username or password.");
            } else if (user instanceof Customer) {
                frame.dispose();
                showCustomerHome((Customer) user);
            } else if (user instanceof Agent) {
                frame.dispose();
                showAgentHome((Agent) user);
            } else if (user instanceof Administrator) {
                frame.dispose();
                showAdminHome((Administrator) user);
            }
        });

        registerBtn.addActionListener(e -> {
            frame.dispose();
            showRegisterScreen();
        });

        frame.setVisible(true);
    }

    private void showRegisterScreen() {
        JFrame frame = new JFrame("Register - Customer");
        frame.setSize(400, 400);
        frame.setLayout(new GridLayout(7, 2));

        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();

        JButton registerBtn = new JButton("Register");
        JButton backBtn = new JButton("Back");

        frame.add(new JLabel("Username:")); frame.add(usernameField);
        frame.add(new JLabel("Password:")); frame.add(passwordField);
        frame.add(new JLabel("Full Name:")); frame.add(nameField);
        frame.add(new JLabel("Email:")); frame.add(emailField);
        frame.add(new JLabel("Phone:")); frame.add(phoneField);
        frame.add(registerBtn); frame.add(backBtn);

        registerBtn.addActionListener(e -> {
            String id = system.generateCustomerId();
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            String fullName = nameField.getText();
            String email = emailField.getText();
            String phone = phoneField.getText();

            if (!isValidPassword(password)) {
                JOptionPane.showMessageDialog(frame, "Password must be at least 6 characters and contain both letters and numbers.");
                return;
            }

            Customer newCustomer = new Customer(id, username, password, fullName, email, phone);
            system.addUser(newCustomer);
            system.saveUser(newCustomer, "flightbooking/data/users.txt");

            JOptionPane.showMessageDialog(frame, "Customer registered successfully!\nYour ID: " + id);
            frame.dispose();
            showLoginScreen();
        });

        backBtn.addActionListener(e -> {
            frame.dispose();
            showLoginScreen();
        });

        frame.setVisible(true);
    }




    private void showCustomerHome(Customer customer) {
        JFrame frame = new JFrame("Welcome " + customer.getFullName());
        frame.setSize(400, 250);
        frame.setLayout(new GridLayout(3, 1));

        JButton viewFlightsBtn = new JButton("View & Book Flights");
        JButton myBookingsBtn = new JButton("My Bookings");
        JButton logoutBtn = new JButton("Logout");

        viewFlightsBtn.addActionListener(e -> {
            frame.dispose();
            showFlights(customer);
        });

        myBookingsBtn.addActionListener(e -> {
            frame.dispose();
            showUserBookings(customer);
        });

        logoutBtn.addActionListener(e -> {
            frame.dispose();
            showLoginScreen();
        });

        frame.add(viewFlightsBtn);
        frame.add(myBookingsBtn);
        frame.add(logoutBtn);

        frame.setVisible(true);
    }

    private void showFlights(Customer user) {
        JFrame frame = new JFrame("Available Flights");
        frame.setSize(500, 400);
        frame.setLayout(new BorderLayout());

        JTextArea area = new JTextArea();
        JScrollPane scroll = new JScrollPane(area);
        area.setEditable(false);

        for (Flight f : system.getAllFlights()) {
            area.append(f.toString() + "\n");
            area.append("Economy: " + f.getSeatPrices().get("Economy") + " - Available: " + f.getSeatAvailability().get("Economy") + "\n");
            area.append("Business: " + f.getSeatPrices().get("Business") + " - Available: " + f.getSeatAvailability().get("Business") + "\n");
            area.append("First: " + f.getSeatPrices().get("First") + " - Available: " + f.getSeatAvailability().get("First") + "\n\n");
        }

        JButton back = new JButton("Back");
        JButton book = new JButton("Book Flight");
        JTextField flightInput = new JTextField(10);

        JPanel bottom = new JPanel(new GridLayout(2, 1));
        JPanel inputPanel = new JPanel();
        inputPanel.add(new JLabel("Enter Flight No:"));
        inputPanel.add(flightInput);
        inputPanel.add(book);

        bottom.add(inputPanel);
        bottom.add(back);

        book.addActionListener(e -> {
            String flightNo = flightInput.getText();
            Flight flight = system.getFlightByNumber(flightNo);
            if (flight != null) {
                String[] seatClasses = {"Economy", "Business", "First"};
                JComboBox<String> seatClassBox = new JComboBox<>(seatClasses);

                int seatResult = JOptionPane.showConfirmDialog(frame, seatClassBox, "Select Seat Class", JOptionPane.OK_CANCEL_OPTION);
                if (seatResult == JOptionPane.OK_OPTION) {
                    String selectedClass = (String) seatClassBox.getSelectedItem();

                    int availableSeats = flight.getSeatAvailability().getOrDefault(selectedClass, 0);
                    if (availableSeats <= 0) {
                        JOptionPane.showMessageDialog(frame, "No seats available in " + selectedClass);
                        return;
                    }

                    Booking booking = new Booking(user, flight);
                    booking.setSeatClass(selectedClass);

                    try {
                        String input = JOptionPane.showInputDialog(frame, "How many passengers?");
                        int count = Integer.parseInt(input);

                        if (count > availableSeats) {
                            JOptionPane.showMessageDialog(frame, "Only " + availableSeats + " seats available in " + selectedClass);
                            return;
                        }

                        for (int i = 1; i <= count; i++) {
                            JTextField nameField = new JTextField();
                            JTextField passportField = new JTextField();
                            JTextField dobField = new JTextField();
                            JTextField requestField = new JTextField();

                            JPanel panel = new JPanel(new GridLayout(4, 2));
                            panel.add(new JLabel("Name:")); panel.add(nameField);
                            panel.add(new JLabel("Passport Number:")); panel.add(passportField);
                            panel.add(new JLabel("Date of Birth:")); panel.add(dobField);
                            panel.add(new JLabel("Special Request:")); panel.add(requestField);

                            int result = JOptionPane.showConfirmDialog(frame, panel, "Passenger " + i, JOptionPane.OK_CANCEL_OPTION);
                            if (result == JOptionPane.OK_OPTION) {
                                Passenger p = new Passenger(
                                        nameField.getText(),
                                        passportField.getText(),
                                        dobField.getText(),
                                        requestField.getText()
                                );
                                booking.addPassenger(p);
                            }
                        }

                        flight.getSeatAvailability().put(selectedClass, availableSeats - count);

                        system.addBooking(booking);
                        system.saveBooking(booking, "flightbooking/data/bookings.txt");
                        system.savePassengers(booking);

                        JOptionPane.showMessageDialog(frame, "Flight booked successfully in " + selectedClass + " class.\nPrice per passenger: " + flight.getSeatPrices().get(selectedClass));

                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(frame, "Invalid number of passengers.");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(frame, "Invalid flight number.");
            }
        });

        back.addActionListener(e -> {
            frame.dispose();
            showCustomerHome(user);
        });

        frame.add(scroll, BorderLayout.CENTER);
        frame.add(bottom, BorderLayout.SOUTH);
        frame.setVisible(true);
    }




    private void showUserBookings(Customer user) {
        JFrame frame = new JFrame("Your Bookings");
        frame.setSize(600, 400);
        frame.setLayout(new BorderLayout());

        DefaultListModel<Booking> bookingModel = new DefaultListModel<>();
        for (Booking b : system.getBookingsByUser(user)) {
            bookingModel.addElement(b);
        }

        JList<Booking> bookingList = new JList<>(bookingModel);
        JScrollPane scrollPane = new JScrollPane(bookingList);

        JButton confirmBtn = new JButton("Confirm & Pay");
        JButton cancelBtn = new JButton("Cancel Selected Booking");
        JButton itineraryBtn = new JButton("Generate Itinerary");
        JButton backBtn = new JButton("Back");

        JPanel bottom = new JPanel();
        bottom.add(confirmBtn);
        bottom.add(cancelBtn);
        bottom.add(itineraryBtn);
        bottom.add(backBtn);

        confirmBtn.addActionListener(e -> {
            Booking selected = bookingList.getSelectedValue();
            if (selected != null) {
                if (selected.getStatus().equals("Confirmed")) {
                    JOptionPane.showMessageDialog(frame, "Booking already confirmed.");
                } else {
                    String[] methods = {"Cash", "Credit_Card", "Bank_Transfer"};
                    String selectedMethod = (String) JOptionPane.showInputDialog(frame, "Select payment method:", "Payment Method", JOptionPane.QUESTION_MESSAGE, null, methods, methods[0]);
                    if (selectedMethod != null) {
                        Payment payment = new Payment(UUID.randomUUID().toString(), selected.getCustomer().getId() + "-" + selected.getFlight().getFlightno(), 1000, PaymentMethod.valueOf(selectedMethod));
                        selected.setPayment(payment);
                        selected.setStatus("Confirmed");
                        system.saveAllBookings();
                        bookingList.repaint();
                        JOptionPane.showMessageDialog(frame, "Payment successful via " + selectedMethod + ". Booking confirmed!");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(frame, "Please select a booking.");
            }
        });



        // Cancel Booking
        cancelBtn.addActionListener(e -> {
            Booking selected = bookingList.getSelectedValue();
            if (selected != null) {
                int confirm = JOptionPane.showConfirmDialog(frame,
                        "Are you sure you want to cancel this booking?",
                        "Confirm Cancel", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    system.cancelBooking(selected);
                    bookingModel.removeElement(selected);
                    JOptionPane.showMessageDialog(frame, "Booking canceled.");
                }
            } else {
                JOptionPane.showMessageDialog(frame, "Please select a booking to cancel.");
            }
        });

        // Generate Itinerary
        itineraryBtn.addActionListener(e -> {
            Booking selected = bookingList.getSelectedValue();
            if (selected != null) {
                Flight f = selected.getFlight();
                Customer c = selected.getCustomer();

                String content = "====== Flight Itinerary ======\n"
                        + "Passenger: " + c.getFullName() + "\n"
                        + "Email: " + c.getEmail() + "\n"
                        + "Phone: " + c.getPhone() + "\n\n"
                        + "Flight No: " + f.getFlightno() + "\n"
                        + "From: " + f.getFrom() + "\n"
                        + "To: " + f.getTo() + "\n"
                        + "Departure: " + f.getDateTime() + "\n"
                        + "Status: " + selected.getStatus() + "\n"
                        + "Reference: " + (selected.getPayment() != null ? selected.getPayment().getReferenceNumber() : "Not Paid") + "\n"
                        + "==============================";

                JTextArea area = new JTextArea(content);
                area.setEditable(false);
                JScrollPane textScroll = new JScrollPane(area);
                JOptionPane.showMessageDialog(frame, textScroll, "Your Itinerary", JOptionPane.INFORMATION_MESSAGE);

                try (FileWriter fw = new FileWriter("flightbooking/data/itinerary_" + c.getId() + "_" + f.getFlightno() + ".txt")) {
                    fw.write(content);
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            } else {
                JOptionPane.showMessageDialog(frame, "Please select a booking to generate itinerary.");
            }
        });

        backBtn.addActionListener(e -> {
            frame.dispose();
            showCustomerHome(user);
        });

        frame.add(scrollPane, BorderLayout.CENTER);
        frame.add(bottom, BorderLayout.SOUTH);
        frame.setVisible(true);
    }



    private void showAdminHome(Administrator admin) {
        JFrame frame = new JFrame("Admin Panel - " + admin.getUsername());
        frame.setSize(600, 500);
        frame.setLayout(new BorderLayout());

        DefaultListModel<User> userModel = new DefaultListModel<>();
        for (User user : system.getAllUsers()) {
            userModel.addElement(user);
        }

        JList<User> userList = new JList<>(userModel);
        userList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane userScroll = new JScrollPane(userList);

        JButton addUserBtn = new JButton("Add User");
        JButton deleteUserBtn = new JButton("Delete Selected User");
        JButton statsBtn = new JButton("Show System Stats");
        JButton logoutBtn = new JButton("Logout");

        JPanel controlPanel = new JPanel(new GridLayout(2, 2));
        controlPanel.add(addUserBtn);
        controlPanel.add(deleteUserBtn);
        controlPanel.add(statsBtn);
        controlPanel.add(logoutBtn);

        addUserBtn.addActionListener(e -> {
            JTextField usernameField = new JTextField();
            JTextField passwordField = new JTextField();
            String[] types = {"Customer", "Agent", "Administrator"};
            JComboBox<String> typeBox = new JComboBox<>(types);

            JPanel panel = new JPanel(new GridLayout(3, 2));
            panel.add(new JLabel("Username:")); panel.add(usernameField);
            panel.add(new JLabel("Password:")); panel.add(passwordField);
            panel.add(new JLabel("Type:")); panel.add(typeBox);

            int result = JOptionPane.showConfirmDialog(frame, panel, "Add User", JOptionPane.OK_CANCEL_OPTION);
            if (result == JOptionPane.OK_OPTION) {
                String username = usernameField.getText();
                String password = passwordField.getText();
                String type = (String) typeBox.getSelectedItem();

                if (!isValidPassword(password)) {
                    JOptionPane.showMessageDialog(frame, "Password must be at least 6 characters and contain both letters and numbers.");
                    return;
                }

                User newUser;
                String generatedId;

                if (type.equals("Customer")) {
                    generatedId = system.generateCustomerId();
                    newUser = new Customer(generatedId, username, password, "", "", "");
                    system.addUser(newUser);
                    system.saveUser((Customer) newUser, "flightbooking/data/users.txt");
                } else if (type.equals("Agent")) {
                    generatedId = system.generateAgentId();
                    newUser = new Agent(generatedId, username, password);
                    system.addUser(newUser);
                    try (FileWriter fw = new FileWriter("flightbooking/data/users.txt", true)) {
                        fw.write(generatedId + "," + username + "," + password + ",Agent\n");
                    } catch (Exception ex) { ex.printStackTrace(); }
                } else {
                    generatedId = system.generateAdminId();
                    newUser = new Administrator(generatedId, username, password);
                    system.addUser(newUser);
                    try (FileWriter fw = new FileWriter("flightbooking/data/users.txt", true)) {
                        fw.write(generatedId + "," + username + "," + password + ",Administrator\n");
                    } catch (Exception ex) { ex.printStackTrace(); }
                }

                userModel.addElement(newUser);
            }
        });


        deleteUserBtn.addActionListener(e -> {
            User selected = userList.getSelectedValue();
            if (selected != null) {
                int confirm = JOptionPane.showConfirmDialog(frame, "Are you sure you want to delete " + selected.getUsername() + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    userModel.removeElement(selected);
                    system.getAllUsers().remove(selected);
                    // Re-save all users to file
                    try (FileWriter fw = new FileWriter("flightbooking/data/users.txt", false)) {
                        for (User u : system.getAllUsers()) {
                            if (u instanceof Customer c)
                                fw.write(c.getId() + "," + c.getUsername() + "," + c.getPassword() + "," + c.getFullName() + "," + c.getEmail() + "," + c.getPhone() + "\n");
                            else
                                fw.write(u.getId() + "," + u.getUsername() + "," + u.getPassword() + "\n");
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            } else {
                JOptionPane.showMessageDialog(frame, "Please select a user to delete.");
            }
        });

        // Show Stats
        statsBtn.addActionListener(e -> {
            int totalUsers = system.getAllUsers().size();
            int totalFlights = system.getAllFlights().size();
            int totalBookings = system.getAllBookings().size();

            JOptionPane.showMessageDialog(frame,
                    "System Stats:\n" +
                            "Users: " + totalUsers + "\n" +
                            "Flights: " + totalFlights + "\n" +
                            "Bookings: " + totalBookings);
        });

        logoutBtn.addActionListener(e -> {
            frame.dispose();
            showLoginScreen();
        });

        frame.add(userScroll, BorderLayout.CENTER);
        frame.add(controlPanel, BorderLayout.SOUTH);
        frame.setVisible(true);
    }

    private void showAgentHome(Agent agent) {
        JFrame frame = new JFrame("Agent Panel - " + agent.getUsername());
        frame.setSize(400, 400);
        frame.setLayout(new GridLayout(6, 1));

        JButton addFlightBtn = new JButton("Add New Flight");
        JButton bookForCustomerBtn = new JButton("Book for Customer");
        JButton modifyBookingBtn = new JButton("Modify Booking");
        JButton reportBtn = new JButton("Generate Report");
        JButton logoutBtn = new JButton("Logout");

        frame.add(addFlightBtn);
        frame.add(bookForCustomerBtn);
        frame.add(modifyBookingBtn);
        frame.add(reportBtn);
        frame.add(logoutBtn);

        addFlightBtn.addActionListener(e -> {
            frame.dispose();
            showAddFlightScreen(agent);
        });

        bookForCustomerBtn.addActionListener(e -> {
            frame.dispose();
            showAgentBookingScreen(agent);
        });

        modifyBookingBtn.addActionListener(e -> {
            frame.dispose();
            showModifyBookingScreen(agent);
        });

        reportBtn.addActionListener(e -> {
            frame.dispose();
            showAgentReportScreen(agent);
        });

        logoutBtn.addActionListener(e -> {
            frame.dispose();
            showLoginScreen();
        });

        frame.setVisible(true);
    }



    private void showAgentBookingScreen(Agent agent) {
        JFrame frame = new JFrame("Agent - Create Booking for Customer");
        frame.setSize(400, 250);
        frame.setLayout(new GridLayout(4, 2));

        JTextField customerIdField = new JTextField();
        JTextField flightNoField = new JTextField();
        JButton bookBtn = new JButton("Book");
        JButton backBtn = new JButton("Back");

        frame.add(new JLabel("Customer ID:")); frame.add(customerIdField);
        frame.add(new JLabel("Flight No:")); frame.add(flightNoField);
        frame.add(bookBtn); frame.add(backBtn);

        bookBtn.addActionListener(e -> {
            String customerId = customerIdField.getText();
            String flightNo = flightNoField.getText();

            Customer customer = system.getCustomerById(customerId);
            Flight flight = system.getFlightByNumber(flightNo);

            if (customer != null && flight != null) {
                String[] seatClasses = {"Economy", "Business", "First"};
                JComboBox<String> seatClassBox = new JComboBox<>(seatClasses);

                int seatResult = JOptionPane.showConfirmDialog(frame, seatClassBox, "Select Seat Class", JOptionPane.OK_CANCEL_OPTION);
                if (seatResult == JOptionPane.OK_OPTION) {
                    String selectedClass = (String) seatClassBox.getSelectedItem();

                    int availableSeats = flight.getSeatAvailability().getOrDefault(selectedClass, 0);
                    if (availableSeats <= 0) {
                        JOptionPane.showMessageDialog(frame, "No seats available in " + selectedClass);
                        return;
                    }

                    Booking booking = new Booking(customer, flight);
                    booking.setSeatClass(selectedClass);

                    try {
                        String input = JOptionPane.showInputDialog(frame, "How many passengers?");
                        int count = Integer.parseInt(input);

                        if (count > availableSeats) {
                            JOptionPane.showMessageDialog(frame, "Only " + availableSeats + " seats available in " + selectedClass);
                            return;
                        }

                        for (int i = 1; i <= count; i++) {
                            JTextField nameField = new JTextField();
                            JTextField passportField = new JTextField();
                            JTextField dobField = new JTextField();
                            JTextField requestField = new JTextField();

                            JPanel panel = new JPanel(new GridLayout(4, 2));
                            panel.add(new JLabel("Name:")); panel.add(nameField);
                            panel.add(new JLabel("Passport Number:")); panel.add(passportField);
                            panel.add(new JLabel("Date of Birth:")); panel.add(dobField);
                            panel.add(new JLabel("Special Request:")); panel.add(requestField);

                            int result = JOptionPane.showConfirmDialog(frame, panel, "Passenger " + i, JOptionPane.OK_CANCEL_OPTION);
                            if (result == JOptionPane.OK_OPTION) {
                                Passenger p = new Passenger(
                                        nameField.getText(),
                                        passportField.getText(),
                                        dobField.getText(),
                                        requestField.getText()
                                );
                                booking.addPassenger(p);
                            }
                        }

                        flight.getSeatAvailability().put(selectedClass, availableSeats - count);

                        system.addBooking(booking);
                        system.saveBooking(booking, "data/bookings.txt");
                        system.savePassengers(booking);

                        JOptionPane.showMessageDialog(frame, "Booking created successfully in " + selectedClass + " class.\nPrice per passenger: " + flight.getSeatPrices().get(selectedClass));

                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(frame, "Error: Invalid input.");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(frame, "Invalid customer ID or flight number.");
            }
        });

        backBtn.addActionListener(e -> {
            frame.dispose();
            showAgentHome(agent);
        });

        frame.setVisible(true);
    }



    private void showAddFlightScreen(Agent agent) {
        JFrame frame = new JFrame("Add New Flight");
        frame.setSize(500, 500);
        frame.setLayout(new GridLayout(10, 2));

        JTextField flightNoField = new JTextField();
        JTextField airlineField = new JTextField();
        JTextField fromField = new JTextField();
        JTextField toField = new JTextField();
        JTextField depField = new JTextField(); // 2025-05-20T08:30
        JTextField arrField = new JTextField(); // 2025-05-20T10:30

        JTextField ecoPrice = new JTextField("1000");
        JTextField busPrice = new JTextField("2500");
        JTextField firstPrice = new JTextField("5000");

        JTextField ecoSeats = new JTextField("50");
        JTextField busSeats = new JTextField("20");
        JTextField firstSeats = new JTextField("10");

        JButton addBtn = new JButton("Add Flight");
        JButton backBtn = new JButton("Back");

        frame.add(new JLabel("Flight No:")); frame.add(flightNoField);
        frame.add(new JLabel("Airline:")); frame.add(airlineField);
        frame.add(new JLabel("From:")); frame.add(fromField);
        frame.add(new JLabel("To:")); frame.add(toField);
        frame.add(new JLabel("Departure (yyyy-MM-ddTHH:mm):")); frame.add(depField);
        frame.add(new JLabel("Arrival (yyyy-MM-ddTHH:mm):")); frame.add(arrField);

        frame.add(new JLabel("Economy Price:")); frame.add(ecoPrice);
        frame.add(new JLabel("Business Price:")); frame.add(busPrice);
        frame.add(new JLabel("First Class Price:")); frame.add(firstPrice);

        frame.add(new JLabel("Economy Seats:")); frame.add(ecoSeats);
        frame.add(new JLabel("Business Seats:")); frame.add(busSeats);
        frame.add(new JLabel("First Class Seats:")); frame.add(firstSeats);

        frame.add(addBtn); frame.add(backBtn);

        addBtn.addActionListener(e -> {
            try {
                String flightNo = flightNoField.getText();
                String airline = airlineField.getText();
                String from = fromField.getText();
                String to = toField.getText();
                LocalDateTime depTime = LocalDateTime.parse(depField.getText());
                LocalDateTime arrTime = LocalDateTime.parse(arrField.getText());

                Flight flight = new Flight(flightNo, from, to, depTime, arrTime, airline);

                flight.getSeatPrices().put("Economy", Double.parseDouble(ecoPrice.getText()));
                flight.getSeatPrices().put("Business", Double.parseDouble(busPrice.getText()));
                flight.getSeatPrices().put("First", Double.parseDouble(firstPrice.getText()));

                flight.getSeatAvailability().put("Economy", Integer.parseInt(ecoSeats.getText()));
                flight.getSeatAvailability().put("Business", Integer.parseInt(busSeats.getText()));
                flight.getSeatAvailability().put("First", Integer.parseInt(firstSeats.getText()));

                system.getAllFlights().add(flight);

                try (FileWriter fw = new FileWriter("flightbooking/data/flights.txt", true)) {
                    fw.write(flightNo + "," + airline + "," + from + "," + to + "," +
                            depField.getText() + "," + arrField.getText() + "\n");
                }

                JOptionPane.showMessageDialog(frame, "Flight added successfully!");
                frame.dispose();
                showAgentHome(agent);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Invalid input. Please check and try again.");
            }
        });

        backBtn.addActionListener(e -> {
            frame.dispose();
            showAgentHome(agent);
        });

        frame.setVisible(true);
    }


    private void showModifyBookingScreen(Agent agent) {
        JFrame frame = new JFrame("Modify Booking");
        frame.setSize(600, 450);
        frame.setLayout(new BorderLayout());

        DefaultListModel<Booking> bookingModel = new DefaultListModel<>();
        for (Booking b : system.getAllBookings()) {
            bookingModel.addElement(b);
        }

        JList<Booking> bookingList = new JList<>(bookingModel);
        JScrollPane scroll = new JScrollPane(bookingList);

        JComboBox<Flight> flightCombo = new JComboBox<>();
        for (Flight f : system.getAllFlights()) {
            flightCombo.addItem(f);
        }

        JButton updateBtn = new JButton("Update Booking");
        JButton backBtn = new JButton("Back");

        JPanel bottom = new JPanel(new GridLayout(2, 1));
        JPanel modifyPanel = new JPanel();

        modifyPanel.add(new JLabel("New Flight:"));
        modifyPanel.add(flightCombo);
        modifyPanel.add(updateBtn);

        bottom.add(modifyPanel);
        bottom.add(backBtn);

        updateBtn.addActionListener(e -> {
            Booking selected = bookingList.getSelectedValue();
            Flight newFlight = (Flight) flightCombo.getSelectedItem();
            if (selected != null && newFlight != null) {
                selected.setFlight(newFlight);
                system.saveAllBookings();
                bookingList.repaint();
                JOptionPane.showMessageDialog(frame, "Booking updated successfully.");
            } else {
                JOptionPane.showMessageDialog(frame, "Please select a booking and flight.");
            }
        });

        backBtn.addActionListener(e -> {
            frame.dispose();
            showAgentHome(agent);
        });

        frame.add(scroll, BorderLayout.CENTER);
        frame.add(bottom, BorderLayout.SOUTH);
        frame.setVisible(true);
    }


    private void showAgentReportScreen(Agent agent) {
        JFrame frame = new JFrame("System Report");
        frame.setSize(500, 400);
        frame.setLayout(new BorderLayout());

        JTextArea area = new JTextArea();
        area.setEditable(false);

        int totalBookings = system.getAllBookings().size();
        int totalFlights = system.getAllFlights().size();
        long totalCustomers = system.getAllUsers().stream().filter(u -> u instanceof Customer).count();

        StringBuilder report = new StringBuilder();
        report.append("===== System Report =====\n");
        report.append("Total Customers: ").append(totalCustomers).append("\n");
        report.append("Total Flights: ").append(totalFlights).append("\n");
        report.append("Total Bookings: ").append(totalBookings).append("\n\n");

        report.append("Bookings per Flight:\n");
        for (Flight flight : system.getAllFlights()) {
            long count = system.getAllBookings().stream()
                    .filter(b -> b.getFlight().getFlightno().equals(flight.getFlightno()))
                    .count();
            report.append("- ").append(flight.getFlightno()).append(": ").append(count).append(" bookings\n");
        }

        area.setText(report.toString());
        frame.add(new JScrollPane(area), BorderLayout.CENTER);

        JButton backBtn = new JButton("Back");
        backBtn.addActionListener(e -> {
            frame.dispose();
            showAgentHome(agent);
        });

        frame.add(backBtn, BorderLayout.SOUTH);
        frame.setVisible(true);
    }

}
