package com.example.expensemanager.ui.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.expensemanager.R;
import com.example.expensemanager.databinding.FragmentDashboardBinding;
import com.example.expensemanager.ui.adapter.TransactionAdapter;
import com.example.expensemanager.utils.CurrencyUtils;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private DashboardViewModel viewModel;
    private TransactionAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);

        adapter = new TransactionAdapter(transaction -> {
            Bundle args = new Bundle();
            args.putInt("transactionId", transaction.getId());
            Navigation.findNavController(requireView()).navigate(R.id.action_dashboard_to_addEdit, args);
        });

        binding.rvRecentTransactions.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRecentTransactions.setAdapter(adapter);

        viewModel.getTotalBalance().observe(getViewLifecycleOwner(), balance -> {
            double val = balance != null ? balance : 0.0;
            binding.tvTotalBalance.setText(CurrencyUtils.formatCurrency(val));
        });

        viewModel.getTotalIncome().observe(getViewLifecycleOwner(), income -> {
            double val = income != null ? income : 0.0;
            binding.tvTotalIncome.setText("+" + CurrencyUtils.formatCurrency(val));
        });

        viewModel.getTotalExpense().observe(getViewLifecycleOwner(), expense -> {
            double val = expense != null ? expense : 0.0;
            binding.tvTotalExpense.setText("-" + CurrencyUtils.formatCurrency(val));
        });

        viewModel.getRecentTransactions().observe(getViewLifecycleOwner(), transactions -> {
            if (transactions == null || transactions.isEmpty()) {
                binding.tvEmptyState.setVisibility(View.VISIBLE);
                binding.rvRecentTransactions.setVisibility(View.GONE);
            } else {
                binding.tvEmptyState.setVisibility(View.GONE);
                binding.rvRecentTransactions.setVisibility(View.VISIBLE);
                adapter.submitList(transactions);
            }
        });

        binding.fabAddTransaction.setOnClickListener(v ->
                Navigation.findNavController(requireView()).navigate(R.id.action_dashboard_to_addEdit));

        binding.btnViewAll.setOnClickListener(v -> {
            BottomNavigationView bottomNav = requireActivity().findViewById(R.id.bottomNavigation);
            if (bottomNav != null) {
                bottomNav.setSelectedItemId(R.id.historyFragment);
            } else {
                Navigation.findNavController(requireView()).navigate(R.id.action_dashboard_to_history);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
