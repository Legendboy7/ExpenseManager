package com.example.expensemanager;

import org.junit.Test;

import static org.junit.Assert.*;

import com.example.expensemanager.data.entity.Transaction;
import com.example.expensemanager.utils.CurrencyUtils;
import com.example.expensemanager.utils.DateUtils;
import com.example.expensemanager.utils.TransactionType;

import java.util.Calendar;

public class ExpenseManagerUnitTest {

    @Test
    public void transactionCreation_isCorrect() {
        Transaction transaction = new Transaction("Groceries", 150.50, TransactionType.EXPENSE, "Food", System.currentTimeMillis(), "Test note");
        assertEquals("Groceries", transaction.getTitle());
        assertEquals(150.50, transaction.getAmount(), 0.001);
        assertEquals(TransactionType.EXPENSE, transaction.getType());
        assertEquals("Food", transaction.getCategory());
        assertEquals("Test note", transaction.getNote());
    }

    @Test
    public void currencyFormatting_isCorrect() {
        String formatted = CurrencyUtils.formatCurrency(1234.56);
        assertTrue(formatted.contains("1,234.56") || formatted.contains("1.234,56"));
    }

    @Test
    public void dateUtils_monthKey_isCorrect() {
        Calendar cal = Calendar.getInstance();
        cal.set(2025, Calendar.OCTOBER, 24);
        String monthKey = DateUtils.getMonthKey(cal.getTimeInMillis());
        assertEquals("2025-10", monthKey);
    }

    @Test
    public void transactionType_fromString_isCorrect() {
        assertEquals(TransactionType.INCOME, TransactionType.fromString("income"));
        assertEquals(TransactionType.EXPENSE, TransactionType.fromString("EXPENSE"));
        assertEquals(TransactionType.EXPENSE, TransactionType.fromString("invalid"));
    }
}
