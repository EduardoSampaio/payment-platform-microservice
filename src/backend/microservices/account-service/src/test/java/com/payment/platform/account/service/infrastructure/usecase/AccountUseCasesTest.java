package com.payment.platform.account.service.infrastructure.usecase;

import com.payment.platform.account.service.application.dto.AccountCreateDTO;
import com.payment.platform.account.service.application.dto.AccountDTO;
import com.payment.platform.account.service.application.usecase.*;
import com.payment.platform.account.service.domain.entity.Account;
import com.payment.platform.account.service.domain.entity.AccountStatus;
import com.payment.platform.account.service.domain.entity.AccountType;
import com.payment.platform.account.service.domain.exceptions.AccountNotFoundException;
import com.payment.platform.account.service.domain.exceptions.DomainException;
import com.payment.platform.account.service.domain.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AccountUseCasesTest {

    private AccountRepository repository;
    private AccountUseCaseSupport support;
    private Account account;
    private UUID accountId;
    private UUID customerId;

    @BeforeEach
    void setUp() {
        repository = mock(AccountRepository.class);
        support = new AccountUseCaseSupport(repository);
        accountId = UUID.randomUUID();
        customerId = UUID.randomUUID();
        account = Account.open("10681-2", "1234", customerId, AccountType.CHECKING);
        when(repository.findById(accountId)).thenReturn(Optional.of(account));
    }

    @Test
    void opensAccountAndRejectsDuplicateOrDatabaseConflict() {
        OpenAccountUseCase useCase = new OpenAccountUseCase(repository);
        AccountCreateDTO input = new AccountCreateDTO("10681-2", "1234", customerId, AccountType.CHECKING);
        when(repository.findByAccountNumberAndBranchCode("10681-2", "1234")).thenReturn(Optional.empty());

        AccountDTO output = useCase.execute(input);
        assertEquals("10681-2", output.accountNumber());
        verify(repository).openAccount(any(Account.class));

        when(repository.findByAccountNumberAndBranchCode("10681-2", "1234")).thenReturn(Optional.of(account));
        assertThrows(DomainException.class, () -> useCase.execute(input));

        when(repository.findByAccountNumberAndBranchCode("10681-2", "1234")).thenReturn(Optional.empty());
        doThrow(new DataIntegrityViolationException("duplicate")).when(repository).openAccount(any(Account.class));
        assertThrows(DomainException.class, () -> useCase.execute(input));
    }

    @Test
    void statusUseCasesLoadByIdMutateAndPersist() {
        ActivateAccountUseCase activate = new ActivateAccountUseCase(support);
        BlockAccountUseCase block = new BlockAccountUseCase(support);
        UnblockAccountUseCase unblock = new UnblockAccountUseCase(support);
        CloseAccountUseCase close = new CloseAccountUseCase(support);

        assertEquals(AccountStatus.ACTIVE, activate.execute(accountId).status());
        assertEquals(AccountStatus.BLOCKED, block.execute(accountId).status());
        assertEquals(AccountStatus.ACTIVE, unblock.execute(accountId).status());
        block.execute(accountId);
        assertEquals(AccountStatus.CLOSED, close.execute(accountId).status());

        verify(repository, times(5)).findById(accountId);
        verify(repository, times(5)).update(account);
    }

    @Test
    void getUseCasesReturnAccountAndCustomerAccounts() {
        account.activate();
        when(repository.findByCustomerId(customerId)).thenReturn(List.of(account));
        GetAccountUseCase getAccount = new GetAccountUseCase(support);
        assertEquals(account.getId(), getAccount.execute(accountId).accountId());
        when(repository.findByAccountNumberAndBranchCode("10681-2", "1234")).thenReturn(Optional.of(account));
        GetAccountByNumberAndBranchUseCase getByNumberAndBranch =
                new GetAccountByNumberAndBranchUseCase(repository);
        assertEquals(account.getId(), getByNumberAndBranch.execute("10681-2", "1234").accountId());
        assertEquals(List.of(account.getId()), new GetCustomerAccountsUseCase(repository).execute(customerId)
                .stream().map(AccountDTO::accountId).toList());
        when(repository.findByCustomerId(customerId)).thenReturn(List.of());
        assertTrue(new GetCustomerAccountsUseCase(repository).execute(customerId).isEmpty());
    }

    @Test
    void lookupByNumberAndBranchThrowsNotFoundWhenAccountDoesNotExist() {
        when(repository.findByAccountNumberAndBranchCode("10681-2", "1234")).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () ->
                new GetAccountByNumberAndBranchUseCase(repository).execute("10681-2", "1234"));
    }

    @Test
    void lookupByIdThrowsNotFoundForEveryIdBasedOperation() {
        when(repository.findById(accountId)).thenReturn(Optional.empty());
        assertThrows(AccountNotFoundException.class, () -> new GetAccountUseCase(support).execute(accountId));
        assertThrows(AccountNotFoundException.class, () -> new ActivateAccountUseCase(support).execute(accountId));
        assertThrows(AccountNotFoundException.class, () -> new BlockAccountUseCase(support).execute(accountId));
        assertThrows(AccountNotFoundException.class, () -> new UnblockAccountUseCase(support).execute(accountId));
        assertThrows(AccountNotFoundException.class, () -> new CloseAccountUseCase(support).execute(accountId));
    }
}
