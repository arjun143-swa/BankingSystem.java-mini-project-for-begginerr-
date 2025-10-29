import java.io.*;
import java.util.*;

// Custom Exception
class InsufficientFundsException extends Exception {
    public InsufficientFundsException(String message) {
        super(message);
    }
}

// Base Class
class Account implements Serializable {
    protected String accountNumber;
    protected String name;
    protected double balance;

    public Account(String accountNumber, String name, double balance) {
        this.accountNumber = accountNumber;
        this.name = name;
        this.balance = balance;
    }

    public void deposit(double amount) {
        balance += amount;
        System.out.println("Deposited ₹" + amount + " successfully.");
    }

    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount > balance) {
            throw new InsufficientFundsException("Insufficient balance!");
        }
        balance -= amount;
        System.out.println("Withdrew ₹" + amount + " successfully.");
    }

    public void display() {
        System.out.println("\nAccount Number: " + accountNumber);
        System.out.println("Name: " + name);
        System.out.println("Balance: ₹" + balance);
    }

    public String getAccountNumber() {
        return accountNumber;
    }
}

// Derived Classes
class SavingsAccount extends Account {
    private double interestRate;

    public SavingsAccount(String accountNumber, String name, double balance, double interestRate) {
        super(accountNumber, name, balance);
        this.interestRate = interestRate;
    }

    public void addInterest() {
        double interest = balance * interestRate / 100;
        balance += interest;
        System.out.println("Interest added: ₹" + interest);
    }
}

class CurrentAccount extends Account {
    private double overdraftLimit;

    public CurrentAccount(String accountNumber, String name, double balance, double overdraftLimit) {
        super(accountNumber, name, balance);
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount > balance + overdraftLimit) {
            throw new InsufficientFundsException("Overdraft limit exceeded!");
        }
        balance -= amount;
        System.out.println("Withdrew ₹" + amount + " successfully (including overdraft).");
    }
}

// Main Class
public class BankingSystem {
    private static final String FILE_NAME = "accounts.txt";
    private static ArrayList<Account> accounts = new ArrayList<>();

    public static void main(String[] args) {
        loadAccounts();
        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n🏦 BANKING SYSTEM MENU 🏦");
            System.out.println("1. Create Account");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Check Balance");
            System.out.println("5. Save & Exit");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1 -> createAccount(sc);
                case 2 -> depositMoney(sc);
                case 3 -> withdrawMoney(sc);
                case 4 -> checkBalance(sc);
                case 5 -> {
                    saveAccounts();
                    System.out.println("Accounts saved. Exiting...");
                }
                default -> System.out.println("Invalid choice! Try again.");
            }
        } while (choice != 5);
    }

    private static void createAccount(Scanner sc) {
        System.out.print("Enter Account Number: ");
        String accNo = sc.next();
        System.out.print("Enter Name: ");
        String name = sc.next();
        System.out.print("Enter Initial Deposit: ");
        double balance = sc.nextDouble();

        System.out.println("Select Account Type: 1. Savings  2. Current");
        int type = sc.nextInt();
        Account acc;

        if (type == 1) {
            System.out.print("Enter Interest Rate: ");
            double rate = sc.nextDouble();
            acc = new SavingsAccount(accNo, name, balance, rate);
        } else {
            System.out.print("Enter Overdraft Limit: ");
            double limit = sc.nextDouble();
            acc = new CurrentAccount(accNo, name, balance, limit);
        }

        accounts.add(acc);
        System.out.println("Account created successfully!");
    }

    private static Account findAccount(String accNo) {
        for (Account acc : accounts) {
            if (acc.getAccountNumber().equals(accNo)) {
                return acc;
            }
        }
        return null;
    }

    private static void depositMoney(Scanner sc) {
        System.out.print("Enter Account Number: ");
        String accNo = sc.next();
        Account acc = findAccount(accNo);
        if (acc != null) {
            System.out.print("Enter amount to deposit: ");
            double amount = sc.nextDouble();
            acc.deposit(amount);
        } else {
            System.out.println("Account not found!");
        }
    }

    private static void withdrawMoney(Scanner sc) {
        System.out.print("Enter Account Number: ");
        String accNo = sc.next();
        Account acc = findAccount(accNo);
        if (acc != null) {
            System.out.print("Enter amount to withdraw: ");
            double amount = sc.nextDouble();
            try {
                acc.withdraw(amount);
            } catch (InsufficientFundsException e) {
                System.out.println(e.getMessage());
            }
        } else {
            System.out.println("Account not found!");
        }
    }

    private static void checkBalance(Scanner sc) {
        System.out.print("Enter Account Number: ");
        String accNo = sc.next();
        Account acc = findAccount(accNo);
        if (acc != null) {
            acc.display();
        } else {
            System.out.println("Account not found!");
        }
    }

    private static void saveAccounts() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            out.writeObject(accounts);
        } catch (IOException e) {
            System.out.println("Error saving accounts: " + e.getMessage());
        }
    }

    private static void loadAccounts() {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            accounts = (ArrayList<Account>) in.readObject();
            System.out.println("Accounts loaded successfully.");
        } catch (FileNotFoundException e) {
            System.out.println("No existing data found. Starting fresh.");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading accounts: " + e.getMessage());
        }
    }
}
