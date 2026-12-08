package com.example.expensemanager.ui.reports;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.expensemanager.data.model.CategorySum;
import com.example.expensemanager.data.repository.ExpenseRepository;
import com.example.expensemanager.utils.DateUtils;
import com.example.expensemanager.utils.TransactionType;

import java.util.Calendar;
import java.util.List;

public class ReportsViewModel extends AndroidViewModel {

    private final ExpenseRepository repository;
    private final Calendar currentCalendar = Calendar.getInstance();
    private final MutableLiveData<String> monthYearTitle = new MutableLiveData<>();
    private final MutableLiveData<TransactionType> reportType = new MutableLiveData<>(TransactionType.EXPENSE);

    private final MediatorLiveData<List<CategorySum>> categorySummary = new MediatorLiveData<>();
    private final MediatorLiveData<Double> totalReportAmount = new MediatorLiveData<>();

    private LiveData<List<CategorySum>> currentSummarySource;
    private LiveData<Double> currentTotalSource;

    public ReportsViewModel(@NonNull Application application) {
        super(application);
        repository = new ExpenseRepository(application);

        categorySummary.addSource(reportType, type -> updateMonthData());
        totalReportAmount.addSource(reportType, type -> updateMonthData());

        updateMonthData();
    }

    public void nextMonth() {
        currentCalendar.add(Calendar.MONTH, 1);
        updateMonthData();
    }

    public void previousMonth() {
        currentCalendar.add(Calendar.MONTH, -1);
        updateMonthData();
    }

    public void setReportType(TransactionType type) {
        if (reportType.getValue() != type) {
            reportType.setValue(type);
        }
    }

    private void updateMonthData() {
        monthYearTitle.setValue(DateUtils.formatMonthYear(currentCalendar.getTimeInMillis()));

        long start = DateUtils.getStartOfMonth(currentCalendar);
        long end = DateUtils.getEndOfMonth(currentCalendar);
        TransactionType type = reportType.getValue();

        if (currentSummarySource != null) {
            categorySummary.removeSource(currentSummarySource);
        }
        if (currentTotalSource != null) {
            totalReportAmount.removeSource(currentTotalSource);
        }

        currentSummarySource = repository.getCategorySummaryInDateRange(type, start, end);
        currentTotalSource = repository.getTotalByTypeInDateRange(type, start, end);

        categorySummary.addSource(currentSummarySource, categorySummary::setValue);
        totalReportAmount.addSource(currentTotalSource, totalReportAmount::setValue);
    }

    public LiveData<String> getMonthYearTitle() { return monthYearTitle; }
    public LiveData<TransactionType> getReportType() { return reportType; }
    public LiveData<List<CategorySum>> getCategorySummary() { return categorySummary; }
    public LiveData<Double> getTotalReportAmount() { return totalReportAmount; }
}
