package com.payment.platform.account.service.infrastructure.adapter.in.rest;

import com.payment.platform.account.service.application.dto.AccountCreateDTO;
import com.payment.platform.account.service.application.dto.AccountDTO;
import com.payment.platform.account.service.application.port.*;
import com.payment.platform.account.service.domain.entity.AccountStatus;
import com.payment.platform.account.service.domain.entity.AccountType;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AccountControllerTest {

    @Test
    void exposesAllAccountEndpointsUnderV1Url() throws Exception {
        OpenAccountUseCasePort open = mock(OpenAccountUseCasePort.class);
        GetAccountUseCasePort get = mock(GetAccountUseCasePort.class);
        GetAccountByNumberAndBranchUseCasePort getByNumberAndBranch =
                mock(GetAccountByNumberAndBranchUseCasePort.class);
        GetCustomerAccountsUseCasePort getCustomer = mock(GetCustomerAccountsUseCasePort.class);
        ActivateAccountUseCasePort activate = mock(ActivateAccountUseCasePort.class);
        BlockAccountUseCasePort block = mock(BlockAccountUseCasePort.class);
        UnblockAccountUseCasePort unblock = mock(UnblockAccountUseCasePort.class);
        CloseAccountUseCasePort close = mock(CloseAccountUseCasePort.class);
        AccountController controller = new AccountController(
                open, get, getByNumberAndBranch, getCustomer, activate, block, unblock, close);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller).build();

        UUID accountId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        AccountDTO output = new AccountDTO(accountId, "10681-2", "1234", customerId, AccountType.CHECKING,
                AccountStatus.PENDING_ACTIVATION, "BRL", null, null, Instant.now(), Instant.now());
        when(open.execute(any(AccountCreateDTO.class))).thenReturn(output);
        when(get.execute(accountId)).thenReturn(output);
        when(getByNumberAndBranch.execute("10681-2", "1234")).thenReturn(output);
        when(getCustomer.execute(customerId)).thenReturn(List.of(output));
        when(activate.execute(accountId)).thenReturn(output);
        when(block.execute(accountId)).thenReturn(output);
        when(unblock.execute(accountId)).thenReturn(output);
        when(close.execute(accountId)).thenReturn(output);

        mockMvc.perform(post("/api/v1/accounts")
                        .contentType("application/json")
                        .content("""
                                {
                                  "accountNumber": "10681-2",
                                  "branchCode": "1234",
                                  "customerId": "%s",
                                  "accountType": "CHECKING"
                                }
                                """.formatted(customerId)))
                .andExpect(status().isCreated());
        mockMvc.perform(get("/api/v1/accounts/{accountId}", accountId)).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/accounts/lookup")
                        .param("accountNumber", "10681-2")
                        .param("branchCode", "1234"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/accounts/customer/{customerId}", customerId))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/accounts/{accountId}/activate", accountId))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/accounts/{accountId}/block", accountId))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/accounts/{accountId}/unblock", accountId))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/accounts/{accountId}/close", accountId))
                .andExpect(status().isOk());
    }

    @Test
    void delegatesAllAccountEndpointsToUseCases() {
        OpenAccountUseCasePort open = mock(OpenAccountUseCasePort.class);
        GetAccountUseCasePort get = mock(GetAccountUseCasePort.class);
        GetAccountByNumberAndBranchUseCasePort getByNumberAndBranch =
                mock(GetAccountByNumberAndBranchUseCasePort.class);
        GetCustomerAccountsUseCasePort getCustomer = mock(GetCustomerAccountsUseCasePort.class);
        ActivateAccountUseCasePort activate = mock(ActivateAccountUseCasePort.class);
        BlockAccountUseCasePort block = mock(BlockAccountUseCasePort.class);
        UnblockAccountUseCasePort unblock = mock(UnblockAccountUseCasePort.class);
        CloseAccountUseCasePort close = mock(CloseAccountUseCasePort.class);
        AccountController controller = new AccountController(
                open, get, getByNumberAndBranch, getCustomer, activate, block, unblock, close);

        UUID accountId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        AccountDTO output = new AccountDTO(accountId, "10681-2", "1234", customerId, AccountType.CHECKING,
                AccountStatus.PENDING_ACTIVATION, "BRL", null, null, Instant.now(), Instant.now());
        AccountCreateDTO input = new AccountCreateDTO("10681-2", "1234", customerId, AccountType.CHECKING);
        when(open.execute(input)).thenReturn(output);
        when(get.execute(accountId)).thenReturn(output);
        when(getByNumberAndBranch.execute("10681-2", "1234")).thenReturn(output);
        when(getCustomer.execute(customerId)).thenReturn(List.of(output));
        when(activate.execute(accountId)).thenReturn(output);
        when(block.execute(accountId)).thenReturn(output);
        when(unblock.execute(accountId)).thenReturn(output);
        when(close.execute(accountId)).thenReturn(output);

        assertEquals(201, controller.open(input).getStatusCode().value());
        assertEquals(output, controller.get(accountId));
        assertEquals(output, controller.getByNumberAndBranch("10681-2", "1234"));
        assertEquals(List.of(output), controller.getByCustomer(customerId));
        assertEquals(output, controller.activate(accountId));
        assertEquals(output, controller.block(accountId));
        assertEquals(output, controller.unblock(accountId));
        assertEquals(output, controller.close(accountId));
        verify(open).execute(input);
        verify(get).execute(accountId);
        verify(getByNumberAndBranch).execute("10681-2", "1234");
        verify(getCustomer).execute(customerId);
        verify(activate).execute(accountId);
        verify(block).execute(accountId);
        verify(unblock).execute(accountId);
        verify(close).execute(accountId);
    }
}
