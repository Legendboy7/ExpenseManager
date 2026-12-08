package com.example.expensemanager.data.cloud;

import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import com.example.expensemanager.data.entity.Transaction;
import com.example.expensemanager.data.entity.Budget;
import com.example.expensemanager.utils.TransactionType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CloudSyncManager {

    private static final String TAG = "CloudSyncManager";
    private final FirebaseAuth firebaseAuth;
    private final FirebaseFirestore firestore;
    private static String signedInEmail = null;

    public CloudSyncManager() {
        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
    }

    public boolean isUserSignedIn() {
        return signedInEmail != null || firebaseAuth.getCurrentUser() != null;
    }

    public String getSignedInEmail() {
        if (signedInEmail != null) return signedInEmail;
        if (firebaseAuth.getCurrentUser() != null && firebaseAuth.getCurrentUser().getEmail() != null) {
            return firebaseAuth.getCurrentUser().getEmail();
        }
        return "Connected User";
    }

    public void setSignedInEmail(String email) {
        signedInEmail = email;
    }

    public void signOut() {
        signedInEmail = null;
        firebaseAuth.signOut();
    }

    public String getCurrentUid() {
        FirebaseUser user = firebaseAuth.getCurrentUser();
        if (user != null) return user.getUid();
        if (signedInEmail != null) return signedInEmail.replace(".", "_");
        return null;
    }

    public void uploadTransaction(Transaction transaction) {
        String uid = getCurrentUid();
        if (uid == null) return;

        Map<String, Object> data = new HashMap<>();
        data.put("title", transaction.getTitle());
        data.put("amount", transaction.getAmount());
        data.put("type", transaction.getType().name());
        data.put("category", transaction.getCategory());
        data.put("date", transaction.getDate());
        data.put("note", transaction.getNote());

        firestore.collection("users")
                .document(uid)
                .collection("transactions")
                .document(String.valueOf(transaction.getId()))
                .set(data)
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Transaction uploaded to cloud"))
                .addOnFailureListener(e -> Log.e(TAG, "Failed to upload transaction", e));
    }

    public void deleteCloudTransaction(int transactionId) {
        String uid = getCurrentUid();
        if (uid == null) return;

        firestore.collection("users")
                .document(uid)
                .collection("transactions")
                .document(String.valueOf(transactionId))
                .delete()
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Transaction deleted from cloud"))
                .addOnFailureListener(e -> Log.e(TAG, "Failed to delete cloud transaction", e));
    }

    public void uploadBudget(Budget budget) {
        String uid = getCurrentUid();
        if (uid == null) return;

        Map<String, Object> data = new HashMap<>();
        data.put("category", budget.getCategory());
        data.put("monthlyLimit", budget.getMonthlyLimit());
        data.put("monthYear", budget.getMonthYear());

        firestore.collection("users")
                .document(uid)
                .collection("budgets")
                .document(budget.getCategory() + "_" + budget.getMonthYear())
                .set(data)
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Budget uploaded to cloud"))
                .addOnFailureListener(e -> Log.e(TAG, "Failed to upload budget", e));
    }

    public void fetchCloudData(OnCloudDataFetchedListener listener) {
        String uid = getCurrentUid();
        if (uid == null) {
            if (listener != null) listener.onError("User not signed in");
            return;
        }

        List<Transaction> fetchedTransactions = new ArrayList<>();
        List<Budget> fetchedBudgets = new ArrayList<>();

        firestore.collection("users")
                .document(uid)
                .collection("transactions")
                .get()
                .addOnSuccessListener(transactionSnapshots -> {
                    for (QueryDocumentSnapshot doc : transactionSnapshots) {
                        try {
                            String title = doc.getString("title");
                            Double amount = doc.getDouble("amount");
                            String typeStr = doc.getString("type");
                            String category = doc.getString("category");
                            Long date = doc.getLong("date");
                            String note = doc.getString("note");

                            if (title != null && amount != null && typeStr != null && category != null && date != null) {
                                Transaction t = new Transaction(title, amount, TransactionType.valueOf(typeStr), category, date, note != null ? note : "");
                                fetchedTransactions.add(t);
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "Error parsing cloud transaction", e);
                        }
                    }

                    firestore.collection("users")
                            .document(uid)
                            .collection("budgets")
                            .get()
                            .addOnSuccessListener(budgetSnapshots -> {
                                for (QueryDocumentSnapshot doc : budgetSnapshots) {
                                    try {
                                        String category = doc.getString("category");
                                        Double limit = doc.getDouble("monthlyLimit");
                                        String monthYear = doc.getString("monthYear");

                                        if (category != null && limit != null && monthYear != null) {
                                            Budget b = new Budget(category, limit, monthYear);
                                            fetchedBudgets.add(b);
                                        }
                                    } catch (Exception e) {
                                        Log.e(TAG, "Error parsing cloud budget", e);
                                    }
                                }
                                if (listener != null) {
                                    listener.onSuccess(fetchedTransactions, fetchedBudgets);
                                }
                            })
                            .addOnFailureListener(e -> {
                                if (listener != null) listener.onError(e.getMessage());
                            });
                })
                .addOnFailureListener(e -> {
                    if (listener != null) listener.onError(e.getMessage());
                });
    }

    public interface OnCloudDataFetchedListener {
        void onSuccess(List<Transaction> transactions, List<Budget> budgets);
        void onError(String error);
    }
}
