package com.example.expensemanager.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensemanager.data.model.CategorySum;
import com.example.expensemanager.databinding.ItemCategoryReportBinding;
import com.example.expensemanager.utils.CurrencyUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CategoryReportAdapter extends RecyclerView.Adapter<CategoryReportAdapter.ReportViewHolder> {

    private List<CategorySum> categorySums = new ArrayList<>();
    private double grandTotal = 0.0;

    public void setCategorySums(List<CategorySum> list, double total) {
        this.categorySums = list != null ? list : new ArrayList<>();
        this.grandTotal = total;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCategoryReportBinding binding = ItemCategoryReportBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ReportViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
        holder.bind(categorySums.get(position));
    }

    @Override
    public int getItemCount() {
        return categorySums.size();
    }

    class ReportViewHolder extends RecyclerView.ViewHolder {
        private final ItemCategoryReportBinding binding;

        public ReportViewHolder(@NonNull ItemCategoryReportBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(CategorySum item) {
            binding.tvCategoryName.setText(item.getCategory());
            binding.tvCategoryTotal.setText(CurrencyUtils.formatCurrency(item.getTotalAmount()));

            int percentage = (grandTotal > 0) ? (int) Math.round((item.getTotalAmount() / grandTotal) * 100) : 0;
            binding.progressCategory.setProgress(percentage);
            binding.tvPercentage.setText(String.format(Locale.getDefault(), "%d%%", percentage));
        }
    }
}
