package com.payment.platform.account.service.application.usecase;

import com.payment.platform.account.service.application.dto.AccountDTO;
import com.payment.platform.account.service.application.port.GetCustomerAccountsUseCasePort;
import com.payment.platform.account.service.domain.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class GetCustomerAccountsUseCase implements GetCustomerAccountsUseCasePort {

    private final AccountRepository accountRepository;

    @Override
    public List<AccountDTO> execute(UUID customerId) {
        List<AccountDTO> accounts = accountRepository.findByCustomerId(customerId).stream()
                .map(AccountDTO::from)
                .toList();
        log.debug("Customer accounts retrieved, accountCount={}", accounts.size());
        return accounts;
    }
}
