package com.example.expensemanager.ui.dashboard;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import com.example.expensemanager.data.entity.Transaction;
import com.example.expensemanager.data.repository.ExpenseRepository;

import java.util.List;

public class DashboardViewModel extends AndroidViewModel {

    private final LiveData<Double> totalIncome;
    private final LiveData<Double> totalExpense;
    private final MediatorLiveData<Double> totalBalance = new MediatorLiveData<>();
    private final LiveData<List<Transaction>> recentTransactions;

    public DashboardViewModel(@NonNull Application application) {
        super(application);
        ExpenseRepository repository = new ExpenseRepository(application);
        totalIncome = repository.getTotalIncome();
        totalExpense = repository.getTotalExpense();
        recentTransactions = repository.getRecentTransactions(5);

        totalBalance.addSource(totalIncome, income -> combineBalance(income, totalExpense.getValue()));
        totalBalance.addSource(totalExpense, expense -> combineBalance(totalIncome.getValue(), expense));
    }

    private void combineBalance(Double income, Double expense) {
        double inc = (income != null) ? income : 0.0;
        double exp = (expense != null) ? expense : 0.0;
        totalBalance.setValue(inc - exp);
    }

    public LiveData<Double> getTotalIncome() { return totalIncome; }
    public LiveData<Double> getTotalExpense() { return totalExpense; }
    public LiveData<Double> getTotalBalance() { return totalBalance; }
    public LiveData<List<Transaction>> getRecentTransactions() { return recentTransactions; }
}
