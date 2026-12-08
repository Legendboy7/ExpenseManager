package com.example.expensemanager.ui.addedit;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.example.expensemanager.R;
import com.example.expensemanager.data.entity.Transaction;
import com.example.expensemanager.databinding.FragmentAddEditTransactionBinding;
import com.example.expensemanager.utils.DateUtils;
import com.example.expensemanager.utils.TransactionType;

import java.util.Calendar;

public class AddEditTransactionFragment extends Fragment {

    private FragmentAddEditTransactionBinding binding;
    private AddEditTransactionViewModel viewModel;

    private int transactionId = -1;
    private long selectedDate = System.currentTimeMillis();
    private Transaction currentTransaction;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAddEditTransactionBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(AddEditTransactionViewModel.class);

        if (getArguments() != null) {
            transactionId = getArguments().getInt("transactionId", -1);
        }

        updateCategorySpinner(TransactionType.EXPENSE);
        updateDateDisplay();

        binding.rgType.setOnCheckedChangeListener((group, checkedId) -> {
            TransactionType type = (checkedId == R.id.rbIncome) ? TransactionType.INCOME : TransactionType.EXPENSE;
            updateCategorySpinner(type);
        });

        binding.etDate.setOnClickListener(v -> showDatePicker());

        if (transactionId != -1) {
            binding.btnDelete.setVisibility(View.VISIBLE);
            viewModel.getTransaction(transactionId).observe(getViewLifecycleOwner(), transaction -> {
                if (transaction != null) {
                    currentTransaction = transaction;
                    populateFields(transaction);
                }
            });
        }

        binding.btnSave.setOnClickListener(v -> saveTransaction());
        binding.btnDelete.setOnClickListener(v -> confirmDelete());

        viewModel.getSaveSuccess().observe(getViewLifecycleOwner(), success -> {
            if (Boolean.TRUE.equals(success)) {
                Navigation.findNavController(requireView()).navigateUp();
            }
        });

        viewModel.getDeleteSuccess().observe(getViewLifecycleOwner(), success -> {
            if (Boolean.TRUE.equals(success)) {
                Navigation.findNavController(requireView()).navigateUp();
            }
        });
    }

    private void updateCategorySpinner(TransactionType type) {
        int arrayResId = (type == TransactionType.INCOME) ? R.array.income_categories : R.array.expense_categories;
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(requireContext(),
                arrayResId, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerCategory.setAdapter(adapter);
    }

    private void updateDateDisplay() {
        binding.etDate.setText(DateUtils.formatDate(selectedDate));
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(selectedDate);
        DatePickerDialog dialog = new DatePickerDialog(requireContext(),
                (view, year, month, dayOfMonth) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(year, month, dayOfMonth);
                    selectedDate = selected.getTimeInMillis();
                    updateDateDisplay();
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void populateFields(Transaction transaction) {
        binding.etTitle.setText(transaction.getTitle());
        binding.etAmount.setText(String.valueOf(transaction.getAmount()));
        binding.etNote.setText(transaction.getNote());
        selectedDate = transaction.getDate();
        updateDateDisplay();

        if (transaction.getType() == TransactionType.INCOME) {
            binding.rbIncome.setChecked(true);
        } else {
            binding.rbExpense.setChecked(true);
        }

        String category = transaction.getCategory();
        ArrayAdapter adapter = (ArrayAdapter) binding.spinnerCategory.getAdapter();
        if (adapter != null) {
            int pos = adapter.getPosition(category);
            if (pos >= 0) {
                binding.spinnerCategory.setSelection(pos);
            }
        }
    }

    private void saveTransaction() {
        String title = binding.etTitle.getText() != null ? binding.etTitle.getText().toString() : "";
        String amountStr = binding.etAmount.getText() != null ? binding.etAmount.getText().toString() : "";
        String note = binding.etNote.getText() != null ? binding.etNote.getText().toString() : "";
        TransactionType type = binding.rbIncome.isChecked() ? TransactionType.INCOME : TransactionType.EXPENSE;
        String category = binding.spinnerCategory.getSelectedItem() != null ? binding.spinnerCategory.getSelectedItem().toString() : "";

        boolean success = viewModel.saveTransaction(transactionId, title, amountStr, type, category, selectedDate, note);
        if (!success) {
            Toast.makeText(requireContext(), "Please fill in title and a valid amount (> 0)", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Transaction")
                .setMessage("Are you sure you want to delete this transaction?")
                .setPositiveButton("Delete", (dialog, which) -> viewModel.deleteTransaction(currentTransaction))
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
