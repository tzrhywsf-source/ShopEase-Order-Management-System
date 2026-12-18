public class WalletPayment implements PaymentMethod {
    private final String phoneNumber;
    private double balance;

    public WalletPayment(String phoneNumber, double balance) {
        if (phoneNumber == null || !phoneNumber.matches("01\\d{9}"))
            throw new IllegalArgumentException("Phone number must be exactly 11 digits and start with 01.");
        if (balance < 0) throw new IllegalArgumentException("Wallet balance must be 0 or more.");
        this.phoneNumber = phoneNumber;
        this.balance = balance;
    }

    public String getName() { return "Wallet " + phoneNumber; }
    public double calculateFee(double orderTotal) { return 0.00; }

    public boolean pay(double amount) {
        if (balance < amount) return false;
        balance -= amount;
        return true;
    }
}
