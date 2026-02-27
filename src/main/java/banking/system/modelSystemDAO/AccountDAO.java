package banking.system.modelSystemDAO;

import banking.system.bank.Account;
import banking.system.exceptions.AccountNotFoundException;

import java.util.Collection;
import java.util.Optional;

public interface AccountDAO {
    void save (Account account);
    Optional<Account> findByAccountNumber (String accountNumber);
    Collection <Account> getAll();
    boolean delete (String accountNumber) throws AccountNotFoundException;
}
