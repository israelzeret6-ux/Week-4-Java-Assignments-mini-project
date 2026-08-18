import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

public class Day2AdvancedKatas {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== KATA 1: SAFE DIVIDER ===");
        printDivision(10, 2);
        printDivision(10, 0);

        System.out.println("\n=== KATA 2: PARALLEL INTEREST ===");
        runParallelInterestCalculator();

        System.out.println("\n=== KATA 3: GENERIC CACHE ===");
        runGenericCache();

        System.out.println("\n=== STRETCH: TRANSACTION FILTER ===");
        runTransactionFilter();
    }

    public static Optional<Integer> safeDivide(int a, int b) {
        try {
            return Optional.of(a / b);
        } catch (ArithmeticException exception) {
            return Optional.empty();
        }
    }

    private static void printDivision(int a, int b) {
        Optional<Integer> result = safeDivide(a, b);
        if (result.isPresent()) {
            System.out.println(a + " / " + b + " = " + result.get());
        } else {
            System.out.println(a + " / " + b + " cannot be calculated.");
        }
    }

    private static void runParallelInterestCalculator() throws InterruptedException {
        List<Account> accounts = new ArrayList<>(List.of(
                new Account("ACC-2001", 1_000.00, 0.03),
                new Account("ACC-2002", 2_500.00, 0.04),
                new Account("ACC-2003", 5_000.00, 0.05),
                new Account("ACC-2004", 750.00, 0.02)
        ));

        ExecutorService pool = Executors.newFixedThreadPool(4);

        for (Account account : accounts) {
            pool.submit(account::applyMonthlyInterest);
        }

        pool.shutdown();
        boolean finished = pool.awaitTermination(30, TimeUnit.SECONDS);

        if (!finished) {
            pool.shutdownNow();
            System.out.println("The interest job did not finish in time.");
        }

        accounts.forEach(System.out::println);
    }

    private static void runGenericCache() {
        Cache<String, Account> accountCache = new Cache<>();
        Account account = new Account("ACC-3001", 4_200.00, 0.03);

        accountCache.put(account.getNumber(), account);

        System.out.println("Contains ACC-3001: "
                + accountCache.containsKey("ACC-3001"));
        System.out.println("Cached account: "
                + accountCache.get("ACC-3001"));
        System.out.println("Missing account: "
                + accountCache.get("ACC-9999"));
    }

    private static void runTransactionFilter() {
        List<Transaction> transactions = List.of(
                new Transaction("TX-1", "WITHDRAWAL", 1_500.00),
                new Transaction("TX-2", "DEPOSIT", 3_000.00),
                new Transaction("TX-3", "WITHDRAWAL", 700.00),
                new Transaction("TX-4", "WITHDRAWAL", 2_250.00)
        );

        Predicate<Transaction> big = transaction -> transaction.getAmount() > 1_000;
        Predicate<Transaction> isWithdrawal = transaction ->
                transaction.getType().equals("WITHDRAWAL");
        Predicate<Transaction> bigWithdrawal = big.and(isWithdrawal);

        transactions.stream()
                .filter(bigWithdrawal)
                .forEach(System.out::println);
    }

    private static class Account {
        private final String number;
        private double balance;
        private final double annualInterestRate;

        Account(String number, double balance, double annualInterestRate) {
            this.number = number;
            this.balance = balance;
            this.annualInterestRate = annualInterestRate;
        }

        public String getNumber() {
            return number;
        }

        public synchronized void applyMonthlyInterest() {
            double monthlyInterest = balance * annualInterestRate / 12;
            balance += monthlyInterest;
        }

        @Override
        public String toString() {
            return number + " | Balance after interest: $"
                    + String.format("%.2f", balance);
        }
    }

    private static class Transaction {
        private final String id;
        private final String type;
        private final double amount;

        Transaction(String id, String type, double amount) {
            this.id = id;
            this.type = type;
            this.amount = amount;
        }

        public String getType() {
            return type;
        }

        public double getAmount() {
            return amount;
        }

        @Override
        public String toString() {
            return id + " | " + type + " | $" + String.format("%.2f", amount);
        }
    }

    private static class Cache<K, V> {
        private final Map<K, V> store = new HashMap<>();

        public void put(K key, V value) {
            store.put(key, value);
        }

        public V get(K key) {
            return store.get(key);
        }

        public boolean containsKey(K key) {
            return store.containsKey(key);
        }
    }
}

