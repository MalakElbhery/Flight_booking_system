public class Passenger {
    private String name;
    private String passportNumber;
    private String dateOfBirth;
    private String specialRequest;

    public Passenger(String name, String passportNumber, String dateOfBirth, String specialRequest) {
        this.name = name;
        this.passportNumber = passportNumber;
        this.dateOfBirth = dateOfBirth;
        this.specialRequest = specialRequest;
    }

    public String getName() { return name; }
    public String getPassportNumber() { return passportNumber; }
    public String getDateOfBirth() { return dateOfBirth; }
    public String getSpecialRequest() { return specialRequest; }

    @Override
    public String toString() {
        return name + " | Passport: " + passportNumber + " | DOB: " + dateOfBirth +
                (specialRequest.isEmpty() ? "" : " | Special: " + specialRequest);
    }
}
