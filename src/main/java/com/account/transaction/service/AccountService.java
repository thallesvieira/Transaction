package com.account.transaction.service;

import com.account.transaction.dto.AccountResponse;
import com.account.transaction.exception.ExceptionResponse;
import com.account.transaction.model.entity.Account;
import com.account.transaction.model.entity.TransactionLog;
import com.account.transaction.repository.AccountRepository;
import com.account.transaction.repository.TransactionLogRepository;
import java.math.BigDecimal;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final TransactionLogRepository transactionLogRepository;

    public AccountService(AccountRepository accountRepository, TransactionLogRepository transactionLogRepository) {
        this.accountRepository = accountRepository;
        this.transactionLogRepository = transactionLogRepository;
    }

    @Transactional
    public void createAccount(Long accountId, BigDecimal initialBalance) {
        if (initialBalance.signum() < 0) throw new ExceptionResponse("The initial balance must be greater than or equal 0", HttpStatus.BAD_REQUEST);
        if (accountRepository.existsById(accountId)) throw new ExceptionResponse("Account exists", HttpStatus.BAD_REQUEST);

        Account acc = new Account();
        acc.setAccountId(accountId);
        acc.setBalance(initialBalance);
        accountRepository.save(acc);
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccount(Long accountId) {
        Account acc = accountRepository.findById(accountId)
            .orElseThrow(() -> new ExceptionResponse("Account not found: " + accountId, HttpStatus.NOT_FOUND));

        return new AccountResponse(acc.getAccountId(), acc.getBalance().toPlainString());
    }

    @Transactional
    public void transfer(Long sourceId, Long destId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new ExceptionResponse("Amount must be greater than 0", HttpStatus.BAD_REQUEST);
        if (Objects.equals(sourceId, destId)) throw new ExceptionResponse("Source and destination must differ", HttpStatus.BAD_REQUEST);

        // lock both accounts. To avoid deadlock, acquire locks in consistent order (by id)
        Long first = Long.min(sourceId, destId);
        Long second = Long.max(sourceId, destId);

        Account acc1 = accountRepository.findByIdForUpdate(first)
            .orElseThrow(() -> new ExceptionResponse("account not found: " + first, HttpStatus.NOT_FOUND));
        Account acc2 = accountRepository.findByIdForUpdate(second)
            .orElseThrow(() -> new ExceptionResponse("account not found: " + second, HttpStatus.NOT_FOUND));

        Account source = sourceId.equals(first) ? acc1 : acc2;
        Account dest = destId.equals(first) ? acc1 : acc2;

        if (source.getBalance().compareTo(amount) < 0) {
            throw new ExceptionResponse("insufficient funds", HttpStatus.CONFLICT);
        }

        source.setBalance(source.getBalance().subtract(amount));
        dest.setBalance(dest.getBalance().add(amount));

        accountRepository.save(source);
        accountRepository.save(dest);

        TransactionLog log = new TransactionLog();
        log.setSourceAccountId(sourceId);
        log.setDestinationAccountId(destId);
        log.setAmount(amount);
        transactionLogRepository.save(log);
    }
}
