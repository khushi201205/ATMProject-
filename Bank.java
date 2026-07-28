import java.io.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class Bank {
    private Map<String, BankAccount> accounts;
    private static final String ACCOUNTS_FILE = "accounts.txt";
    private static final String TRANSACTIONS_FILE = "transactions.txt";

    public Bank() {
        accounts = new HashMap<>();
        loadAccounts();
        loadTransactions();
    }

    public BankAccount getAccount(String accNo) {
        return accounts.get(accNo);
    }

    public boolean accountExists(String accNo) {
        return accounts.containsKey(accNo);
    }

    public BankAccount createAccount(String accNo, String holderName, String pin, double openingBalance) {
        BankAccount acc = new BankAccount(accNo, holderName, pin, openingBalance);
        accounts.put(accNo, acc);
        saveAccounts();
        return acc;
    }

    // Transfers money between two accounts; returns true only if fully successful
    public boolean transfer(String fromAccNo, String toAccNo, double amount) {
        BankAccount from = accounts.get(fromAccNo);
        BankAccount to = accounts.get(toAccNo);
        if (from == null || to == null) {
            System.out.println("One of the accounts does not exist.");
            return false;
        }
        if (!from.debitForTransfer(amount)) {
            System.out.println("Transfer failed: invalid amount or insufficient balance.");
            return false;
        }
        to.creditFromTransfer(amount);
        System.out.println("₹" + amount + " transferred successfully to " + toAccNo);
        return true;
    }

    // ---------- File persistence ----------

    public void saveAccounts() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ACCOUNTS_FILE))) {
            for (BankAccount acc : accounts.values()) {
                pw.println(acc.toFileString());
            }
        } catch (IOException e) {
            System.out.println("Error saving accounts: " + e.getMessage());
        }
    }

    public void saveTransaction(String accNo, Transaction t) {
        try (FileWriter fw = new FileWriter(TRANSACTIONS_FILE, true);
             PrintWriter pw = new PrintWriter(fw)) {
            pw.println(t.toFileString(accNo));
        } catch (IOException e) {
            System.out.println("Error saving transaction: " + e.getMessage());
        }
    }

    private void loadAccounts() {
        File file = new File(ACCOUNTS_FILE);
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|");
                String accNo = parts[0];
                String pin = parts[1];
                String name = parts[2];
                double balance = Double.parseDouble(parts[3]);
                accounts.put(accNo, new BankAccount(accNo, name, pin, balance));
            }
        } catch (IOException e) {
            System.out.println("Error loading accounts: " + e.getMessage());
        }
    }

    private void loadTransactions() {
        File file = new File(TRANSACTIONS_FILE);
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|");
                String accNo = parts[0];
                String type = parts[1];
                double amount = Double.parseDouble(parts[2]);
                double balanceAfter = Double.parseDouble(parts[3]);
                LocalDateTime dt = LocalDateTime.parse(parts[4]);
                BankAccount acc = accounts.get(accNo);
                if (acc != null) {
                    acc.addLoadedTransaction(new Transaction(type, amount, balanceAfter, dt));
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading transactions: " + e.getMessage());
        }
    }

    // Call this once at the very end of the session to persist everything cleanly
    public void saveAll() {
        saveAccounts();
        try (PrintWriter pw = new PrintWriter(new FileWriter(TRANSACTIONS_FILE))) {
            for (BankAccount acc : accounts.values()) {
                for (Transaction t : acc.getHistory()) {
                    pw.println(t.toFileString(acc.getAccountNumber()));
                }
            }
        } catch (IOException e) {
            System.out.println("Error saving transactions: " + e.getMessage());
        }
    }
}


