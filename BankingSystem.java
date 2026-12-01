import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.Scanner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class BankingSystem {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            BankAccount account = createAccount(scanner);
            System.out.print("Enter PIN: ");
            if (!account.verifyPin(scanner.nextLine())) {
                System.out.println("Incorrect PIN.");
                return;
            }
            int choice;
            do {
                printMenu();
                choice = readChoice(scanner);
                switch (choice) {
                    case 1 -> displayAccountDetails(account);
                    case 2 -> handleDeposit(account, scanner);
                    case 3 -> handleWithdrawal(account, scanner);
                    case 4 -> System.out.println("Thank you for banking!");
                    default -> System.out.println("Invalid choice.");
                }
            } while (choice != 4);
        }
    }

    private static BankAccount createAccount(Scanner scanner) {
        System.out.print("Account name: ");
        String name = scanner.nextLine();
        System.out.print("Set PIN: ");
        String pin = scanner.nextLine();
        BigDecimal openingBalance = readAmount(scanner, "Opening balance: ");
        return new BankAccount(name, pin, openingBalance);
    }

    private static void printMenu() {
        System.out.println("\n===== BANKING SYSTEM =====");
        System.out.println("1. Display Account");
        System.out.println("2. Deposit");
        System.out.println("3. Withdraw");
        System.out.println("4. Exit");
        System.out.print("Enter choice: ");
    }

    private static void displayAccountDetails(BankAccount account) {
        System.out.println("Account Name: " + account.getAccountName());
        System.out.println("Balance: " + account.getBalance());
    }

    private static void handleDeposit(BankAccount account, Scanner scanner) {
        BigDecimal amount = readAmount(scanner, "Enter amount: ");
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Amount must be greater than zero.");
            return;
        }
        account.deposit(amount);
        System.out.println("Deposit successful!");
        System.out.println("New Balance: " + account.getBalance());
    }

    private static void handleWithdrawal(BankAccount account, Scanner scanner) {
        BigDecimal amount = readAmount(scanner, "Enter amount: ");
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Amount must be greater than zero.");
            return;
        }
        try {
            account.withdraw(amount);
            System.out.println("Withdrawal successful!");
            System.out.println("New Balance: " + account.getBalance());
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private static int readChoice(Scanner scanner) {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static BigDecimal readAmount(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return new BigDecimal(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}

class BankAccount {
    private final String accountName;
    private final String pin;
    private BigDecimal balance;

    public BankAccount(String accountName, String pin, BigDecimal balance) {
        this.accountName = accountName;
        this.pin = pin;
        this.balance = balance;
    }

    public String getAccountName() {
        return accountName;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public boolean verifyPin(String enteredPin) {
        return pin.equals(enteredPin);
    }

    public void deposit(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        balance = balance.add(amount);
    }

    public void withdraw(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (amount.compareTo(balance) > 0) {
            throw new IllegalArgumentException("Insufficient balance.");
        }
        balance = balance.subtract(amount);
    }
}

class BankAccountTest {
    private BankAccount account;

    @BeforeEach
    void setUp() {
        account = new BankAccount("John", "1234", new BigDecimal("1000"));
    }

    @Test
    void depositIncreasesBalance() {
        account.deposit(new BigDecimal("250"));
        assertEquals(0, new BigDecimal("1250").compareTo(account.getBalance()));
    }

    @Test
    void depositRejectsNegativeAndZero() {
        assertThrows(IllegalArgumentException.class, () -> account.deposit(new BigDecimal("-500")));
        assertThrows(IllegalArgumentException.class, () -> account.deposit(BigDecimal.ZERO));
    }

    @Test
    void withdrawRejectsNegativeAndZero() {
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(new BigDecimal("-500")));
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(BigDecimal.ZERO));
    }

    @Test
    void withdrawExactBalanceLeavesZero() {
        account.withdraw(new BigDecimal("1000"));
        assertEquals(0, BigDecimal.ZERO.compareTo(account.getBalance()));
    }

    @Test
    void overdraftIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(new BigDecimal("1000.01")));
        assertEquals(0, new BigDecimal("1000").compareTo(account.getBalance()));
    }

    @Test
    void decimalsAreExact() {
        account.deposit(new BigDecimal("0.1"));
        account.deposit(new BigDecimal("0.2"));
        assertEquals(0, new BigDecimal("1000.3").compareTo(account.getBalance()));
    }

    @Test
    void pinVerification() {
        assertTrue(account.verifyPin("1234"));
        assertFalse(account.verifyPin("0000"));
    }
}