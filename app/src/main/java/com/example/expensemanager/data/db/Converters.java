package com.example.expensemanager.data.db;

import androidx.room.TypeConverter;

import com.example.expensemanager.utils.TransactionType;

public class Converters {
    @TypeConverter
    public static TransactionType toTransactionType(String value) {
        return value == null ? TransactionType.EXPENSE : TransactionType.valueOf(value);
    }

    @TypeConverter
    public static String fromTransactionType(TransactionType type) {
        return type == null ? TransactionType.EXPENSE.name() : type.name();
    }
}
