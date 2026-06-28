import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

// ================= EXCEPTIONS =================
class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException(String message) { super(message); }
}

// ================= TRANSACTION =================
class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;

    private String description;
    private double amount;
    private double balanceAfter;
    private LocalDateTime timestamp;

    public Transaction(String description, double amount, double balanceAfter) {
        this.description = description;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.timestamp = LocalDateTime.now();
    }

    public String toString() {
        return "[" + timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                + "] " + description + " " + amount
                + " | Balance: " + balanceAfter;
    }
}

// ================= ACCOUNT =================
abstract class Account implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String accountNumber;
    protected String holderName;
    protected double balance;
    protected String pin;
    protected boolean isActive = true;
    protected List<Transaction> transactions = new ArrayList<>();

    public Account(String holderName, String pin, double deposit) {
        this.accountNumber = "ACC" + System.currentTimeMillis() % 100000;
        this.holderName = holderName;
        this.pin = pin;
        this.balance = deposit;

        transactions.add(new Transaction("Initial Deposit", deposit, balance));
    }

    public String getAccountNumber() { return accountNumber; }
    public String getHolderName() { return holderName; }
    public double getBalance() { return balance; }

    public boolean verifyPin(String p) {
        return pin != null && pin.equals(p);
    }

    public List<Transaction> getTransactions() { return transactions; }

    public void deposit(double amt) {
        if (amt <= 0) throw new IllegalArgumentException("Invalid amount");

        balance += amt;
        transactions.add(new Transaction("Deposit", amt, balance));
    }

    public void withdraw(double amt) {
        if (amt <= 0) throw new IllegalArgumentException("Invalid amount");
        if (amt > balance) throw new InsufficientFundsException("Not enough balance");

        balance -= amt;
        transactions.add(new Transaction("Withdraw", -amt, balance));
    }

    public abstract String getAccountType();
}

// ================= SAVINGS =================
class SavingsAccount extends Account {
    public SavingsAccount(String n, String p, double d) {
        super(n, p, d);
    }
    public String getAccountType() { return "Savings"; }
}

// ================= CHECKING =================
class CheckingAccount extends Account {
    public CheckingAccount(String n, String p, double d) {
        super(n, p, d);
    }
    public String getAccountType() { return "Checking"; }
}

// ================= STORAGE =================
class StorageManager {
    private static final String FILE = "bank.ser";

    public Map<String, Account> load() {
        File f = new File(FILE);
        if (!f.exists()) return new HashMap<>();

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE))) {
            return (Map<String, Account>) ois.readObject();
        } catch (Exception e) {
            return new HashMap<>();
        }
    }

    public void save(Map<String, Account> data) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE))) {
            oos.writeObject(data);
        } catch (Exception e) {
            System.out.println("Save failed: " + e.getMessage());
        }
    }
}

// ================= BANK SYSTEM =================
public class BankSystem {

    private Map<String, Account> accounts;
    private Scanner sc = new Scanner(System.in);
    private StorageManager storage = new StorageManager();
    private Account current;

    public BankSystem() {
        accounts = storage.load();
    }

    public void start() {
        while (true) {
            if (current == null) loginMenu();
            else userMenu();
        }
    }

    void loginMenu() {
        System.out.println("\n1.Login 2.Create 3.Exit");
        int ch = readInt();

        if (ch == 1) login();
        else if (ch == 2) create();
        else System.exit(0);
    }

    void login() {
        System.out.print("Acc No: ");
        String acc = sc.nextLine();

        System.out.print("PIN: ");
        String pin = sc.nextLine();

        Account a = accounts.get(acc);

        if (a != null && a.verifyPin(pin)) {
            current = a;
            System.out.println("Logged in!");
        } else {
            System.out.println("Invalid login");
        }
    }

    void create() {
        System.out.print("Name: ");
        String n = sc.nextLine();

        System.out.print("PIN: ");
        String p = sc.nextLine();

        System.out.print("Deposit: ");
        double d = readDouble();

        Account a = new SavingsAccount(n, p, d);

        accounts.put(a.getAccountNumber(), a);
        storage.save(accounts);

        System.out.println("Created: " + a.getAccountNumber());
    }

    void userMenu() {
        System.out.println("\n1.Deposit 2.Withdraw 3.Balance 4.History 5.Logout");
        int ch = readInt();

        if (ch == 1) {
            System.out.print("Amt: ");
            current.deposit(readDouble());
        } 
        else if (ch == 2) {
            System.out.print("Amt: ");
            current.withdraw(readDouble());
        } 
        else if (ch == 3) {
            System.out.println("Balance: " + current.getBalance());
        } 
        else if (ch == 4) {
            for (Transaction t : current.getTransactions())
                System.out.println(t);
        } 
        else {
            storage.save(accounts);
            current = null;
        }
    }

    private int readInt() {
        try {
            return Integer.parseInt(sc.nextLine());
        } catch (Exception e) {
            return 0;
        }
    }

    private double readDouble() {
        try {
            return Double.parseDouble(sc.nextLine());
        } catch (Exception e) {
            return 0;
        }
    }

    public static void main(String[] args) {
        new BankSystem().start();
    }
}