import java.util.*;

// Class containing constant information about the bank
final class BankInfo {
    public static final String BANK_NAME = "SmartBank";
    public static final double MIN_BALANCE = 500.0;
    public static final double DEFAULT_SAVINGS_RATE = 4.0;
    public static final double DEFAULT_CURRENT_OVERDRAFT = 25000.0;
}

// Custom exception class to handle insufficient balance scenarios
class InsufficientBalanceException extends Exception {
    public InsufficientBalanceException(String message) {
        super(message);
    }

}

// Class representing a single transaction record
class Transaction {
    private final String type;
    private final double amount;
    private final Date date;

    public Transaction(String type, double amount) {
        this.type = type;
        this.amount = amount;
        this.date = new Date();
    }

    @Override
    public String toString() {
        return date + " | " + type + ": ₹" + String.format("%.2f", amount);
    }
}

// Abstract class representing a general bank account
abstract class Account {
    private String accountNumber;
    private String holderName;
    protected double balance;
    protected ArrayList<Transaction> history;

    public Account(String accNo, String name, double balance) {
        this.accountNumber = accNo;
        this.holderName = name;
        this.balance = balance;
        this.history = new ArrayList<>();
        history.add(new Transaction("Account Created", balance));
    }

    public String getAccountNumber() { return accountNumber; }
    public String getHolderName() { return holderName; }
    public double getBalance() { return balance; }

    public void deposit(double amount) {
        if (amount <= 0) {
            System.out.println("Invalid deposit amount! Must be positive.");
            return;
        }
        balance += amount;
        history.add(new Transaction("Deposit", amount));
        System.out.println("₹" + String.format("%.2f", amount) + " deposited successfully!");
    }

    public void withdraw(double amount) throws InsufficientBalanceException {
        if (amount <= 0) throw new InsufficientBalanceException("Invalid withdrawal amount!");
        if (amount > balance) throw new InsufficientBalanceException("Insufficient balance!");
        if (balance - amount < BankInfo.MIN_BALANCE) {
            throw new InsufficientBalanceException("Withdrawal failed: Minimum balance (₹" + BankInfo.MIN_BALANCE + ") required.");
        }
        balance -= amount;
        history.add(new Transaction("Withdrawal", amount));
        System.out.println("₹" + String.format("%.2f", amount) + " withdrawn successfully!");
    }

    public void withdraw(double amount, String reason) throws InsufficientBalanceException {
        withdraw(amount);
        history.remove(history.size() - 1);
        history.add(new Transaction("Withdrawal (" + reason + ")", amount));
    }

    public void viewHistory() {
        System.out.println("\n--- Transaction History for " + accountNumber + " ---");
        if (history.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }
        for (Transaction t : history){
            System.out.println(t);
        }
        System.out.println("------------------------------------");
    }

    public abstract void display();
}

// Class representing a savings account with interest rate functionality
class SavingsAccount extends Account {
    private double interestRate;

    public SavingsAccount(String accNo, String name, double balance, double rate) {
        super(accNo, name, balance);
        this.interestRate = rate;
    }

    public void addInterest() {
        double interest = (super.getBalance() * interestRate / 100);
        deposit(interest);
    }

    @Override
    public void display() {
        System.out.println("\n" + BankInfo.BANK_NAME + " - Savings Account (ID: " + getAccountNumber() + ")");
        System.out.println("Holder Name: " + getHolderName());
        System.out.println("Current Balance: ₹" + String.format("%.2f", getBalance()));
        System.out.println("Interest Rate: " + interestRate + "%");
    }
}

// Class representing a current account with overdraft facility
class CurrentAccount extends Account {
    private double overdraftLimit;

    public CurrentAccount(String accNo, String name, double balance, double overdraftLimit) {
        super(accNo, name, balance);
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public void withdraw(double amount) throws InsufficientBalanceException {
        if (amount <= 0)
            throw new InsufficientBalanceException("Invalid withdrawal amount!");
        if (amount > getBalance() + overdraftLimit)
            throw new InsufficientBalanceException("Overdraft limit (₹" + overdraftLimit + ") exceeded!");
        balance -= amount;
        history.add(new Transaction("Withdrawal", amount));
        System.out.println("₹" + String.format("%.2f", amount) + " withdrawn successfully!");
    }

    @Override
    public void withdraw(double amount, String reason) throws InsufficientBalanceException {
        withdraw(amount);
        history.remove(history.size() - 1);
        history.add(new Transaction("Withdrawal (" + reason + ")", amount));
    }

    @Override
    public void display() {
        System.out.println("\n" + BankInfo.BANK_NAME + " - Current Account (ID: " + getAccountNumber() + ")");
        System.out.println("Holder Name: " + getHolderName());
        System.out.println("Current Balance: ₹" + String.format("%.2f", getBalance()));
        System.out.println("Overdraft Limit: ₹" + String.format("%.2f", overdraftLimit));
    }
}

// Class representing a card holder linked to an account and secured by a PIN
class CardHolder {
    private final String pin;
    private final Account account;

