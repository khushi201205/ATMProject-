 import java.util.List;
import java.util.Scanner;

public class ATM{
    private Bank bank;
    private Scanner sc;

    public ATM(Bank bank) {
        this.bank = bank;
        this.sc = new Scanner(System.in);
    }

    public void start() {
        System.out.println("======================================");
        System.out.println("      WELCOME TO JAVA BANK ATM");
        System.out.println("======================================");

        boolean running = true;
        while (running) {
            System.out.println("\n1. Login");
            System.out.println("2. Create New Account");
            System.out.println("3. Exit");
            System.out.print("Enter Choice: ");
            int mainChoice = readInt();

            switch (mainChoice) {
                case 1:
                    BankAccount acc = login();
                    if (acc != null) {
                        sessionMenu(acc);
                    }
                    break;
                case 2:
                    createAccount();
                    break;
                case 3:
                    running = false;
                    System.out.println("Thank you for using our ATM. Visit again!");
                    break;
                default:
                    System.out.println("Invalid Choice.");
            }
        }
        bank.saveAll();
        sc.close();
    }

    private BankAccount login() {
        System.out.print("Enter Account Number: ");
        String accNo = sc.next();
        BankAccount acc = bank.getAccount(accNo);
        if (acc == null) {
            System.out.println("Account not found.");
            return null;
        }

        int attempts = 3;
        while (attempts > 0) {
            System.out.print("Enter PIN: ");
            String pin = sc.next();
            if (acc.checkPin(pin)) {
                System.out.println("Login successful. Welcome, " + acc.getHolderName() + "!");
                return acc;
            } else {
                attempts--;
                System.out.println("Incorrect PIN. Attempts left: " + attempts);
            }
        }
        System.out.println("Too many failed attempts. Returning to main menu.");
        return null;
    }

    private void createAccount() {
        System.out.print("Enter new Account Number: ");
        String accNo = sc.next();
        if (bank.accountExists(accNo)) {
            System.out.println("Account number already exists.");
            return;
        }
        sc.nextLine(); // consume leftover newline
        System.out.print("Enter Holder Name: ");
        String name = sc.nextLine();
        System.out.print("Set 4-digit PIN: ");
        String pin = sc.next();
        System.out.print("Enter Opening Deposit: ₹");
        double opening = readDouble();

        bank.createAccount(accNo, name, pin, opening);
        System.out.println("Account created successfully! Account No: " + accNo);
    }

    private void sessionMenu(BankAccount account) {
        int choice;
        do {
            System.out.println("\n========= ATM MENU (" + account.getAccountNumber() + ") =========");
            System.out.println("1. Check Balance");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Money Transfer");
            System.out.println("5. Transaction History (Full)");
            System.out.println("6. Mini Statement (Last 5)");
            System.out.println("7. Change PIN");
            System.out.println("8. Logout");
            System.out.print("Enter Choice: ");
            choice = readInt();

            switch (choice) {
                case 1:
                    System.out.println("Current Balance : ₹" + account.getBalance());
                    break;
                case 2:
                    System.out.print("Enter Deposit Amount: ₹");
                    double deposit = readDouble();
                    if (account.deposit(deposit)) {
                        bank.saveAccounts();
                        bank.saveTransaction(account.getAccountNumber(),
                                account.getHistory().get(account.getHistory().size() - 1));
                    }
                    break;
                case 3:
                    System.out.print("Enter Withdrawal Amount: ₹");
                    double withdraw = readDouble();
                    if (account.withdraw(withdraw)) {
                        bank.saveAccounts();
                        bank.saveTransaction(account.getAccountNumber(),
                                account.getHistory().get(account.getHistory().size() - 1));
                    }
                    break;
                case 4:
                    handleTransfer(account);
                    break;
                case 5:
                    printHistory(account, account.getHistory().size());
                    break;
                case 6:
                    printHistory(account, 5);
                    break;
                case 7:
                    changePin(account);
                    break;
                case 8:
                    System.out.println("Logged out successfully.");
                    break;
                default:
                    System.out.println("Invalid Choice.");
            }
        } while (choice != 8);
    }

    private void handleTransfer(BankAccount from) {
        System.out.print("Enter Recipient Account Number: ");
        String toAccNo = sc.next();
        if (toAccNo.equals(from.getAccountNumber())) {
            System.out.println("Cannot transfer to your own account.");
            return;
        }
        System.out.print("Enter Amount to Transfer: ₹");
        double amount = readDouble();

        boolean success = bank.transfer(from.getAccountNumber(), toAccNo, amount);
        if (success) {
            bank.saveAccounts();
            List<Transaction> fromHist = from.getHistory();
            bank.saveTransaction(from.getAccountNumber(), fromHist.get(fromHist.size() - 1));

            BankAccount to = bank.getAccount(toAccNo);
            List<Transaction> toHist = to.getHistory();
            bank.saveTransaction(toAccNo, toHist.get(toHist.size() - 1));
        }
    }

    private void printHistory(BankAccount account, int limit) {
        List<Transaction> history = account.getHistory();
        if (history.isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        System.out.println("\n---- Transaction History ----");
        int start = Math.max(0, history.size() - limit);
        for (int i = start; i < history.size(); i++) {
            System.out.println(history.get(i));
        }
    }

    private void changePin(BankAccount account) {
        System.out.print("Enter Current PIN: ");
        String currentPin = sc.next();
        if (!account.checkPin(currentPin)) {
            System.out.println("Incorrect current PIN.");
            return;
        }
        System.out.print("Enter New 4-digit PIN: ");
        String newPin = sc.next();
        account.changePin(newPin);
        bank.saveAccounts();
        System.out.println("PIN changed successfully.");
    }

    private int readInt() {
        while (!sc.hasNextInt()) {
            System.out.print("Please enter a valid number: ");
            sc.next();
        }
        return sc.nextInt();
    }

    private double readDouble() {
        while (!sc.hasNextDouble()) {
            System.out.print("Please enter a valid amount: ");
            sc.next();
        }
        return sc.nextDouble();
    }
}
