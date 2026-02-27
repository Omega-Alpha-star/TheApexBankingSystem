package banking.system.bank;

public class CheckingAccount extends Account {

    private final int transactionLimit;
    private int transactionCount;

    public CheckingAccount(String accountNumber, String ownerName, int transactionLimit) {
        super(accountNumber, ownerName);
        this.transactionLimit = transactionLimit;
        this.transactionCount = 0;
    }

    public int getTransactionLimit() {
        return transactionLimit;
    }

    @Override
    public void applyMonthlyLogic() {

        transactionCount = 0;
        System.out.println("Transaction count reset for Checking Account.");
    }
}
