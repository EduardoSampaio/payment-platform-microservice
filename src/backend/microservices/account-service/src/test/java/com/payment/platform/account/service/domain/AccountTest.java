package com.payment.platform.account.service.domain;

import com.payment.platform.account.service.domain.entity.Account;
import com.payment.platform.account.service.domain.entity.AccountStatus;
import com.payment.platform.account.service.domain.entity.AccountType;
import com.payment.platform.account.service.domain.exceptions.DomainException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AccountTest {

    @Test
    void opensPendingAccountAndTransitionsThroughLifecycle() {
        Account account = Account.open("10681-2", "1234", UUID.randomUUID(), AccountType.CHECKING);
        assertEquals(AccountStatus.PENDING_ACTIVATION, account.getStatus());
        assertEquals("BRL", account.getCurrency());
        assertNotNull(account.getId());
        assertNull(account.getOpenedAt());

        account.activate();
        assertEquals(AccountStatus.ACTIVE, account.getStatus());
        assertNotNull(account.getOpenedAt());
        account.block();
        assertEquals(AccountStatus.BLOCKED, account.getStatus());
        account.unblock();
        assertEquals(AccountStatus.ACTIVE, account.getStatus());
        account.block();
        account.close();
        assertEquals(AccountStatus.CLOSED, account.getStatus());
        assertNotNull(account.getClosedAt());
    }

    @Test
    void rejectsInvalidInputAndIllegalTransitions() {
        assertThrows(DomainException.class,
                () -> Account.open("106812", "1234", UUID.randomUUID(), AccountType.CHECKING));
        assertThrows(DomainException.class,
                () -> Account.open("10681-2", "12", UUID.randomUUID(), AccountType.CHECKING));
        assertThrows(DomainException.class,
                () -> Account.open("10681-2", "1234", null, AccountType.CHECKING));
        assertThrows(DomainException.class,
                () -> Account.open("10681-2", "1234", UUID.randomUUID(), null));

        Account pending = Account.open("10681-2", "1234", UUID.randomUUID(), AccountType.SAVINGS);
        assertThrows(DomainException.class, pending::block);
        assertThrows(DomainException.class, pending::unblock);
        assertThrows(DomainException.class, pending::close);
        pending.activate();
        assertThrows(DomainException.class, pending::activate);
        pending.block();
        assertThrows(DomainException.class, pending::block);
        pending.close();
        assertThrows(DomainException.class, pending::unblock);
    }
}
