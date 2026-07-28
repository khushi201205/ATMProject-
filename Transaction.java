import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {
    private String type;          // DEPOSIT, WITHDRAW, TRANSFER_OUT, TRANSFER_IN
    private double amount;
    private double balanceAfter;
    private LocalDateTime dateTime;
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    public Transaction(String type, double amount, double balanceAfter) {
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.dateTime = LocalDateTime.now();
    }

    // Constructor used while loading from file (existing timestamp)
    public Transaction(String type, double amount, double balanceAfter, LocalDateTime dateTime) {
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.dateTime = dateTime;
    }

    public String getType() { return type; }
    public double getAmount() { return amount; }
    public double getBalanceAfter() { return balanceAfter; }
    public LocalDateTime getDateTime() { return dateTime; }
    public String getFormattedDateTime() { return dateTime.format(FORMATTER); }

    // Line format used to persist into transactions.txt
    // accNo|type|amount|balanceAfter|dateTime
    public String toFileString(String accNo) {
        return accNo + "|" + type + "|" + amount + "|" + balanceAfter + "|" + dateTime;
    }

    @Override
    public String toString() {
        return String.format("%-20s %-12s ₹%-10.2f Balance: ₹%-10.2f",
                getFormattedDateTime(), type, amount, balanceAfter);
    }
}

