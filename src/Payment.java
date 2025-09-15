import java.time.LocalDateTime;
public class Payment {
    private String paymentId;
    private String bookingId;
    private double amount;
    private PaymentMethod method;
    private String status;  // Paid, Pending
    private LocalDateTime paymentDate;
    private String referenceNumber;

    public Payment(String paymentId, String bookingId, double amount, PaymentMethod method) {
        this.paymentId = paymentId;
        this.bookingId = bookingId;
        this.amount = amount;
        this.method = method;
        this.status = "Paid";
        this.paymentDate = LocalDateTime.now();
        this.referenceNumber = "REF-" + bookingId + "-" + System.currentTimeMillis();
    }

    // Getters and Setters
    public String getPaymentId() { return paymentId; }
    public String getBookingId() { return bookingId; }
    public double getAmount() { return amount; }
    public PaymentMethod getMethod() { return method; }
    public String getStatus() { return status; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
    public String getReferenceNumber() { return referenceNumber; }
}