    public CardHolder(String pin, Account account) {
        this.pin = pin;
        this.account = account;
    }

    public boolean checkPin(String inputPin) {
        return this.pin.equals(inputPin);
    }

    public Account getAccount() {
        return account;
    }
}

// Interface defining basic ATM operations
interface ATMOperations {
    void createAccount();
    void depositMoney();
    void withdrawMoney();
    void transferMoney();
    void checkBalance();
    void viewTransactionHistory();
    void applyAnnualInterest();
}

// Class implementing the ATM operations such as deposit, withdraw, and fund transfer
class ATMFunctions implements ATMOperations {
    private ArrayList<CardHolder> cardHolders;
    private Scanner sc;

    public ATMFunctions(Scanner sc) {
        this.cardHolders = new ArrayList<>();
        this.sc = sc;
        seedData();
    }

    private CardHolder findCardHolder(String accNo) {
        for (CardHolder ch : cardHolders) {
            if (ch.getAccount().getAccountNumber().equals(accNo)) {
                return ch;
            }
        }
        return null;
    }

    private void seedData() {
        Account sAcc = new SavingsAccount("1001", "Samarth", 15000.0, BankInfo.DEFAULT_SAVINGS_RATE);
        cardHolders.add(new CardHolder("1234", sAcc));

        Account cAcc = new CurrentAccount("2002", "Nikhil", 5000.0, BankInfo.DEFAULT_CURRENT_OVERDRAFT);
        cardHolders.add(new CardHolder("1234", cAcc));

        System.out.println("SYSTEM: Seed data loaded (Acc 1001 & 2002, PIN: 1234)");
    }

    private Account getAuthenticatedAccount() {
        System.out.print("Enter Account Number: ");
        String accNo = sc.next();
        System.out.print("Enter PIN: ");
        String pin = sc.next();
        CardHolder holder = findCardHolder(accNo);
        if (holder == null) {
            System.out.println("Account not found!");
            return null;
        }
        if (!holder.checkPin(pin)) {
            System.out.println("Authentication failed: Invalid PIN.");
            return null;
        }
        System.out.println("Authentication successful!");
        return holder.getAccount();
    }

    public void createAccount() {
        System.out.print("Enter NEW Account Number: ");
        String accNo = sc.next();
        if (findCardHolder(accNo) != null) {
            System.out.println("Account number already exists.");
            return;
        }
        System.out.print("Enter Holder Name: ");
        sc.nextLine();
        String name = sc.nextLine();
        double bal = 0.0;
        while (bal < BankInfo.MIN_BALANCE) {
            System.out.print("Enter Initial Deposit (min ₹" + BankInfo.MIN_BALANCE + "): ");
            if (sc.hasNextDouble()) {
                bal = sc.nextDouble();
            } else {
                System.out.println("Invalid input for deposit amount. Please enter a number.");
                sc.next();
            }
        }
        System.out.println("Select Account Type: 1. Savings 2. Current");
        int type = 0;
        if (sc.hasNextInt()) {
            type = sc.nextInt();
        } else {
            System.out.println("Invalid input for account type. Account creation cancelled.");
            sc.next();
            return;
        }
        System.out.print("Set a 4-digit PIN: ");
        String pin = sc.next();
        Account newAcc;
        if (type == 1)
            newAcc = new SavingsAccount(accNo, name, bal, BankInfo.DEFAULT_SAVINGS_RATE);
        else if (type == 2)
            newAcc = new CurrentAccount(accNo, name, bal, BankInfo.DEFAULT_CURRENT_OVERDRAFT);
        else {
            System.out.println("Invalid account type selected. Account creation cancelled.");
            return;
        }
        cardHolders.add(new CardHolder(pin, newAcc));
        System.out.println("New Account created successfully!");
    }

