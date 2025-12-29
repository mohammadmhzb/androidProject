package com.example.myfinancialmanagement.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myfinancialmanagement.R;
import com.example.myfinancialmanagement.adapter.TransactionAdapter;
import com.example.myfinancialmanagement.data.model.DbTransaction;
import com.example.myfinancialmanagement.TransactionMapper;
import com.example.myfinancialmanagement.viewmodel.TransactionViewModel;

import java.util.ArrayList;

public class TransactionListActivity extends AppCompatActivity {

    private Spinner spFilterType;
    private RecyclerView rvTransactions;
    private TransactionAdapter adapter;
    private ArrayList<DbTransaction> filteredDbTransactions = new ArrayList<>();
    private ArrayList<DbTransaction> allDbTransactions = new ArrayList<>();
    private String[] filterOptions = {"All", "Income", "Expense"};

    private TransactionViewModel transactionViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.third_activity);

        spFilterType = findViewById(R.id.spFilterType);
        rvTransactions = findViewById(R.id.rvTransactions);

        setupRecyclerView();
        setupSpinner();

        transactionViewModel = new ViewModelProvider(this).get(TransactionViewModel.class);
        transactionViewModel.getAllTransactions().observe(this, transactions -> {
            allDbTransactions.clear();
            if (transactions != null) allDbTransactions.addAll(transactions);
            filterTransactions(spFilterType.getSelectedItem().toString());
        });
    }

    private void setupRecyclerView() {
        rvTransactions.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TransactionAdapter(filteredDbTransactions, new TransactionAdapter.OnItemClickListener() {
            @Override
            public void onEdit(int position) {
                editTransaction(position);
            }

            @Override
            public void onDelete(int position) {
                confirmAndDeleteTransaction(position);
            }
        });
        rvTransactions.setAdapter(adapter);
        rvTransactions.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
    }

    private void setupSpinner() {
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, filterOptions);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFilterType.setAdapter(spinnerAdapter);

        spFilterType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filterTransactions(filterOptions[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                filterTransactions("All");
            }
        });
    }

    private void filterTransactions(String type) {
        filteredDbTransactions.clear();
        if ("All".equalsIgnoreCase(type)) {
            filteredDbTransactions.addAll(allDbTransactions);
        } else {
            for (DbTransaction t : allDbTransactions) {
                DbTransaction uiDbTransaction = TransactionMapper.toUI(t, ""); // categoryName optional
                if (uiDbTransaction.getType().equalsIgnoreCase(type)) {
                    filteredDbTransactions.add(t);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void editTransaction(int position) {
        DbTransaction dbTransactionToEdit = filteredDbTransactions.get(position);
        Intent intent = new Intent(TransactionListActivity.this, AddTransactionActivity.class);
        intent.putExtra("transaction", dbTransactionToEdit);
        startActivity(intent);
    }

    private void confirmAndDeleteTransaction(int position) {
        new AlertDialog.Builder(this)
                .setTitle("پاک کردن تراکنش")
                .setMessage("آیا از حذف تراکنش اطمینان دارید؟")
                .setPositiveButton("بله", (dialog, which) -> {
                    DbTransaction toRemove = filteredDbTransactions.get(position);
                    transactionViewModel.delete(toRemove);
                    Toast.makeText(TransactionListActivity.this, "حذف شذ", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("خیر", null)
                .show();
    }
}
