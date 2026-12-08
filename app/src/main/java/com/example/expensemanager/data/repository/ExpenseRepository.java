package com.example.expensemanager.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.expensemanager.data.cloud.CloudSyncManager;
import com.example.expensemanager.data.dao.BudgetDao;
import com.example.expensemanager.data.dao.TransactionDao;
import com.example.expensemanager.data.db.ExpenseDatabase;
import com.example.expensemanager.data.entity.Budget;
import com.example.expensemanager.data.entity.Transaction;
import com.example.expensemanager.data.model.CategorySum;
import com.example.expensemanager.utils.TransactionType;

import java.util.List;

public class ExpenseRepository {

    private final TransactionDao transactionDao;
    private final BudgetDao budgetDao;
    private final CloudSyncManager cloudSyncManager;

    public ExpenseRepository(Application application) {
        ExpenseDatabase db = ExpenseDatabase.getInstance(application);
        transactionDao = db.transactionDao();
        budgetDao = db.budgetDao();
        cloudSyncManager = new CloudSyncManager();
    }

    public void insert(Transaction transaction) {
        ExpenseDatabase.databaseWriteExecutor.execute(() -> {
            transactionDao.insert(transaction);
            cloudSyncManager.uploadTransaction(transaction);
        });
    }

    public void update(Transaction transaction) {
        ExpenseDatabase.databaseWriteExecutor.execute(() -> {
            transactionDao.update(transaction);
            cloudSyncManager.uploadTransaction(transaction);
        });
    }

    public void delete(Transaction transaction) {
        ExpenseDatabase.databaseWriteExecutor.execute(() -> {
            transactionDao.delete(transaction);
            cloudSyncManager.deleteCloudTransaction(transaction.getId());
        });
    }

    public LiveData<Transaction> getTransactionById(int id) {
        return transactionDao.getTransactionById(id);
    }

    public LiveData<List<Transaction>> getAllTransactions() {
        return transactionDao.getAllTransactions();
    }

    public LiveData<List<Transaction>> getRecentTransactions(int limit) {
        return transactionDao.getRecentTransactions(limit);
    }

    public LiveData<Double> getTotalIncome() {
        return transactionDao.getTotalByType(TransactionType.INCOME);
    }

    public LiveData<Double> getTotalExpense() {
        return transactionDao.getTotalByType(TransactionType.EXPENSE);
    }

    public LiveData<Double> getTotalByTypeInDateRange(TransactionType type, long startDate, long endDate) {
        return transactionDao.getTotalByTypeInDateRange(type, startDate, endDate);
    }

    public LiveData<List<CategorySum>> getCategorySummaryInDateRange(TransactionType type, long startDate, long endDate) {
        return transactionDao.getCategorySummaryInDateRange(type, startDate, endDate);
    }

    public LiveData<Double> getExpenseTotalForCategoryInDateRange(String category, long startDate, long endDate) {
        return transactionDao.getExpenseTotalForCategoryInDateRange(category, startDate, endDate);
    }

    public LiveData<List<Transaction>> getFilteredTransactions(TransactionType type, String category, String searchQuery, long startDate, long endDate) {
        return transactionDao.getFilteredTransactions(type, category, searchQuery, startDate, endDate);
    }

    public void insertOrUpdateBudget(Budget budget) {
        ExpenseDatabase.databaseWriteExecutor.execute(() -> {
            budgetDao.insertOrUpdate(budget);
            cloudSyncManager.uploadBudget(budget);
        });
    }

    public void deleteBudget(Budget budget) {
        ExpenseDatabase.databaseWriteExecutor.execute(() -> budgetDao.delete(budget));
    }

    public LiveData<List<Budget>> getBudgetsForMonth(String monthYear) {
        return budgetDao.getBudgetsForMonth(monthYear);
    }
}
