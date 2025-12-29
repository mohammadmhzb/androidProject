package com.example.myfinancialmanagement.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.myfinancialmanagement.R;
import com.example.myfinancialmanagement.data.model.DbTransaction;
import com.example.myfinancialmanagement.TransactionMapper;
import com.example.myfinancialmanagement.viewmodel.TransactionViewModel;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final int ADD_TRANSACTION_REQUEST = 1;
    private static final int VIEW_TRANSACTIONS_REQUEST = 2;
    private static final int ADD_CATEGORY_REQUEST = 3;

    private TextView tvBalance, tvIncome, tvExpense;
    private MaterialButton btnAddTransaction, btnAddCategory, btnViewTransactions, btnViewReports;

    private double totalIncome = 0;
    private double totalExpense = 0;

    private TransactionViewModel transactionViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Views
        tvBalance = findViewById(R.id.tvBalance);
        tvIncome = findViewById(R.id.tvIncome);
        tvExpense = findViewById(R.id.tvExpense);

        btnAddTransaction = findViewById(R.id.btnAddTransaction);
        btnAddCategory = findViewById(R.id.btnAddCategory);
        btnViewTransactions = findViewById(R.id.btnViewTransactions);
        btnViewReports = findViewById(R.id.btnViewReports);

        // ViewModel
        transactionViewModel = new ViewModelProvider(this).get(TransactionViewModel.class);

        // Observe LiveData از DBTransaction
        transactionViewModel.getAllTransactions().observe(this, this::recalculateSummary);

        // Click Listeners
        btnAddTransaction.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddTransactionActivity.class);
            startActivityForResult(intent, ADD_TRANSACTION_REQUEST);
        });

        btnAddCategory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddCategoryActivity.class);
            startActivityForResult(intent, ADD_CATEGORY_REQUEST);
        });

        btnViewTransactions.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, TransactionListActivity.class);
            startActivityForResult(intent, VIEW_TRANSACTIONS_REQUEST);
        });

        btnViewReports.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ReportActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && data != null) {
            if (requestCode == ADD_CATEGORY_REQUEST) {
                Toast.makeText(this, "دسته بندی با موفقیت اضافه شد", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void recalculateSummary(List<DbTransaction> dbTransactions) {
        totalIncome = 0;
        totalExpense = 0;

        for (DbTransaction dbTransaction : dbTransactions) {
            DbTransaction t = TransactionMapper.toUI(dbTransaction, "");
            if ("Income".equalsIgnoreCase(t.getType())) {
                totalIncome += t.getAmount();
            } else if ("Expense".equalsIgnoreCase(t.getType())) {
                totalExpense += t.getAmount();
            }
        }

        updateSummary();
    }

    private void updateSummary() {
        double balance = totalIncome - totalExpense;

        tvIncome.setText("درآمد : " + formatAmount(totalIncome));
        tvExpense.setText("هزینه :" + formatAmount(totalExpense));
        tvBalance.setText("موجودی :" + formatAmount(balance));
    }

    private String formatAmount(double amount) {
        if (amount == (long) amount) {
            return String.format("%d", (long) amount);
        } else {
            return String.format("%.2f", amount);
        }
    }
}