    public void depositMoney() {
        Account acc = getAuthenticatedAccount();
        if (acc != null) {
            System.out.print("Enter amount to deposit: ");
            double amt = 0;
            if (sc.hasNextDouble()) {
                amt = sc.nextDouble();
                acc.deposit(amt);
            } else {
                System.out.println("Invalid amount entered.");
                sc.next();
            }
        }
    }

    public void withdrawMoney() {
        Account acc = getAuthenticatedAccount();
        if (acc != null) {
            System.out.print("Enter amount to withdraw: ");
            double amt = 0;
            if (sc.hasNextDouble()) {
                amt = sc.nextDouble();
                try {
                    acc.withdraw(amt);
                } catch (InsufficientBalanceException e) {
                    System.out.println(" " + e.getMessage());
                }
            } else {
                System.out.println("Invalid amount entered.");
                sc.next();
            }
        }
    }

    public void transferMoney() {
        System.out.println("\n--- Initiate Funds Transfer ---");
        System.out.println("SOURCE Account Authentication:");
        Account sourceAcc = getAuthenticatedAccount();
        if (sourceAcc == null) return;
        System.out.print("Enter DESTINATION Account Number: ");
        String destAccNo = sc.next();
        CardHolder destHolder = findCardHolder(destAccNo);
        if (destHolder == null) {
            System.out.println("Destination account not found!");
            return;
        }
        Account destAcc = destHolder.getAccount();
        if (sourceAcc.getAccountNumber().equals(destAccNo)) {
            System.out.println("Cannot transfer funds to the same account.");
            return;
        }
        System.out.print("Enter amount to transfer: ");
        double amt = 0;
        if (sc.hasNextDouble()) {
            amt = sc.nextDouble();
        } else {
            System.out.println("Invalid amount entered. Transfer cancelled.");
            sc.next();
            return;
        }
        try {
            sourceAcc.withdraw(amt, "Transfer Out to " + destAccNo);
            destAcc.deposit(amt);
            System.out.println("Transfer successful! ₹" + String.format("%.2f", amt) +
                    " sent from " + sourceAcc.getAccountNumber() +
                    " to " + destAcc.getAccountNumber());
        } catch (InsufficientBalanceException e) {
            System.out.println("Transfer failed: " + e.getMessage());
        }
    }

    public void checkBalance() {
        Account acc = getAuthenticatedAccount();
        if (acc != null) acc.display();
    }

    public void viewTransactionHistory() {
        Account acc = getAuthenticatedAccount();
        if (acc != null) acc.viewHistory();
    }

    public void applyAnnualInterest() {
        System.out.println("\n--- Annual Interest Application ---");
        int count = 0;
        for (CardHolder holder : cardHolders) {
            Account acc = holder.getAccount();
            if (acc instanceof SavingsAccount) {
                ((SavingsAccount) acc).addInterest();
                System.out.println("Interest credited to Account: " + acc.getAccountNumber());
                count++;
            }
        }
        if (count == 0)
            System.out.println("No Savings Accounts found.");
        else
            System.out.println("Summary: Interest applied to " + count + " Savings Account(s).");
    }
}

// Main class that contains the ATM system entry point
public class bank {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ATMFunctions atm = new ATMFunctions(sc);
        int choice = 0;
        try {
            do {
                System.out.println("\n====== " + BankInfo.BANK_NAME + " ATM MENU ======");
                System.out.println("1. Create New Account");
                System.out.println("2. Check Balance");
                System.out.println("3. Deposit Money");
                System.out.println("4. Withdraw Money");
                System.out.println("5. Transfer Funds");
                System.out.println("6. View Transaction History");
                System.out.println("7. Apply Annual Interest");
                System.out.println("8. Exit");
                System.out.print("Enter your choice: ");
                if (sc.hasNextInt()) {
                    choice = sc.nextInt();
                } else {
                    System.out.println("Invalid input! Please enter a number.");
                    sc.next();
                    continue;
                }
                switch (choice) {
                    case 1 -> atm.createAccount();
                    case 2 -> atm.checkBalance();
                    case 3 -> atm.depositMoney();
                    case 4 -> atm.withdrawMoney();
                    case 5 -> atm.transferMoney();
                    case 6 -> atm.viewTransactionHistory();
                    case 7 -> atm.applyAnnualInterest();
                    case 8 -> System.out.println("Thank you for using " + BankInfo.BANK_NAME + " ATM!");
                    default -> System.out.println("Invalid choice! Please try again.");
                }
            } while (choice != 8);
        } finally {
            sc.close();
        }
    }
}
