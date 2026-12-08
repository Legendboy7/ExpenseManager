package com.example.expensemanager.utils;

public enum TransactionType {
    INCOME,
    EXPENSE;

    public static TransactionType fromString(String type) {
        if (type == null) {
            return EXPENSE;
        }

        TransactionType result = EXPENSE;
        try {
            result = TransactionType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            result = EXPENSE;
        }

        return result;
    }
}
