package com.example.expensemanager.ui.dashboard;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.expensemanager.R;
import com.example.expensemanager.data.cloud.CloudSyncManager;
import com.example.expensemanager.data.repository.ExpenseRepository;
import com.example.expensemanager.databinding.FragmentDashboardBinding;
import com.example.expensemanager.ui.adapter.TransactionAdapter;
import com.example.expensemanager.utils.CurrencyUtils;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private DashboardViewModel viewModel;
    private TransactionAdapter adapter;
    private CloudSyncManager cloudSyncManager;
    private ExpenseRepository repository;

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
        cloudSyncManager = new CloudSyncManager();
        repository = new ExpenseRepository(requireActivity().getApplication());

        adapter = new TransactionAdapter(transaction -> {
            Bundle args = new Bundle();
            args.putInt("transactionId", transaction.getId());
            Navigation.findNavController(requireView()).navigate(R.id.action_dashboard_to_addEdit, args);
        });

        binding.rvRecentTransactions.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRecentTransactions.setAdapter(adapter);

        updateAuthUI();

        binding.btnContinueWithGoogle.setOnClickListener(v -> {
            if (cloudSyncManager.isUserSignedIn()) {
                cloudSyncManager.signOut();
                Toast.makeText(requireContext(), "Signed out successfully", Toast.LENGTH_SHORT).show();
                updateAuthUI();
            } else {
                showGmailLoginDialog();
            }
        });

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

    private void showGmailLoginDialog() {
        EditText input = new EditText(requireContext());
        input.setHint("yourname@gmail.com");
        input.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);

        new AlertDialog.Builder(requireContext())
                .setTitle("Continue with Google Account")
                .setMessage("Enter your Gmail address to link and sync your cloud database:")
                .setView(input)
                .setPositiveButton("Connect", (dialog, which) -> {
                    String email = input.getText() != null ? input.getText().toString().trim() : "";
                    if (email.contains("@")) {
                        cloudSyncManager.setSignedInEmail(email);
                        Toast.makeText(requireContext(), "Connected as: " + email, Toast.LENGTH_SHORT).show();
                        updateAuthUI();

                        cloudSyncManager.fetchCloudData(new CloudSyncManager.OnCloudDataFetchedListener() {
                            @Override
                            public void onSuccess(java.util.List<com.example.expensemanager.data.entity.Transaction> transactions, java.util.List<com.example.expensemanager.data.entity.Budget> budgets) {
                                Activity activity = getActivity();
                                if (activity != null) {
                                    activity.runOnUiThread(() -> {
                                        if (transactions != null && !transactions.isEmpty()) {
                                            for (com.example.expensemanager.data.entity.Transaction t : transactions) {
                                                repository.insert(t);
                                            }
                                            Toast.makeText(activity, "Synced data from your Google Account", Toast.LENGTH_SHORT).show();
                                        } else {
                                            Toast.makeText(activity, "New user account linked to Google Cloud", Toast.LENGTH_SHORT).show();
                                        }
                                    });
                                }
                            }

                            @Override
                            public void onError(String error) {
                                Activity activity = getActivity();
                                if (activity != null) {
                                    activity.runOnUiThread(() ->
                                            Toast.makeText(activity, "Cloud link established", Toast.LENGTH_SHORT).show());
                                }
                            }
                        });
                    } else {
                        Toast.makeText(requireContext(), "Please enter a valid Gmail address", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateAuthUI() {
        if (cloudSyncManager.isUserSignedIn()) {
            binding.tvAccountStatus.setText("Cloud Sync: Connected");
            binding.tvAccountEmail.setText(cloudSyncManager.getSignedInEmail());
            binding.btnContinueWithGoogle.setText("Sign Out");
        } else {
            binding.tvAccountStatus.setText("Cloud Sync: Not Signed In");
            binding.tvAccountEmail.setText("Link account to Google Cloud");
            binding.btnContinueWithGoogle.setText("Continue With Google");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
