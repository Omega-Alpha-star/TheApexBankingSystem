package banking.system.main;

import banking.system.bank.Account;
import banking.system.exceptions.AccountNotFoundException;
import banking.system.exceptions.InsufficientFundsException;
import banking.system.services.BankManagementSystem;

import java.util.Collection;
import java.util.Scanner;

import static banking.system.services.BankManagementSystem.dao;
import static banking.system.services.BankManagementSystem.showHighValueCustomers;

public class BankAccount {

    static Scanner sc = new Scanner(System.in);

    public static void main (String[] args) throws InsufficientFundsException, AccountNotFoundException {

        dao.loadData(); // tell the program to load the existing files first!

        int choice;
        do {

            choice = menu();

            switch (choice) {

                case 1: // ADD
                    BankManagementSystem.addAccount ();
                    break;
                case 2: // DEPOSIT & WITHDRAW
                    BankManagementSystem.account_system();
                    break;
                case 3: // SEARCH
                    BankManagementSystem.searchAccount();
                    break;
                case 4: // DELETE
                    BankManagementSystem.deleteAccount();
                    break;
                case 5: // DISPLAY ALL
                    Collection<Account> all = dao.getAll();
                    if (all.isEmpty()) System.out.println("No, Bank Account found!.");
                    else BankManagementSystem.displayAllAccount(all);
                    break;
                case 6: // NIGHTLY AUDIT ->  this starts the "Nightly Audit" in a separate thread
                    new Thread(() -> dao.runAudit()).start();
                    System.out.println("Audit started in background. You can continue banking.");
                    break;
                case 7: // HIGH ACCOUNT BALANCE -> this calls a stream-based method to show high-value users
                    System.out.println("--- High Value Customers (Balance > R5000) ---");
                    showHighValueCustomers();
                    break;
                case 8:
                    System.out.println("Exiting...");
                    break;
                default: System.out.println ("Unknown Application!."); break;
            }

        } while (choice != 8);
    }

    static int menu () {

        String table = """
                ======== Table of contents ========
                    1. Add an account
                    2. Account System
                    3. Search for an account
                    4. delete an account
                    5. display all the account
                    6. Audit
                    7. High account
                    8. Exit
                ===================================
                """;
        System.out.println ("\n" + table);
        System.out.print ("Enter your choice: ");
        try {
            return sc.nextInt();
        } catch (NumberFormatException | NullPointerException e) {
            System.out.println ("Invalid data input! please try a digit number between 1 - 8 ");
            return 0;
        }
    }

}
