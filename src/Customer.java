public class Customer extends User{
    private String fullName;
    private String email;
    private String phone;

    public Customer(String id, String username, String password, String fullName, String email, String phone) {
        super(id, username, password);
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }
}
