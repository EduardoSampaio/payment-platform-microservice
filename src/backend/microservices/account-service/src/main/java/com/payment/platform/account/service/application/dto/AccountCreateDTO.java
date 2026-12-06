package com.payment.platform.account.service.application.dto;

import com.payment.platform.account.service.application.validation.AccountValidationGroups;
import com.payment.platform.account.service.domain.entity.AccountType;
import com.payment.platform.account.service.domain.validators.AccountValidator;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.UUID;

@Schema(description = "Fields required to open an account.")
public record AccountCreateDTO(
    @Schema(description = "Account number: five digits, hyphen, then one check digit.", example = "10681-2", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(groups = AccountValidationGroups.Create.class)
    @Pattern(regexp = AccountValidator.ACCOUNT_NUMBER_FORMAT, message = "must follow the format 99999-9", groups = AccountValidationGroups.Create.class)
    String accountNumber,
    @Schema(description = "Four-digit branch code.", example = "1234", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(groups = AccountValidationGroups.Create.class)
    @Pattern(regexp = AccountValidator.BRANCH_CODE_FORMAT, message = "must contain exactly 4 digits", groups = AccountValidationGroups.Create.class)
    String branchCode,
    @Schema(description = "Customer UUID.", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(groups = AccountValidationGroups.Create.class)
    UUID customerId,
    @Schema(description = "Account product type.", example = "CHECKING", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(groups = AccountValidationGroups.Create.class)
    AccountType accountType
) {
}
