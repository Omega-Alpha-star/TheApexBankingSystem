package banking.system.services;

import banking.system.bank.Account;
import banking.system.bank.CheckingAccount;
import banking.system.bank.SavingsAccount;
import banking.system.exceptions.AccountNotFoundException;
import banking.system.exceptions.InsufficientFundsException;
import banking.system.modelSystemDAO.AccountMapImpl;

import java.util.*;

public class BankManagementSystem {

    static Scanner sc = new Scanner(System.in);
    public static AccountMapImpl dao = new AccountMapImpl();

    public static void addAccount () {

        System.out.print ("Account Number: "); String accountNumber = sc.nextLine();
        System.out.print ("Owner Name: "); String name = sc.nextLine();

        System.out.print ("1. Savings account, 2. cheque account\nYour choice: ");
        try {

            int choice = sc.nextInt();
            sc.nextLine();

            if ( choice >= 1 && choice <= 2) {

                switch (choice) {

                    case 1:
                        System.out.print("Interest Rate: ");
                        double rate = sc.nextDouble();
                        sc.nextLine();

                        SavingsAccount savingAcc = new SavingsAccount(accountNumber, name, rate);
                        dao.save(savingAcc);
                        saveToFile ();
                        break;
                    case 2:
                        System.out.print("Transaction Limit: ");
                        int limit = sc.nextInt();
                        sc.nextLine();

                        CheckingAccount chequeAcc = new CheckingAccount(accountNumber, name, limit);
                        dao.save(chequeAcc);
                        saveToFile ();
                        break;
                }

            } else System.out.println("Invalid choice.");

        } catch (NumberFormatException | NullPointerException io) {
            System.out.println ("Unknown application!");
        }
    }

    public static void saveToFile () { //this methode helps save data to file automatically after confirmation.

        System.out.println ("1. Save data, 2. Cancel");
        int choice = sc.nextInt();
        sc.nextLine();

        switch (choice) {
            case 1:
                Thread dataSave = new Thread(
                        () -> {
                            dao.saveData();
                        }
                );
                dataSave.start();
                System.out.println ("You can keep working while we are saving you data!.");
                break;
            case 2:
                System.out.println("Data will not be saved!");
                break;

            default: System.out.println("Unknown data input!"); break;
        }
    }

    public static void showHighValueCustomers() {
        Collection<Account> allAccounts = dao.getAll();

        allAccounts.stream()
                .filter(account -> account.getBalance() > 5000) // Filter: Who is rich?
                .sorted(Comparator.comparingDouble(Account::getBalance).reversed()) // Sort: Richest first
                .forEach(account -> {
                    System.out.printf("VIP: %-15s | Balance: R%.2f%n",
                            account.getOwnerName(), account.getBalance());
                });
    }

    public static void searchAccount () {
        System.out.print ("Enter Account Number: ");
        String accountNumber = sc.nextLine();
        dao.findByAccountNumber(accountNumber).ifPresentOrElse(
                account -> displayAllAccount(Collections.singletonList(account)),
                () -> System.out.println("Account Number \"" + accountNumber + "\" Not found")
        );
    }

    public static void account_system () throws InsufficientFundsException{

        System.out.print ("Enter account number: ");
        String accountNumber = sc.nextLine();

        Optional<Account> accountOtp = dao.findByAccountNumber(accountNumber);

        if (accountOtp.isPresent()) {

            System.out.print ("1. withdrawal\n2. Deposit\n3. Send Money\n4. Cancel\nYour choice: ");
            int choice = Integer.parseInt(sc.nextLine());

            Account account = accountOtp.get();;
            switch (choice) {

                case 1:
                    //account = accountOtp.get();
                    System.out.print("Enter withdraw amount: ");

                    try {
                        double amount = Double.parseDouble(sc.nextLine());
                        account.withdraw(amount);
                        System.out.println("Withdrawal successfully\nNew Balance: " + account.getBalance());
                        saveToFile();
                    } catch (InsufficientFundsException ie) {
                        System.out.println (ie.getMessage());
                    } catch (NumberFormatException e) {
                        System.out.println ("Invalid amount entered.");
                    }
                    break;
                case 2:
                    //account = accountOtp.get();
                    System.out.print("Enter deposit amount: ");

                    try {
                        double amount = Double.parseDouble(sc.nextLine());
                        account.deposit(amount);
                        System.out.println("Deposit successfully\nNew Balance: " + account.getBalance());
                        saveToFile();
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                    break;
                case 3:

                    System.out.print("Enter Receiver Account Number: ");
                    String receiverId = sc.nextLine();

                    // Prevent sending to yourself
                    if (receiverId.equals(account.getAccountNumber())) {
                        System.out.println("You cannot send money to the same account.");
                        break;
                    }

                    Optional<Account> receiverOpt = dao.findByAccountNumber(receiverId);

                    if (receiverOpt.isEmpty()) {
                        System.out.println("Receiver account not found!");
                        break;
                    }

                    Account receiver = receiverOpt.get();

                    System.out.print("Enter Amount to Send: ");

                    try {
                        double amount = Double.parseDouble(sc.nextLine());

                        if (amount <= 0) {
                            System.out.println("Invalid amount.");
                            break;
                        }

                        // Withdraw (this already checks insufficient funds)
                        account.withdraw(amount);

                        // Deposit into receiver
                        receiver.deposit(amount);

                        dao.saveData();   // Save changes

                        System.out.println("Money sent successfully!");
                        System.out.println("New Balance: " + account.getBalance());

                        saveToFile();

                    } catch (InsufficientFundsException e) {
                        System.out.println(e.getMessage());
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid amount entered.");
                    }

                    break;
                case 4: System.out.println("Program canceled!...");break;
                default: System.out.println("Invalid Input!");break;
            }
        } else System.out.println ("Account Number \"" + accountNumber + "\" Not found");

    }

    public static void deleteAccount () throws AccountNotFoundException {

        System.out.print("Enter Account Number to delete: ");
        String accountNumber = sc.nextLine();

        if (dao.delete(accountNumber)) {
            System.out.println("Account \"" + accountNumber + "\" deleted successfully.");
            saveToFile();
        } else {
            System.out.println ("Account Number \"" + accountNumber + "\" Not found!.");
        }
    }

    public static void displayAllAccount (Collection<Account> list) {

        System.out.printf("%-15s %-15s %-15s%n", "Name", "Account Number", "Balance");
        list.forEach(account -> System.out.printf("%-15s %-15s R%-15.2f%n",
                account.getOwnerName(), account.getAccountNumber(), account.getBalance()));
    }

}
