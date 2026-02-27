package banking.system.bank;

public class SavingsAccount extends Account{

    private final double interestRate;

    public SavingsAccount(String accountNumber, String ownerName, double interestRate) {
        super(accountNumber, ownerName);
        this.interestRate = interestRate;
    }

    public double getInterestRate() {
        return interestRate;
    }

    @Override
    public void applyMonthlyLogic() {

        double interest = getBalance() * (interestRate / 100.0);

        setBalance(getBalance() + interest);

        System.out.println("Interest applied to Savings Account successful!.");

    }
}
