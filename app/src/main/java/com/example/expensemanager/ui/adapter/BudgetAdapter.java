package com.example.expensemanager.ui.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensemanager.data.entity.Budget;
import com.example.expensemanager.databinding.ItemBudgetBinding;
import com.example.expensemanager.utils.CurrencyUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BudgetAdapter extends RecyclerView.Adapter<BudgetAdapter.BudgetViewHolder> {

    private List<Budget> budgetList = new ArrayList<>();
    private Map<String, Double> categorySpendingMap = new HashMap<>();
    private final OnBudgetClickListener listener;

    public interface OnBudgetClickListener {
        void onBudgetClick(Budget budget);
    }

    public BudgetAdapter(OnBudgetClickListener listener) {
        this.listener = listener;
    }

    public void setBudgets(List<Budget> budgets, Map<String, Double> spendingMap) {
        this.budgetList = budgets != null ? budgets : new ArrayList<>();
        this.categorySpendingMap = spendingMap != null ? spendingMap : new HashMap<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BudgetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemBudgetBinding binding = ItemBudgetBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new BudgetViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull BudgetViewHolder holder, int position) {
        holder.bind(budgetList.get(position));
    }

    @Override
    public int getItemCount() {
        return budgetList.size();
    }

    class BudgetViewHolder extends RecyclerView.ViewHolder {
        private final ItemBudgetBinding binding;

        public BudgetViewHolder(@NonNull ItemBudgetBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Budget budget) {
            binding.tvBudgetCategory.setText(budget.getCategory());

            Double spentVal = categorySpendingMap.get(budget.getCategory());
            double spent = spentVal != null ? spentVal : 0.0;
            double limit = budget.getMonthlyLimit();

            String spentLimitStr = "Spent: " + CurrencyUtils.formatCurrency(spent) +
                    " / Limit: " + CurrencyUtils.formatCurrency(limit);
            binding.tvSpentAndLimit.setText(spentLimitStr);

            double remaining = limit - spent;
            if (remaining >= 0) {
                binding.tvBudgetRemaining.setText(CurrencyUtils.formatCurrency(remaining) + " left");
                binding.tvBudgetRemaining.setTextColor(Color.parseColor("#2E7D32"));
                binding.tvBudgetWarning.setVisibility(View.GONE);
                binding.progressBudget.setIndicatorColor(Color.parseColor("#2E7D32"));
            } else {
                binding.tvBudgetRemaining.setText(CurrencyUtils.formatCurrency(Math.abs(remaining)) + " over");
                binding.tvBudgetRemaining.setTextColor(Color.parseColor("#C62828"));
                binding.tvBudgetWarning.setVisibility(View.VISIBLE);
                binding.progressBudget.setIndicatorColor(Color.parseColor("#C62828"));
            }

            int progress = (limit > 0) ? (int) Math.min(100, Math.round((spent / limit) * 100)) : 0;
            binding.progressBudget.setProgress(progress);

            itemView.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (listener != null && pos != RecyclerView.NO_POSITION) {
                    listener.onBudgetClick(budgetList.get(pos));
                }
            });
        }
    }
}
