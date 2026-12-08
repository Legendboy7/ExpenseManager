package com.example.expensemanager.ui.budget;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import com.example.expensemanager.data.entity.Budget;
import com.example.expensemanager.data.model.CategorySum;
import com.example.expensemanager.data.repository.ExpenseRepository;
import com.example.expensemanager.utils.DateUtils;
import com.example.expensemanager.utils.TransactionType;

import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BudgetViewModel extends AndroidViewModel {

    private final ExpenseRepository repository;
    private final LiveData<List<Budget>> monthlyBudgets;
    private final MediatorLiveData<Map<String, Double>> categorySpendingMap = new MediatorLiveData<>();

    public BudgetViewModel(@NonNull Application application) {
        super(application);
        repository = new ExpenseRepository(application);

        String currentMonth = DateUtils.getCurrentMonthKey();
        monthlyBudgets = repository.getBudgetsForMonth(currentMonth);

        Calendar cal = Calendar.getInstance();
        long start = DateUtils.getStartOfMonth(cal);
        long end = DateUtils.getEndOfMonth(cal);

        LiveData<List<CategorySum>> categorySummary = repository.getCategorySummaryInDateRange(TransactionType.EXPENSE, start, end);
        categorySpendingMap.addSource(categorySummary, sums -> {
            Map<String, Double> map = new HashMap<>();
            if (sums != null) {
                for (CategorySum sum : sums) {
                    map.put(sum.getCategory(), sum.getTotalAmount());
                }
            }
            categorySpendingMap.setValue(map);
        });
    }

    public LiveData<List<Budget>> getMonthlyBudgets() {
        return monthlyBudgets;
    }

    public LiveData<Map<String, Double>> getCategorySpendingMap() {
        return categorySpendingMap;
    }

    public void saveBudget(String category, double limit) {
        String currentMonth = DateUtils.getCurrentMonthKey();
        Budget budget = new Budget(category, limit, currentMonth);
        repository.insertOrUpdateBudget(budget);
    }
}
