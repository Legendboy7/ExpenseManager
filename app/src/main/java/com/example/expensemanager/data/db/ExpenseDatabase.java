package com.example.expensemanager.data.db;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.expensemanager.data.dao.BudgetDao;
import com.example.expensemanager.data.dao.TransactionDao;
import com.example.expensemanager.data.entity.Budget;
import com.example.expensemanager.data.entity.Transaction;
import com.example.expensemanager.utils.DateUtils;
import com.example.expensemanager.utils.TransactionType;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {Transaction.class, Budget.class}, version = 1, exportSchema = false)
@TypeConverters({Converters.class})
public abstract class ExpenseDatabase extends RoomDatabase {

    private static volatile ExpenseDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public abstract TransactionDao transactionDao();
    public abstract BudgetDao budgetDao();

    public static ExpenseDatabase getInstance(final Context context) {
        if (INSTANCE == null) {
            synchronized (ExpenseDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    ExpenseDatabase.class, "expense_database")
                            .addCallback(roomCallback)
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    private static final RoomDatabase.Callback roomCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            databaseWriteExecutor.execute(() -> {
                TransactionDao dao = INSTANCE.transactionDao();
                long now = System.currentTimeMillis();
                long yesterday = now - 86400000L;
                long twoDaysAgo = now - 172800000L;

                dao.insert(new Transaction("Salary", 3500.00, TransactionType.INCOME, "Salary", now, "Monthly Salary"));
                dao.insert(new Transaction("Groceries", 150.50, TransactionType.EXPENSE, "Food", now, "Supermarket shopping"));
                dao.insert(new Transaction("Gasoline", 45.00, TransactionType.EXPENSE, "Transport", yesterday, "Car fuel"));
                dao.insert(new Transaction("Electricity Bill", 120.00, TransactionType.EXPENSE, "Utilities", twoDaysAgo, "Monthly utility bill"));
                dao.insert(new Transaction("Movie Tickets", 30.00, TransactionType.EXPENSE, "Entertainment", twoDaysAgo, "Weekend movie"));

                BudgetDao budgetDao = INSTANCE.budgetDao();
                String currentMonth = DateUtils.getCurrentMonthKey();
                budgetDao.insertOrUpdate(new Budget("Food", 500.00, currentMonth));
                budgetDao.insertOrUpdate(new Budget("Transport", 200.00, currentMonth));
                budgetDao.insertOrUpdate(new Budget("Utilities", 300.00, currentMonth));
                budgetDao.insertOrUpdate(new Budget("Entertainment", 150.00, currentMonth));
                budgetDao.insertOrUpdate(new Budget("Shopping", 400.00, currentMonth));
            });
        }
    };
}
