package com.account.transaction.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.account.transaction.dto.AccountResponse;
import com.account.transaction.exception.ExceptionResponse;
import com.account.transaction.model.entity.Account;
import com.account.transaction.model.entity.TransactionLog;
import com.account.transaction.repository.AccountRepository;
import com.account.transaction.repository.TransactionLogRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionLogRepository transactionLogRepository;

    @InjectMocks
    private AccountService accountService;


    private Account account;
    private static final Long ACCOUNT_ID = 1L;
    private static final BigDecimal INITIAL_BALANCE = new BigDecimal("100.00");

    @BeforeEach
    public void setUp() {
        account = new Account();
        account.setAccountId(ACCOUNT_ID);
        account.setBalance(INITIAL_BALANCE);
    }

    @Test
    public void createAccount_Success() {
        when(accountRepository.existsById(ACCOUNT_ID)).thenReturn(false);
        when(accountRepository.save(any(Account.class))).thenReturn(account);

        accountService.createAccount(ACCOUNT_ID, INITIAL_BALANCE);

        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    public void createAccount_InitialBalanceNegative_ShouldThrowException() {
        ExceptionResponse exceptionResponse = assertThrows(ExceptionResponse.class, () -> {
            accountService.createAccount(ACCOUNT_ID, new BigDecimal("-1.00"));
        });

        assertEquals("The initial balance must be greater than or equal 0", exceptionResponse.getMessage());
    }

    @Test
    public void createAccount_AccountExists_ShouldThrowException() {
        when(accountRepository.existsById(ACCOUNT_ID)).thenReturn(true);

        ExceptionResponse exceptionResponse = assertThrows(ExceptionResponse.class, () -> {
            accountService.createAccount(ACCOUNT_ID, INITIAL_BALANCE);
        });

        assertEquals("Account exists", exceptionResponse.getMessage());
    }

    @Test
    public void getAccount_Success() {
        when(accountRepository.findById(ACCOUNT_ID)).thenReturn(Optional.of(account));

        AccountResponse response = accountService.getAccount(ACCOUNT_ID);

        assertEquals(ACCOUNT_ID, response.account_id());
        assertEquals(INITIAL_BALANCE.toPlainString(), response.initial_balance());
    }

    @Test
    public void getAccount_NotFound_ShouldThrowException() {
        when(accountRepository.findById(ACCOUNT_ID)).thenReturn(Optional.empty());

        ExceptionResponse exceptionResponse = assertThrows(ExceptionResponse.class, () -> {
            accountService.getAccount(ACCOUNT_ID);
        });

        assertEquals("Account not found: " + ACCOUNT_ID, exceptionResponse.getMessage());
    }

    @Test
    public void transfer_Success() {
        Account sourceAccount = new Account();
        sourceAccount.setAccountId(1L);
        sourceAccount.setBalance(new BigDecimal("200.00"));

        Account destinationAccount = new Account();
        destinationAccount.setAccountId(2L);
        destinationAccount.setBalance(new BigDecimal("50.00"));

        when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(sourceAccount));
        when(accountRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(destinationAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(sourceAccount);

        accountService.transfer(1L, 2L, new BigDecimal("50.00"));

        verify(accountRepository, times(1)).save(sourceAccount);
        verify(accountRepository, times(1)).save(destinationAccount);
        verify(transactionLogRepository, times(1)).save(any(TransactionLog.class));
    }

    @Test
    public void transfer_InsufficientFunds_ShouldThrowException() {
        Account sourceAccount = new Account();
        sourceAccount.setAccountId(1L);
        sourceAccount.setBalance(new BigDecimal("50.00"));

        Account destinationAccount = new Account();
        destinationAccount.setAccountId(2L);
        destinationAccount.setBalance(new BigDecimal("50.00"));

        when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(sourceAccount));
        when(accountRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(destinationAccount));

        ExceptionResponse exceptionResponse = assertThrows(ExceptionResponse.class, () -> {
            accountService.transfer(1L, 2L, new BigDecimal("100.00"));
        });

        assertEquals("insufficient funds", exceptionResponse.getMessage());
    }

    @Test
    public void transfer_SameSourceAndDest_ShouldThrowException() {
        ExceptionResponse exceptionResponse = assertThrows(ExceptionResponse.class, () -> {
            accountService.transfer(1L, 1L, new BigDecimal("50.00"));
        });

        assertEquals("Source and destination must differ", exceptionResponse.getMessage());
    }

    @Test
    public void transfer_AmountNegative_ShouldThrowException() {
        ExceptionResponse exceptionResponse = assertThrows(ExceptionResponse.class, () -> {
            accountService.transfer(1L, 2L, new BigDecimal("-50.00"));
        });

        assertEquals("Amount must be greater than 0", exceptionResponse.getMessage());
    }
}