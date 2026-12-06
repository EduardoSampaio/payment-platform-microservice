package com.payment.platform.account.service.infrastructure.adapter.in.rest;

import com.payment.platform.account.service.application.dto.AccountCreateDTO;
import com.payment.platform.account.service.application.dto.AccountDTO;
import com.payment.platform.account.service.application.port.*;
import com.payment.platform.account.service.application.validation.AccountValidationGroups;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.groups.Default;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
@Tag(name = "Accounts", description = "Account lifecycle operations")
public class AccountController {

    private final OpenAccountUseCasePort openAccount;
    private final GetAccountUseCasePort getAccount;
    private final GetAccountByNumberAndBranchUseCasePort getAccountByNumberAndBranch;
    private final GetCustomerAccountsUseCasePort getCustomerAccounts;
    private final ActivateAccountUseCasePort activateAccount;
    private final BlockAccountUseCasePort blockAccount;
    private final UnblockAccountUseCasePort unblockAccount;
    private final CloseAccountUseCasePort closeAccount;

    @PostMapping
    @Operation(summary = "Open an account", description = "Creates a pending account after validating the account and branch formats.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Account opened",
                    content = @Content(schema = @Schema(implementation = AccountDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Account number and branch already exist",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<AccountDTO> open(
            @RequestBody @Validated({Default.class, AccountValidationGroups.Create.class}) AccountCreateDTO input
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(openAccount.execute(input));
    }

    @GetMapping("/{accountId}")
    @Operation(summary = "Get an account by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Account found",
                    content = @Content(schema = @Schema(implementation = AccountDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid account UUID",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Account not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public AccountDTO get(@Parameter(description = "Account UUID", required = true)
                          @PathVariable UUID accountId) {
        return getAccount.execute(accountId);
    }

    @GetMapping("/lookup")
    @Operation(summary = "Get an account by account number and branch code")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Account found",
                    content = @Content(schema = @Schema(implementation = AccountDTO.class))),
            @ApiResponse(responseCode = "404", description = "Account not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public AccountDTO getByNumberAndBranch(
            @Parameter(description = "Account number", required = true) @RequestParam String accountNumber,
            @Parameter(description = "Four-digit branch code", required = true) @RequestParam String branchCode
    ) {
        return getAccountByNumberAndBranch.execute(accountNumber, branchCode);
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "List accounts for a customer")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Customer accounts",
                    content = @Content(array = @io.swagger.v3.oas.annotations.media.ArraySchema(
                            schema = @Schema(implementation = AccountDTO.class)))),
            @ApiResponse(responseCode = "400", description = "Invalid customer UUID",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public List<AccountDTO> getByCustomer(@Parameter(description = "Customer UUID", required = true)
                                          @PathVariable UUID customerId) {
        return getCustomerAccounts.execute(customerId);
    }

    @PostMapping("/{accountId}/activate")
    @Operation(summary = "Activate an account")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Account activated",
                    content = @Content(schema = @Schema(implementation = AccountDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid account UUID",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Account not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Account cannot be activated in its current state",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public AccountDTO activate(@Parameter(description = "Account UUID", required = true)
                               @PathVariable UUID accountId) {
        return activateAccount.execute(accountId);
    }

    @PostMapping("/{accountId}/block")
    @Operation(summary = "Block an account")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Account blocked",
                    content = @Content(schema = @Schema(implementation = AccountDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid account UUID",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Account not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Account is not active",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public AccountDTO block(@Parameter(description = "Account UUID", required = true)
                            @PathVariable UUID accountId) {
        return blockAccount.execute(accountId);
    }

    @PostMapping("/{accountId}/unblock")
    @Operation(summary = "Unblock an account")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Account unblocked",
                    content = @Content(schema = @Schema(implementation = AccountDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid account UUID",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Account not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Account is not blocked",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public AccountDTO unblock(@Parameter(description = "Account UUID", required = true)
                              @PathVariable UUID accountId) {
        return unblockAccount.execute(accountId);
    }

    @PostMapping("/{accountId}/close")
    @Operation(summary = "Close an account")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Account closed",
                    content = @Content(schema = @Schema(implementation = AccountDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid account UUID",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Account not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Account must be blocked before closing",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public AccountDTO close(@Parameter(description = "Account UUID", required = true)
                            @PathVariable UUID accountId) {
        return closeAccount.execute(accountId);
    }
}
