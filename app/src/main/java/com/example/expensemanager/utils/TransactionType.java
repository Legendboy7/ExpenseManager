package com.example.expensemanager.utils;

public enum TransactionType {
    INCOME,
    EXPENSE;

    public static TransactionType fromString(String type) {
        if (type == null) return EXPENSE;
        try {
            return TransactionType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            return EXPENSE;
        }
    }
}
