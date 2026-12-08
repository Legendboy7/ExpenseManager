package com.example.expensemanager.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.expensemanager.data.entity.Transaction;
import com.example.expensemanager.data.model.CategorySum;
import com.example.expensemanager.utils.TransactionType;

import java.util.List;

@Dao
public interface TransactionDao {
    @Insert
    void insert(Transaction transaction);

    @Update
    void update(Transaction transaction);

    @Delete
    void delete(Transaction transaction);

    @Query("SELECT * FROM transactions WHERE id = :id")
    LiveData<Transaction> getTransactionById(int id);

    @Query("SELECT * FROM transactions ORDER BY date DESC")
    LiveData<List<Transaction>> getAllTransactions();

    @Query("SELECT * FROM transactions ORDER BY date DESC LIMIT :limit")
    LiveData<List<Transaction>> getRecentTransactions(int limit);

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM transactions WHERE type = :type")
    LiveData<Double> getTotalByType(TransactionType type);

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM transactions WHERE type = :type AND date >= :startDate AND date <= :endDate")
    LiveData<Double> getTotalByTypeInDateRange(TransactionType type, long startDate, long endDate);

    @Query("SELECT category, SUM(amount) AS totalAmount FROM transactions WHERE type = :type AND date >= :startDate AND date <= :endDate GROUP BY category ORDER BY totalAmount DESC")
    LiveData<List<CategorySum>> getCategorySummaryInDateRange(TransactionType type, long startDate, long endDate);

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM transactions WHERE category = :category AND type = 'EXPENSE' AND date >= :startDate AND date <= :endDate")
    LiveData<Double> getExpenseTotalForCategoryInDateRange(String category, long startDate, long endDate);

    @Query("SELECT * FROM transactions WHERE " +
            "(:type IS NULL OR type = :type) AND " +
            "(:category IS NULL OR :category = 'All' OR category = :category) AND " +
            "(title LIKE '%' || :searchQuery || '%' OR note LIKE '%' || :searchQuery || '%') AND " +
            "date >= :startDate AND date <= :endDate " +
            "ORDER BY date DESC")
    LiveData<List<Transaction>> getFilteredTransactions(TransactionType type, String category, String searchQuery, long startDate, long endDate);
}
