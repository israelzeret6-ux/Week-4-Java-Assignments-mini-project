import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class BeginnerBankExtension {

    public static void main(String[] args) {
        List<Account> accounts = new ArrayList<>();
        accounts.add(new SavingsAccount("ACC-001", "Dana", 4_182.55, 0.03));
        accounts.add(new CheckingAccount("ACC-002", "Marcus", 890.00, 300.00));

        System.out.println("=== STARTING ACCOUNTS ===");
        accounts.forEach(System.out::println);

        Account checking = accounts.get(1);
        System.out.println("\nWithdraw $1,000 from checking: "
                + checking.withdraw(1_000.00));
        System.out.println("Checking balance: $"
                + String.format("%.2f", checking.getBalance()));

        saveAccounts(accounts, "accounts.csv");

        System.out.println("\n=== LOADED FROM FILE ===");
        loadAccounts("accounts.csv").forEach(System.out::println);
    }

    private static void saveAccounts(List<Account> accounts, String fileName) {
        List<String> lines = accounts.stream()
                .map(Account::toCsv)
                .toList();

        try {
            Files.write(Path.of(fileName), lines);
            System.out.println("\nSaved accounts to " + fileName);
        } catch (IOException exception) {
            System.out.println("Could not save accounts: "
                    + exception.getMessage());
        }
    }

    private static List<Account> loadAccounts(String fileName) {
        List<Account> loaded = new ArrayList<>();

        try {
            for (String line : Files.readAllLines(Path.of(fileName))) {
                String[] parts = line.split(",");
                String type = parts[0];
                String number = parts[1];
                String owner = parts[2];
                double balance = Double.parseDouble(parts[3]);
                double specialValue = Double.parseDouble(parts[4]);

                if (type.equals("SAVINGS")) {
                    loaded.add(new SavingsAccount(
                            number, owner, balance, specialValue));
                } else if (type.equals("CHECKING")) {
                    loaded.add(new CheckingAccount(
                            number, owner, balance, specialValue));
                }
            }
        } catch (IOException | NumberFormatException exception) {
            System.out.println("Could not load accounts: "
                    + exception.getMessage());
        }

        return loaded;
    }

    private abstract static class Account {
        private final String number;
        private final String owner;
        protected double balance;

        Account(String number, String owner, double balance) {
            this.number = number;
            this.owner = owner;
            this.balance = balance;
        }

        public double getBalance() {
            return balance;
        }

        public void deposit(double amount) {
            if (amount <= 0) {
                throw new IllegalArgumentException("Deposit must be positive.");
            }
            balance += amount;
        }

        public abstract boolean withdraw(double amount);

        public abstract String getType();

        protected abstract double getSpecialValue();

        public String toCsv() {
            return getType() + "," + number + "," + owner + ","
                    + balance + "," + getSpecialValue();
        }

        @Override
        public String toString() {
            return getType() + " | " + number + " | " + owner
                    + " | $" + String.format("%.2f", balance);
        }
    }

    private static class SavingsAccount extends Account {
        private final double annualInterestRate;

        SavingsAccount(String number, String owner, double balance,
                       double annualInterestRate) {
            super(number, owner, balance);
            this.annualInterestRate = annualInterestRate;
        }

        @Override
        public boolean withdraw(double amount) {
            if (amount <= 0 || amount > balance || amount > 500) {
                return false;
            }
            balance -= amount;
            return true;
        }

        @Override
        public String getType() {
            return "SAVINGS";
        }

        @Override
        protected double getSpecialValue() {
            return annualInterestRate;
        }
    }

    private static class CheckingAccount extends Account {
        private final double overdraftLimit;

        CheckingAccount(String number, String owner, double balance,
                        double overdraftLimit) {
            super(number, owner, balance);
            this.overdraftLimit = overdraftLimit;
        }

        @Override
        public boolean withdraw(double amount) {
            if (amount <= 0 || balance - amount < -overdraftLimit) {
                return false;
            }
            balance -= amount;
            return true;
        }

        @Override
        public String getType() {
            return "CHECKING";
        }

        @Override
        protected double getSpecialValue() {
            return overdraftLimit;
        }
    }
}
