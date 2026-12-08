package com.example.expensemanager.utils;

import java.text.NumberFormat;
import java.util.Locale;

public class CurrencyUtils {

    public static String formatCurrency(double amount) {
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
        return currencyFormat.format(amount);
    }
}
