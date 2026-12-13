import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BankService {
    private final Map<String, Account> accounts = new HashMap<>();
    private int counter = 1001;

    public Account createAccount(String holderName, String accountType, int pin, double initialDeposit) {
        if (initialDeposit < 0) {
            throw new IllegalArgumentException("Initial deposit cannot be negative.");
        }
        String accNo = "CTS" + (counter++);
        Account account = new Account(accNo, holderName, accountType, pin, initialDeposit);
        accounts.put(accNo, account);
        return account;
    }

    public Account getAccount(String accNo) {
        Account acc = accounts.get(accNo);
        if (acc == null) {
            throw new IllegalArgumentException("Account not found: " + accNo);
        }
        return acc;
    }

    public void transfer(String fromAccNo, String toAccNo, int pin, double amount)
            throws InsufficientFundsException {
        if (fromAccNo.equals(toAccNo)) {
            throw new IllegalArgumentException("Cannot transfer to the same account.");
        }
        Account sender = getAccount(fromAccNo);
        Account receiver = getAccount(toAccNo);

        if (!sender.verifyPin(pin)) {
            throw new SecurityException("Invalid PIN for account " + fromAccNo);
        }

        // Consistent lock ordering prevents deadlocks during concurrent transfers
        Account firstLock = sender.getAccountNumber().compareTo(receiver.getAccountNumber()) < 0 ? sender : receiver;
        Account secondLock = firstLock == sender ? receiver : sender;

        synchronized (firstLock) {
            synchronized (secondLock) {
                sender.withdraw(amount);
                sender.recordTransferOut(amount, toAccNo);
                receiver.recordTransferIn(amount, fromAccNo);
            }
        }
    }

    public List<String> getStatement(String accNo) {
        return getAccount(accNo).getTransactions();
    }
}
