public class Main {
        public static void main(String[] args) {
        Bank bank = new Bank();

         
        if (!bank.accountExists("1001")) {
            bank.createAccount("1001", "Demo User", "1234", 10000);
            System.out.println("(Demo account created -> Acc No: 1001, PIN: 1234)");
        }

        ATM atm = new ATM(bank);
        atm.start();
    }
}
    

