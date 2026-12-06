package com.payment.platform.account.service.infrastructure.adapter.out;

import com.payment.platform.account.service.domain.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataAccountRepository extends JpaRepository<Account, UUID> {
    List<Account> findByCustomerId(UUID customerId);
    Optional<Account> findByAccountNumberAndBranchCode(String accountNumber, String branchCode);
}
