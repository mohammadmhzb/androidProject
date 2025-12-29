package com.example.myfinancialmanagement.view;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.example.myfinancialmanagement.R;
import com.example.myfinancialmanagement.adapter.CategoryAdapter;
import com.example.myfinancialmanagement.data.model.Category;
import com.example.myfinancialmanagement.viewmodel.TransactionViewModel;

import java.util.ArrayList;
import java.util.List;

public class AddCategoryActivity extends AppCompatActivity {

    private EditText etCategoryName;
    private Button btnAddCategory, btnCancel, btnClearAll;
    private ListView lvCategories;
    private ArrayList<Category> categoryList = new ArrayList<>();
    private CategoryAdapter adapter;

    private TransactionViewModel transactionViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_category);

        initViews();
        transactionViewModel = new ViewModelProvider(this).get(TransactionViewModel.class);

        observeCategories();
        setupAdapter();
        setupListeners();
    }

    private void initViews() {
        etCategoryName = findViewById(R.id.etCategoryName);
        btnAddCategory = findViewById(R.id.btnAddCategory);
        btnCancel = findViewById(R.id.btnCancel);
        btnClearAll = findViewById(R.id.btnClearAll);
        lvCategories = findViewById(R.id.lvCategories);
    }

    private void observeCategories() {
        transactionViewModel.getAllCategories().observe(this, new Observer<List<Category>>() {
            @Override
            public void onChanged(List<Category> categories) {
                categoryList.clear();
                if (categories != null) categoryList.addAll(categories);
                if (adapter != null) adapter.notifyDataSetChanged();
            }
        });
    }

    private void setupAdapter() {
        adapter = new CategoryAdapter(this, categoryList, transactionViewModel);
        lvCategories.setAdapter(adapter);
    }

    private void setupListeners() {
        btnAddCategory.setOnClickListener(v -> {
            String name = etCategoryName.getText() != null ? etCategoryName.getText().toString().trim() : "";
            if (name.isEmpty()) {
                Toast.makeText(this, "نام کتگوری را وارد کنید", Toast.LENGTH_SHORT).show();
                return;
            }

            for (Category c : categoryList) {
                if (c.name.equalsIgnoreCase(name)) {
                    Toast.makeText(this, "دسته بندی تکراری است", Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            Category newCategory = new Category(name);
            transactionViewModel.insertCategory(newCategory);
            etCategoryName.setText("");
            Toast.makeText(this, "دسته بندی اضافه شد", Toast.LENGTH_SHORT).show();
        });

        btnCancel.setOnClickListener(v -> finish());

        btnClearAll.setOnClickListener(v -> {
            if (categoryList.isEmpty()) {
                Toast.makeText(this, "دسته بندی برای پاک شدن وحود ندارد", Toast.LENGTH_SHORT).show();
                return;
            }
            for (Category c : new ArrayList<>(categoryList)) {
                transactionViewModel.deleteCategory(c);
            }
            Toast.makeText(this, "دسته بندی ها پاک شد", Toast.LENGTH_SHORT).show();
        });
    }
}