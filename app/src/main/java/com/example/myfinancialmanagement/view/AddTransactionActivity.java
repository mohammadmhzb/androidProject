package com.example.myfinancialmanagement.view;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.example.myfinancialmanagement.R;
import com.example.myfinancialmanagement.data.model.Category;
import com.example.myfinancialmanagement.data.model.DbTransaction;
import com.example.myfinancialmanagement.viewmodel.TransactionViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class AddTransactionActivity extends AppCompatActivity {

    private static final int ADD_CATEGORY_REQUEST = 100;

    private TextInputEditText etTitle, etAmount, etDescription, etDate;
    private RadioGroup rgType;
    private Spinner spCategory;
    private MaterialButton btnSave;
    private FrameLayout btnAddCategory;

    private ArrayList<Category> categoryList = new ArrayList<>();
    private DbTransaction editingDbTransaction = null;

    private TransactionViewModel transactionViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.second_activity);

        initViews();
        setupDatePicker();

        transactionViewModel = new ViewModelProvider(this).get(TransactionViewModel.class);

        observeCategories();
        setupAddCategoryClick();

        DbTransaction receivedDbTransaction = (DbTransaction) getIntent().getSerializableExtra("transaction");
        if (receivedDbTransaction != null) {
            editingDbTransaction = receivedDbTransaction;
            populateFields(receivedDbTransaction);
        }

        setupSaveButton();
    }

    private void initViews() {
        etTitle = findViewById(R.id.etTitle);
        etAmount = findViewById(R.id.etAmount);
        etDescription = findViewById(R.id.etDescription);
        etDate = findViewById(R.id.etDate);
        rgType = findViewById(R.id.rgType);
        spCategory = findViewById(R.id.spCategory);
        btnSave = findViewById(R.id.btnSave);
        btnAddCategory = findViewById(R.id.btnAddCategory);
    }

    private void observeCategories() {
        transactionViewModel.getAllCategories().observe(this, new Observer<List<Category>>() {
            @Override
            public void onChanged(List<Category> categories) {
                categoryList.clear();
                if (categories != null) categoryList.addAll(categories);
                updateCategorySpinnerSelection();
            }
        });
    }

    private void setupAddCategoryClick() {
        btnAddCategory.setOnClickListener(v -> {
            startActivityForResult(new Intent(this, AddCategoryActivity.class), ADD_CATEGORY_REQUEST);
        });
    }

    private void updateCategorySpinnerSelection() {
        ArrayAdapter<Category> adapter = new ArrayAdapter<Category>(this, android.R.layout.simple_spinner_item, categoryList) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView text = (TextView) super.getView(position, convertView, parent);
                text.setTextColor(ContextCompat.getColor(AddTransactionActivity.this, android.R.color.primary_text_light));
                if (position >= 0 && position < categoryList.size()) {
                    text.setText(categoryList.get(position).name);
                }
                return text;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                TextView text = (TextView) super.getDropDownView(position, convertView, parent);
                text.setTextColor(ContextCompat.getColor(AddTransactionActivity.this, android.R.color.primary_text_dark));
                if (position >= 0 && position < categoryList.size()) {
                    text.setText(categoryList.get(position).name);
                }
                return text;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(adapter);

        if (editingDbTransaction != null && editingDbTransaction.categoryId != null) {
            for (int i = 0; i < categoryList.size(); i++) {
                if (categoryList.get(i).id == editingDbTransaction.categoryId) {
                    spCategory.setSelection(i);
                    spCategory.setEnabled(true);
                    return;
                }
            }
            spCategory.setSelection(-1);
        }

        spCategory.setEnabled(!categoryList.isEmpty());
    }

    private void populateFields(DbTransaction dbTransaction) {
        etTitle.setText(dbTransaction.title);
        etAmount.setText(String.valueOf(dbTransaction.amount));
        etDescription.setText(dbTransaction.description);
        etDate.setText(dbTransaction.date);
        rgType.check("Income".equalsIgnoreCase(dbTransaction.type) ? R.id.rbIncome : R.id.rbExpense);
    }

    private void setupSaveButton() {
        btnSave.setOnClickListener(v -> {
            if (!validateInput()) return;

            String title = etTitle.getText().toString().trim();
            double amount = Double.parseDouble(etAmount.getText().toString().trim());
            String description = etDescription.getText().toString().trim();
            String date = etDate.getText().toString().trim();
            String type = rgType.getCheckedRadioButtonId() == R.id.rbIncome ? "Income" : "Expense";

            Long categoryId = null;
            if (spCategory.isEnabled() && spCategory.getSelectedItemPosition() >= 0) {
                categoryId = categoryList.get(spCategory.getSelectedItemPosition()).id;
            }

            if (editingDbTransaction != null) {
                editingDbTransaction.title = title;
                editingDbTransaction.amount = amount;
                editingDbTransaction.description = description;
                editingDbTransaction.date = date;
                editingDbTransaction.type = type;
                editingDbTransaction.categoryId = categoryId;
                editingDbTransaction.isUserCreated = true;
                transactionViewModel.update(editingDbTransaction);
                Toast.makeText(this, "تراکنش با موفقیت آپدیت شد", Toast.LENGTH_SHORT).show();
            } else {
                transactionViewModel.insert(new DbTransaction(title, amount, description, date, type, categoryId, true));
                Toast.makeText(this, "تراکنش با موفقیت اضاقه شد", Toast.LENGTH_SHORT).show();
            }
            finish();
        });
    }

    private void setupDatePicker() {
        etDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog dialog = new DatePickerDialog(
                    this,
                    (view, y, m, d) -> etDate.setText(String.format("%02d/%02d/%04d", d, m + 1, y)),
                    year, month, day
            );
            dialog.getDatePicker().setMaxDate(calendar.getTimeInMillis());
            dialog.show();
        });

        Calendar calendar = Calendar.getInstance();
        etDate.setText(String.format("%02d/%02d/%04d",
                calendar.get(Calendar.DAY_OF_MONTH),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.YEAR)));
    }

    private boolean validateInput() {
        String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        String amountStr = etAmount.getText() != null ? etAmount.getText().toString().trim() : "";
        int selectedId = rgType.getCheckedRadioButtonId();
        String date = etDate.getText() != null ? etDate.getText().toString().trim() : "";

        if (title.isEmpty() || amountStr.isEmpty() || selectedId == -1 || date.isEmpty()) {
            Toast.makeText(this, "فیلد های اجباری را پر کنید", Toast.LENGTH_SHORT).show();
            return false;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                Toast.makeText(this, "مبلغ باید بزرگتر مساوی صفر باشد", Toast.LENGTH_SHORT).show();
                return false;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "مبلغ نامعتبر", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
    }
}
