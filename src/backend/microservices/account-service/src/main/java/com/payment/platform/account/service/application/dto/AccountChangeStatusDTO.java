package com.payment.platform.account.service.application.dto;

public record AccountChangeStatusDTO(
    String accountNumber,
    String branchCode
){}