package com.example.expensemanager.ui.budget;

import android.os.Bundle;
import android.text.TextUtils;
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
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.expensemanager.R;
import com.example.expensemanager.data.entity.Budget;
import com.example.expensemanager.databinding.DialogSetBudgetBinding;
import com.example.expensemanager.databinding.FragmentBudgetBinding;
import com.example.expensemanager.ui.adapter.BudgetAdapter;

public class BudgetFragment extends Fragment {

    private FragmentBudgetBinding binding;
    private BudgetViewModel viewModel;
    private BudgetAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBudgetBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(BudgetViewModel.class);

        adapter = new BudgetAdapter(budget -> showSetBudgetDialog(budget));
        binding.rvBudgets.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvBudgets.setAdapter(adapter);

        binding.btnSetBudget.setOnClickListener(v -> showSetBudgetDialog(null));

        viewModel.getMonthlyBudgets().observe(getViewLifecycleOwner(), budgets -> {
            if (budgets == null || budgets.isEmpty()) {
                binding.tvEmptyState.setVisibility(View.VISIBLE);
                binding.rvBudgets.setVisibility(View.GONE);
            } else {
                binding.tvEmptyState.setVisibility(View.GONE);
                binding.rvBudgets.setVisibility(View.VISIBLE);
                adapter.setBudgets(budgets, viewModel.getCategorySpendingMap().getValue());
            }
        });

        viewModel.getCategorySpendingMap().observe(getViewLifecycleOwner(), spendingMap ->
                adapter.setBudgets(viewModel.getMonthlyBudgets().getValue(), spendingMap));
    }

    private void showSetBudgetDialog(@Nullable Budget existingBudget) {
        DialogSetBudgetBinding dialogBinding = DialogSetBudgetBinding.inflate(getLayoutInflater());

        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(requireContext(),
                R.array.expense_categories, android.R.layout.simple_spinner_item);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        dialogBinding.spinnerBudgetCategory.setAdapter(categoryAdapter);

        if (existingBudget != null) {
            int pos = categoryAdapter.getPosition(existingBudget.getCategory());
            if (pos >= 0) {
                dialogBinding.spinnerBudgetCategory.setSelection(pos);
            }
            dialogBinding.etBudgetLimit.setText(String.valueOf(existingBudget.getMonthlyLimit()));
        }

        new AlertDialog.Builder(requireContext())
                .setView(dialogBinding.getRoot())
                .setPositiveButton("Save", (dialog, which) -> {
                    String category = dialogBinding.spinnerBudgetCategory.getSelectedItem() != null
                            ? dialogBinding.spinnerBudgetCategory.getSelectedItem().toString() : "";
                    String limitStr = dialogBinding.etBudgetLimit.getText() != null
                            ? dialogBinding.etBudgetLimit.getText().toString() : "";

                    if (TextUtils.isEmpty(category) || TextUtils.isEmpty(limitStr)) {
                        Toast.makeText(requireContext(), "Please select category and enter a valid limit", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    try {
                        double limit = Double.parseDouble(limitStr);
                        if (limit <= 0) {
                            Toast.makeText(requireContext(), "Limit must be greater than 0", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        viewModel.saveBudget(category, limit);
                    } catch (NumberFormatException e) {
                        Toast.makeText(requireContext(), "Invalid number format", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
