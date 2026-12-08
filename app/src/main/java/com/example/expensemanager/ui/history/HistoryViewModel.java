package com.example.expensemanager.ui.history;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.expensemanager.data.entity.Transaction;
import com.example.expensemanager.data.repository.ExpenseRepository;
import com.example.expensemanager.utils.TransactionType;

import java.util.List;

public class HistoryViewModel extends AndroidViewModel {

    private final ExpenseRepository repository;
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final MutableLiveData<TransactionType> typeFilter = new MutableLiveData<>(null);
    private final MutableLiveData<String> categoryFilter = new MutableLiveData<>("All");
    private final MediatorLiveData<List<Transaction>> filteredTransactions = new MediatorLiveData<>();

    private LiveData<List<Transaction>> currentSource = null;

    public HistoryViewModel(@NonNull Application application) {
        super(application);
        repository = new ExpenseRepository(application);

        filteredTransactions.addSource(searchQuery, q -> updateFilter());
        filteredTransactions.addSource(typeFilter, t -> updateFilter());
        filteredTransactions.addSource(categoryFilter, c -> updateFilter());
        updateFilter();
    }

    private void updateFilter() {
        if (currentSource != null) {
            filteredTransactions.removeSource(currentSource);
        }

        long start = 0L;
        long end = Long.MAX_VALUE;

        currentSource = repository.getFilteredTransactions(
                typeFilter.getValue(),
                categoryFilter.getValue(),
                searchQuery.getValue(),
                start,
                end
        );

        filteredTransactions.addSource(currentSource, filteredTransactions::setValue);
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query != null ? query.trim() : "");
    }

    public void setTypeFilter(TransactionType type) {
        typeFilter.setValue(type);
    }

    public void setCategoryFilter(String category) {
        categoryFilter.setValue(category);
    }

    public LiveData<List<Transaction>> getFilteredTransactions() {
        return filteredTransactions;
    }
}
