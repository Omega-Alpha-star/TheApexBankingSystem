package banking.system.bank;

import banking.system.exceptions.AccountNotFoundException;
import banking.system.exceptions.InsufficientFundsException;

public abstract class Account {

    private final String accountNumber;
    private final String ownerName;
    private double balance;

    public Account(String accountNumber, String ownerName) {
        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
        this.balance = 0.0;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public abstract void applyMonthlyLogic();

    public void withdraw(double amount) throws InsufficientFundsException {

        if (amount > balance) {
            throw new InsufficientFundsException("Not enough money in account " + accountNumber);
        }

        balance = balance - amount;
    }

    public void deposit (double amount) {
        balance = balance + amount;
    }
}
