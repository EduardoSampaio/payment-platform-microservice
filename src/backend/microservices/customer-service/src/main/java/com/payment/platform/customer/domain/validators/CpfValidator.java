package com.payment.platform.customer.domain.validators;


public final class CpfValidator {

    private static final int CPF_LENGTH = 11;

    private CpfValidator() {
    }

    public static boolean isValid(String cpf) {

        if (cpf == null || cpf.isBlank()) {
            return false;
        }

        // Remove caracteres que não sejam números
        cpf = cpf.replaceAll("\\D", "");

        if (cpf.length() != CPF_LENGTH) {
            return false;
        }

        // Rejeita sequências com todos os dígitos iguais
        if (cpf.chars().distinct().count() == 1) {
            return false;
        }

        int firstDigit = calculateDigit(cpf, 9);
        int secondDigit = calculateDigit(cpf, 10);

        return firstDigit == Character.getNumericValue(cpf.charAt(9))
                && secondDigit == Character.getNumericValue(cpf.charAt(10));
    }

    private static int calculateDigit(String cpf, int length) {

        int sum = 0;

        for (int i = 0; i < length; i++) {
            int digit = Character.getNumericValue(cpf.charAt(i));

            sum += digit * (length + 1 - i);
        }

        int remainder = (sum * 10) % 11;

        return remainder == 10 ? 0 : remainder;
    }
}
