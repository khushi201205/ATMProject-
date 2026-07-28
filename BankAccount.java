import java.util.ArrayList;
import java.util.List;

public class BankAccount {
    private String accountNumber;
    private String holderName;
    private String pin;
    private double balance;
    private List<Transaction> history;

    public BankAccount(String accountNumber, String holderName, String pin, double balance) {
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.pin = pin;
        this.balance = balance;
        this.history = new ArrayList<>();
    }

    public String getAccountNumber() { return accountNumber; }
    public String getHolderName() { return holderName; }
    public double getBalance() { return balance; }
    public List<Transaction> getHistory() { return history; }

    public boolean checkPin(String enteredPin) {
        return pin.equals(enteredPin);
    }

    public void changePin(String newPin) {
        this.pin = newPin;
    }

    public String getPin() { return pin; } // needed only for saving to file

    public boolean deposit(double amount) {
        if (amount <= 0) {
            System.out.println("Invalid deposit amount.");
            return false;
        }
        balance += amount;
        Transaction t = new Transaction("DEPOSIT", amount, balance);
        history.add(t);
        System.out.println("₹" + amount + " deposited successfully. New Balance: ₹" + balance);
        return true;
    }

    public boolean withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("Invalid withdrawal amount.");
            return false;
        }
        if (amount > balance) {
            System.out.println("Insufficient Balance.");
            return false;
        }
        balance -= amount;
        Transaction t = new Transaction("WITHDRAW", amount, balance);
        history.add(t);
        System.out.println("Rs" + amount + " withdrawn successfully. New Balance: ₹" + balance);
        return true;
    }

    // Used internally by transfer logic in Bank class (no println spam on both sides)
    public boolean debitForTransfer(double amount) {
        if (amount <= 0 || amount > balance) return false;
        balance -= amount;
        history.add(new Transaction("TRANSFER_OUT", amount, balance));
        return true;
    }

    public void creditFromTransfer(double amount) {
        balance += amount;
        history.add(new Transaction("TRANSFER_IN", amount, balance));
    }

    // Used only when loading old transactions back from file
    public void addLoadedTransaction(Transaction t) {
        history.add(t);
    }

    // accNo|pin|holderName|balance
    public String toFileString() {
        return accountNumber + "|" + pin + "|" + holderName + "|" + balance;
    }
}







