import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SecureBankMiniProject {

    public static void main(String[] args) {
        Bank bank = new Bank();

        Customer maya = new Customer("C001", "Maya Patel");
        Customer jordan = new Customer("C002", "Jordan Lee");
        Customer alex = new Customer("C003", "Alex Rivera");
        Customer israel = new Customer("C004", "Israel Weldesalassie");

        Account mayaAccount = new Account("ACC-1001", maya, 1_500.00);
        Account jordanAccount = new Account("ACC-1002", jordan, 600.00);
        Account alexAccount = new Account("ACC-1003", alex, 2_500.00);
        Account israelAccount = new Account("ACC-1004", israel, 3_200.00);

        bank.addAccount(mayaAccount);
        bank.addAccount(jordanAccount);
        bank.addAccount(alexAccount);
        bank.addAccount(israelAccount);

        mayaAccount.deposit(250.00);
        jordanAccount.deposit(125.00);
        alexAccount.withdraw(300.00);

        // Challenge: another deposit and withdrawal.
        israelAccount.deposit(400.00);
        israelAccount.withdraw(150.00);

        System.out.println("=== ALL SECUREBANK ACCOUNTS ===");
        bank.getAllAccounts().stream()
                .sorted((a, b) -> a.getAccountNumber().compareTo(b.getAccountNumber()))
                .forEach(System.out::println);

        // Challenge: change the minimum from $1,000 to $2,000.
        System.out.println("\n=== ACCOUNTS WITH $2,000+ ===");
        bank.findAccountsWithBalanceAtLeast(2_000.00)
                .forEach(System.out::println);

        // Challenge: find accounts by customer name.
        System.out.println("\n=== ACCOUNTS OWNED BY ISRAEL WELDESALASSIE ===");
        bank.findAccountsByCustomerName("Israel Weldesalassie")
                .forEach(System.out::println);

        // Challenge: total current balance across all accounts.
        System.out.printf("%nTotal current bank balance: $%.2f%n",
                bank.getTotalCurrentBalance());

        // Challenge: invalid deposit with exception handling.
        System.out.println("\n=== INVALID DEPOSIT TEST ===");
        try {
            mayaAccount.deposit(-50.00);
        } catch (IllegalArgumentException exception) {
            System.out.println("Transaction rejected: " + exception.getMessage());
        }

        // Challenge: transfer using the existing withdraw and deposit methods.
        System.out.println("\n=== TRANSFER TEST ===");
        try {
            bank.transfer(mayaAccount, jordanAccount, 200.00);
            System.out.println("Transfer successful.");
            System.out.println(mayaAccount);
            System.out.println(jordanAccount);
        } catch (IllegalArgumentException exception) {
            System.out.println("Transfer rejected: " + exception.getMessage());
        }

        // Challenge: stream-filter only withdrawals for one account.
        System.out.println("\n=== ISRAEL'S WITHDRAWALS ===");
        bank.findWithdrawals(israelAccount).forEach(System.out::println);

        // Challenge: save statements for every account.
        System.out.println("\n=== SAVING ALL STATEMENTS ===");
        bank.getAllAccounts().forEach(account -> {
            String fileName = "statements/" + account.getAccountNumber() + ".txt";
            StatementFileManager.saveStatement(account, fileName);
        });

        System.out.println("\n=== READING MAYA'S STATEMENT ===");
        StatementFileManager.printStatementFromFile("statements/ACC-1001.txt");
    }

    private static class Customer {
        private final String customerId;
        private final String name;

        Customer(String customerId, String name) {
            this.customerId = customerId;
            this.name = name;
        }

        public String getCustomerId() {
            return customerId;
        }

        public String getName() {
            return name;
        }

        @Override
        public String toString() {
            return customerId + " - " + name;
        }
    }

    private static class Transaction {
        private final String type;
        private final double amount;
        private final String description;

        Transaction(String type, double amount, String description) {
            this.type = type;
            this.amount = amount;
            this.description = description;
        }

        public String getType() {
            return type;
        }

        public double getAmount() {
            return amount;
        }

        @Override
        public String toString() {
            return type + " | $" + String.format("%.2f", amount)
                    + " | " + description;
        }
    }

    private static class Account {
        private final String accountNumber;
        private final Customer owner;
        private double balance;
        private final List<Transaction> transactions = new ArrayList<>();

        Account(String accountNumber, Customer owner, double openingBalance) {
            if (openingBalance < 0) {
                throw new IllegalArgumentException(
                        "Opening balance cannot be negative.");
            }

            this.accountNumber = accountNumber;
            this.owner = owner;
            this.balance = openingBalance;

            if (openingBalance > 0) {
                transactions.add(new Transaction(
                        "OPEN", openingBalance, "Opening balance"));
            }
        }

        public String getAccountNumber() {
            return accountNumber;
        }

        public Customer getOwner() {
            return owner;
        }

        public double getBalance() {
            return balance;
        }

        public List<Transaction> getTransactions() {
            return List.copyOf(transactions);
        }

        public void deposit(double amount) {
            deposit(amount, "Customer deposit");
        }

        public void deposit(double amount, String description) {
            if (amount <= 0) {
                throw new IllegalArgumentException(
                        "Deposit amount must be positive.");
            }

            balance += amount;
            transactions.add(new Transaction("DEPOSIT", amount, description));
        }

        public void withdraw(double amount) {
            withdraw(amount, "Customer withdrawal");
        }

        public void withdraw(double amount, String description) {
            if (amount <= 0) {
                throw new IllegalArgumentException(
                        "Withdrawal amount must be positive.");
            }
            if (amount > balance) {
                throw new IllegalArgumentException("Insufficient funds.");
            }

            balance -= amount;
            transactions.add(new Transaction("WITHDRAW", amount, description));
        }

        @Override
        public String toString() {
            return accountNumber + " | " + owner.getName()
                    + " | Balance: $" + String.format("%.2f", balance);
        }
    }

    private static class Bank {
        private final Map<String, Account> accounts = new HashMap<>();

        public void addAccount(Account account) {
            accounts.put(account.getAccountNumber(), account);
        }

        public List<Account> getAllAccounts() {
            return new ArrayList<>(accounts.values());
        }

        public List<Account> findAccountsWithBalanceAtLeast(double minimumBalance) {
            return accounts.values().stream()
                    .filter(account -> account.getBalance() >= minimumBalance)
                    .sorted((a, b) ->
                            Double.compare(b.getBalance(), a.getBalance()))
                    .toList();
        }

        public List<Account> findAccountsByCustomerName(String customerName) {
            return accounts.values().stream()
                    .filter(account ->
                            account.getOwner().getName().equalsIgnoreCase(customerName))
                    .toList();
        }

        public double getTotalCurrentBalance() {
            return accounts.values().stream()
                    .mapToDouble(Account::getBalance)
                    .sum();
        }

        public void transfer(Account from, Account to, double amount) {
            if (from == null || to == null) {
                throw new IllegalArgumentException("Both accounts are required.");
            }
            if (from == to) {
                throw new IllegalArgumentException(
                        "The accounts must be different.");
            }

            from.withdraw(amount, "Transfer to " + to.getAccountNumber());
            to.deposit(amount, "Transfer from " + from.getAccountNumber());
        }

        public List<Transaction> findWithdrawals(Account account) {
            return account.getTransactions().stream()
                    .filter(transaction ->
                            transaction.getType().equals("WITHDRAW"))
                    .toList();
        }
    }

    private static class StatementFileManager {

        public static void saveStatement(Account account, String fileName) {
            try {
                Path path = Path.of(fileName);
                Path parent = path.getParent();
                if (parent != null) {
                    Files.createDirectories(parent);
                }

                try (FileWriter writer = new FileWriter(fileName)) {
                    writer.write("SECUREBANK ACCOUNT STATEMENT\n");
                    writer.write("Account: " + account.getAccountNumber() + "\n");
                    writer.write("Owner: " + account.getOwner().getName() + "\n");
                    writer.write("Current Balance: $"
                            + String.format("%.2f", account.getBalance()) + "\n");
                    writer.write("------------------------------\n");

                    for (Transaction transaction : account.getTransactions()) {
                        writer.write(transaction + "\n");
                    }
                }

                System.out.println("Statement saved to " + fileName);
            } catch (IOException exception) {
                System.out.println("Could not save statement: "
                        + exception.getMessage());
            }
        }

        public static void printStatementFromFile(String fileName) {
            try (BufferedReader reader = new BufferedReader(
                    new FileReader(fileName))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println(line);
                }
            } catch (IOException exception) {
                System.out.println("Could not read statement: "
                        + exception.getMessage());
            }
        }
    }
}

