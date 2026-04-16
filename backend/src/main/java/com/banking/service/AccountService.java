package com.banking.service;

import com.banking.dao.AccountDao;
import com.banking.dao.TransactionDao;
import com.banking.model.Account;
import com.banking.model.Transaction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class AccountService {

    private final AccountDao accountDao;
    private final TransactionDao transactionDao;

    public AccountService(AccountDao accountDao, TransactionDao transactionDao) {
        this.accountDao = accountDao;
        this.transactionDao = transactionDao;
    }

    // ── Get account by userId ──────────────────────────────────
    public Optional<Account> getAccountByUserId(int userId) {
        return accountDao.findByUserId(userId);
    }

    // ── Deposit ────────────────────────────────────────────────
    @Transactional
    public Transaction deposit(int userId, BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new RuntimeException("Amount must be positive");

        Account account = accountDao.findByUserId(userId)
            .orElseThrow(() -> new RuntimeException("Account not found"));

        BigDecimal newBalance = account.getBalance().add(amount);
        accountDao.updateBalance(account.getAccountId(), newBalance);

        Transaction tx = new Transaction();
        tx.setAccountId(account.getAccountId());
        tx.setTransactionType("DEPOSIT");
        tx.setAmount(amount);
        tx.setBalanceAfter(newBalance);
        tx.setDescription(description != null ? description : "Deposit");
        transactionDao.save(tx);

        return tx;
    }

    // ── Withdraw ───────────────────────────────────────────────
    @Transactional
    public Transaction withdraw(int userId, BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new RuntimeException("Amount must be positive");

        Account account = accountDao.findByUserId(userId)
            .orElseThrow(() -> new RuntimeException("Account not found"));

        if (account.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient funds");
        }

        BigDecimal newBalance = account.getBalance().subtract(amount);
        accountDao.updateBalance(account.getAccountId(), newBalance);

        Transaction tx = new Transaction();
        tx.setAccountId(account.getAccountId());
        tx.setTransactionType("WITHDRAWAL");
        tx.setAmount(amount);
        tx.setBalanceAfter(newBalance);
        tx.setDescription(description != null ? description : "Withdrawal");
        transactionDao.save(tx);

        return tx;
    }

    // ── Transfer ───────────────────────────────────────────────
    @Transactional
    public Transaction transfer(int fromUserId, String toAccountNumber, BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new RuntimeException("Amount must be positive");

        Account fromAccount = accountDao.findByUserId(fromUserId)
            .orElseThrow(() -> new RuntimeException("Sender account not found"));

        Account toAccount = accountDao.findByAccountNumber(toAccountNumber)
            .orElseThrow(() -> new RuntimeException("Recipient account not found"));

        if (fromAccount.getAccountId() == toAccount.getAccountId()) {
            throw new RuntimeException("Cannot transfer to same account");
        }
        if (fromAccount.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient funds");
        }

        // Debit sender
        BigDecimal senderNewBalance = fromAccount.getBalance().subtract(amount);
        accountDao.updateBalance(fromAccount.getAccountId(), senderNewBalance);

        Transaction outTx = new Transaction();
        outTx.setAccountId(fromAccount.getAccountId());
        outTx.setTransactionType("TRANSFER_OUT");
        outTx.setAmount(amount);
        outTx.setBalanceAfter(senderNewBalance);
        outTx.setDescription("Transfer to " + toAccountNumber + (description != null ? ": " + description : ""));
        int outId = transactionDao.save(outTx);

        // Credit recipient
        BigDecimal recipientNewBalance = toAccount.getBalance().add(amount);
        accountDao.updateBalance(toAccount.getAccountId(), recipientNewBalance);

        Transaction inTx = new Transaction();
        inTx.setAccountId(toAccount.getAccountId());
        inTx.setTransactionType("TRANSFER_IN");
        inTx.setAmount(amount);
        inTx.setBalanceAfter(recipientNewBalance);
        inTx.setDescription("Transfer from " + fromAccount.getAccountNumber() + (description != null ? ": " + description : ""));
        inTx.setReferenceId(outId);
        int inId = transactionDao.save(inTx);

        // Link reference
        transactionDao.updateReferenceId(outId, inId);
        outTx.setTransactionId(outId);
        outTx.setReferenceId(inId);

        return outTx;
    }

    // ── Transaction history ────────────────────────────────────
    public List<Transaction> getTransactionHistory(int userId) {
        Account account = accountDao.findByUserId(userId)
            .orElseThrow(() -> new RuntimeException("Account not found"));
        return transactionDao.findByAccountId(account.getAccountId());
    }

    // ── Admin: all accounts ────────────────────────────────────
    public List<Account> getAllAccounts() {
        return accountDao.findAll();
    }

    // ── Admin: all transactions ────────────────────────────────
    public List<Transaction> getAllTransactions() {
        return transactionDao.findAll();
    }
}
