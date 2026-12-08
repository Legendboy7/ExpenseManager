package com.example.expensemanager.ui.reports;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.expensemanager.R;
import com.example.expensemanager.databinding.FragmentReportsBinding;
import com.example.expensemanager.ui.adapter.CategoryReportAdapter;
import com.example.expensemanager.utils.CurrencyUtils;
import com.example.expensemanager.utils.TransactionType;

public class ReportsFragment extends Fragment {

    private FragmentReportsBinding binding;
    private ReportsViewModel viewModel;
    private CategoryReportAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentReportsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(ReportsViewModel.class);

        adapter = new CategoryReportAdapter();
        binding.rvCategoryReports.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCategoryReports.setAdapter(adapter);

        binding.btnPrevMonth.setOnClickListener(v -> viewModel.previousMonth());
        binding.btnNextMonth.setOnClickListener(v -> viewModel.nextMonth());

        binding.rgReportType.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbReportIncome) {
                viewModel.setReportType(TransactionType.INCOME);
                binding.tvReportTotalLabel.setText("Total Income");
            } else {
                viewModel.setReportType(TransactionType.EXPENSE);
                binding.tvReportTotalLabel.setText("Total Expenses");
            }
        });

        viewModel.getMonthYearTitle().observe(getViewLifecycleOwner(), title -> binding.tvMonthYear.setText(title));

        viewModel.getTotalReportAmount().observe(getViewLifecycleOwner(), total -> {
            double amount = total != null ? total : 0.0;
            binding.tvReportTotalAmount.setText(CurrencyUtils.formatCurrency(amount));
        });

        viewModel.getCategorySummary().observe(getViewLifecycleOwner(), sums -> {
            Double totalObj = viewModel.getTotalReportAmount().getValue();
            double total = totalObj != null ? totalObj : 0.0;
            if (sums == null || sums.isEmpty()) {
                binding.tvEmptyState.setVisibility(View.VISIBLE);
                binding.rvCategoryReports.setVisibility(View.GONE);
            } else {
                binding.tvEmptyState.setVisibility(View.GONE);
                binding.rvCategoryReports.setVisibility(View.VISIBLE);
                adapter.setCategorySums(sums, total);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
