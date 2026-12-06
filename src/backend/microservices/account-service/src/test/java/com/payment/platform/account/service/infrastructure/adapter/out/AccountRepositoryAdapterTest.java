package com.payment.platform.account.service.infrastructure.adapter.out;

import com.payment.platform.account.service.domain.entity.Account;
import com.payment.platform.account.service.domain.entity.AccountType;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AccountRepositoryAdapterTest {

    @Test
    void delegatesRepositoryOperations() {
        SpringDataAccountRepository springRepository = mock(SpringDataAccountRepository.class);
        AccountRepositoryAdapter adapter = new AccountRepositoryAdapter(springRepository);
        UUID accountId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        Account account = Account.open("10681-2", "1234", customerId, AccountType.CHECKING);

        when(springRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(springRepository.findByAccountNumberAndBranchCode("10681-2", "1234"))
                .thenReturn(Optional.of(account));
        when(springRepository.findByCustomerId(customerId)).thenReturn(List.of(account));
        when(springRepository.save(account)).thenReturn(account);

        assertEquals(Optional.of(account), adapter.findById(accountId));
        assertEquals(Optional.of(account), adapter.findByAccountNumberAndBranchCode("10681-2", "1234"));
        assertEquals(List.of(account), adapter.findByCustomerId(customerId));
        adapter.openAccount(account);
        adapter.update(account);
        verify(springRepository, times(2)).save(account);
    }
}
