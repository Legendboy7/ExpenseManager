package com.example.expensemanager.ui.addedit;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.expensemanager.data.entity.Transaction;
import com.example.expensemanager.data.repository.ExpenseRepository;
import com.example.expensemanager.utils.TransactionType;

public class AddEditTransactionViewModel extends AndroidViewModel {

    private final ExpenseRepository repository;
    private LiveData<Transaction> existingTransaction;
    private final MutableLiveData<Boolean> saveSuccess = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> deleteSuccess = new MutableLiveData<>(false);

    public AddEditTransactionViewModel(@NonNull Application application) {
        super(application);
        repository = new ExpenseRepository(application);
    }

    public LiveData<Transaction> getTransaction(int id) {
        if (existingTransaction == null && id != -1) {
            existingTransaction = repository.getTransactionById(id);
        }
        return existingTransaction;
    }

    public boolean saveTransaction(int id, String title, String amountStr, TransactionType type, String category, long date, String note) {
        if (title == null || title.trim().isEmpty()) {
            return false;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
            if (amount <= 0) return false;
        } catch (NumberFormatException | NullPointerException e) {
            return false;
        }

        if (category == null || category.trim().isEmpty()) {
            return false;
        }

        Transaction transaction = new Transaction(title.trim(), amount, type, category, date, note != null ? note.trim() : "");
        if (id != -1) {
            transaction.setId(id);
            repository.update(transaction);
        } else {
            repository.insert(transaction);
        }
        saveSuccess.setValue(true);
        return true;
    }

    public void deleteTransaction(Transaction transaction) {
        if (transaction != null) {
            repository.delete(transaction);
            deleteSuccess.setValue(true);
        }
    }

    public LiveData<Boolean> getSaveSuccess() { return saveSuccess; }
    public LiveData<Boolean> getDeleteSuccess() { return deleteSuccess; }
}
