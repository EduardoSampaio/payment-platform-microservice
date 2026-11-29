package com.payment.platform.customer.domain.validators;


import java.util.Locale;

public final class CnpjValidator {

    private static final int CNPJ_LENGTH = 14;

    private static final int[] WEIGHTS = {
            2, 3, 4, 5, 6, 7, 8, 9
    };

    private CnpjValidator() {
    }

    public static boolean isValid(String cnpj) {

        if (cnpj == null || cnpj.isBlank()) {
            return false;
        }

        // Remove formatação e normaliza letras
        cnpj = cnpj.replaceAll("[./\\-\\s]", "")
                .toUpperCase(Locale.ROOT);

        // 12 posições alfanuméricas + 2 dígitos numéricos
        if (!cnpj.matches("[A-Z0-9]{12}[0-9]{2}")) {
            return false;
        }

        // Rejeita sequências repetidas
        if (cnpj.chars().distinct().count() == 1) {
            return false;
        }

        int firstDigit = calculateDigit(cnpj.substring(0, 12));
        int secondDigit = calculateDigit(cnpj.substring(0, 12) + firstDigit);

        return firstDigit == Character.getNumericValue(cnpj.charAt(12))
                && secondDigit == Character.getNumericValue(cnpj.charAt(13));
    }

    private static int calculateDigit(String value) {

        int sum = 0;
        int length = value.length();

        for (int i = 0; i < length; i++) {

            int characterValue = value.charAt(i) - 48;

            int weight = WEIGHTS[(length - 1 - i) % 8];

            sum += characterValue * weight;
        }

        int remainder = sum % 11;

        return remainder < 2 ? 0 : 11 - remainder;
    }
}
