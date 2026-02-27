package banking.system.modelSystemDAO;

import banking.system.bank.Account;
import banking.system.bank.CheckingAccount;
import banking.system.bank.SavingsAccount;
import banking.system.exceptions.AccountNotFoundException;
import banking.system.exceptions.InsufficientFundsException;

import java.io.*;
import java.util.*;

public class AccountMapImpl implements AccountDAO{

    private final Map <String, Account> accounts;

    public AccountMapImpl() {
        this.accounts = new HashMap<>();
    }

    @Override
    public void save(Account account) {
        accounts.put(account.getAccountNumber(), account);
    }

    @Override
    public Optional<Account> findByAccountNumber(String accountNumber) {
        return Optional.ofNullable(accounts.get(accountNumber)); // Return the actual account
    }

    @Override
    public Collection<Account> getAll() {
        return accounts.values(); // Return the actual list
    }

    @Override
    public boolean delete(String accountNumber) throws AccountNotFoundException {

        if (accounts.containsKey(accountNumber)) {

            accounts.remove(accountNumber);

            return true;
        } else {

            throw new AccountNotFoundException("Account number: \"" + accountNumber + "\" is not found!");
        }
        //return false;
    }

    public synchronized void saveData() {
        try {
            Thread.sleep(3000); // Simulate slow disk

            try (BufferedWriter bw = new BufferedWriter(new FileWriter("bank_data.txt"))) {
                for (Account account : accounts.values()) {
                    StringBuilder line = new StringBuilder();

                    if (account instanceof SavingsAccount saving) {
                        line.append("SAVINGS,")
                                .append(saving.getAccountNumber()).append(",")
                                .append(saving.getOwnerName()).append(",")
                                .append(saving.getInterestRate()).append(",")
                                .append(saving.getBalance());
                    }
                    else if (account instanceof CheckingAccount cheque) {
                        line.append("CHECKING,")
                                .append(cheque.getAccountNumber()).append(",")
                                .append(cheque.getOwnerName()).append(",")
                                .append(cheque.getTransactionLimit()).append(",")
                                .append(cheque.getBalance());
                    }

                    bw.write(line.toString());
                    bw.newLine();
                }
                System.out.println("\n[System] Data save successful!");
            }
        } catch (IOException | InterruptedException ie) {
            System.out.println("Save error: " + ie.getMessage());
        }
    }

    public synchronized void runAudit() {
        try {
            System.out.println("[Audit] Starting background financial audit...");
            Thread.sleep(5000); // Simulate a heavy task

            // Using STREAMS to calculate the total
            double totalAssets = accounts.values().stream()
                    .mapToDouble(Account::getBalance)
                    .sum();

            System.out.printf("\n[AUDIT COMPLETE] Total Bank Assets: R%.2f%n", totalAssets);
        } catch (InterruptedException e) {
            System.out.println("Audit interrupted.");
        }
    }

    public void loadData() {
        File file = new File("bank_data.txt");
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 5) continue; // Skip corrupted lines

                String type = parts[0];
                String id = parts[1];
                String name = parts[2];

                if (type.contains("SAVINGS")) {

                    double rate = Double.parseDouble(parts[3]);
                    double balance = Double.parseDouble(parts[4]);

                    SavingsAccount sa = new SavingsAccount(id, name, rate);
                    sa.setBalance(balance);
                    accounts.put(id, sa);
                } else if (type.contains("CHECKING")) {

                    int limit = Integer.parseInt(parts[3]);
                    double balance = Double.parseDouble(parts[4]);

                    CheckingAccount ca = new CheckingAccount(id, name, limit);
                    ca.setBalance(balance);
                    accounts.put(id, ca);
                }
            }
            System.out.println("[System] Data loaded successfully! Total accounts: " + accounts.size());
        } catch (IOException | NumberFormatException e) {
            System.out.println("Load error (Check column order): " + e.getMessage());
        }
    }

    public void transfer(String fromAccount, String toAccount, double amount)
            throws AccountNotFoundException, IllegalArgumentException, InsufficientFundsException {

        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0.");
        }

        Account sender = accounts.get(fromAccount);
        Account receiver = accounts.get(toAccount);

        if (sender == null) {
            throw new AccountNotFoundException("Sender account not found!");
        }

        if (receiver == null) {
            throw new AccountNotFoundException("Receiver account not found!");
        }

        if (sender.getBalance() < amount) {
            throw new IllegalArgumentException("Insufficient balance.");
        }

        // Perform transfer
        sender.withdraw(amount);
        receiver.deposit(amount);

        System.out.println("Transfer successful!");
    }
}
