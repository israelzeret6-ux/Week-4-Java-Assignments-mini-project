import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Day1Katas {

    public static void main(String[] args) {
        System.out.println("=== KATA 1: FIZZBUZZ ===");
        runFizzBuzz();

        System.out.println("\n=== KATA 2: TOP 3 WORDS ===");
        runWordFrequencyCounter();

        System.out.println("\n=== KATA 3: TOP 5 ACCOUNT HOLDERS ===");
        runTopAccountHolders();

        System.out.println("\n=== STRETCH: DUPLICATE TRANSACTIONS ===");
        runDuplicateDetector();
    }

    // Kata 1: no explicit for-loop is used.
    private static void runFizzBuzz() {
        IntStream.rangeClosed(1, 100)
                .mapToObj(number -> {
                    if (number % 15 == 0) {
                        return "FizzBuzz";
                    }
                    if (number % 3 == 0) {
                        return "Fizz";
                    }
                    if (number % 5 == 0) {
                        return "Buzz";
                    }
                    return String.valueOf(number);
                })
                .forEach(System.out::println);
    }

    // Kata 2: count with a Map, then use a stream to print the top three.
    private static void runWordFrequencyCounter() {
        List<String> words = List.of(
                "transfer", "deposit", "payment", "transfer", "withdrawal",
                "deposit", "transfer", "fee", "payment", "transfer",
                "deposit", "payment", "transfer"
        );

        Map<String, Integer> frequency = new HashMap<>();
        words.forEach(word -> frequency.merge(word, 1, Integer::sum));

        frequency.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(3)
                .forEach(entry ->
                        System.out.println(entry.getKey() + ": " + entry.getValue()));
    }

    // Kata 3: filter, sort, limit, and map to holder names.
    private static void runTopAccountHolders() {
        List<Account> accounts = new ArrayList<>(List.of(
                new Account("ACC-1001", "Maya Patel", 9_250.00),
                new Account("ACC-1002", "Jordan Lee", 4_900.00),
                new Account("ACC-1003", "Alex Rivera", 15_700.00),
                new Account("ACC-1004", "Amara Okafor", 6_100.00),
                new Account("ACC-1005", "Noah Williams", 12_300.00),
                new Account("ACC-1006", "Sofia Chen", 8_450.00),
                new Account("ACC-1007", "Liam Smith", 5_500.00)
        ));

        List<String> topFiveNames = accounts.stream()
                .filter(account -> account.getBalance() > 5_000)
                .sorted(Comparator.comparingDouble(Account::getBalance).reversed())
                .limit(5)
                .map(Account::getHolderName)
                .collect(Collectors.toList());

        topFiveNames.forEach(System.out::println);
    }

    // Stretch: seen.add(id) returns false when the ID has already appeared.
    private static void runDuplicateDetector() {
        List<String> transactionIds = List.of(
                "TX-100", "TX-101", "TX-102", "TX-100",
                "TX-103", "TX-101", "TX-101", "TX-104"
        );

        Set<String> seen = new HashSet<>();
        Set<String> duplicates = new LinkedHashSet<>();

        transactionIds.forEach(id -> {
            if (!seen.add(id)) {
                duplicates.add(id);
            }
        });

        System.out.println("Duplicate IDs: " + duplicates);
    }

    private static class Account {
        private final String number;
        private final String holderName;
        private final double balance;

        Account(String number, String holderName, double balance) {
            this.number = number;
            this.holderName = holderName;
            this.balance = balance;
        }

        public String getNumber() {
            return number;
        }

        public String getHolderName() {
            return holderName;
        }

        public double getBalance() {
            return balance;
        }
    }
}

