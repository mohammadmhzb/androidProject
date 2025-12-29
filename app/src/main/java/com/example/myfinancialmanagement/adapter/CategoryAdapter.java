package com.example.myfinancialmanagement.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.myfinancialmanagement.R;
import com.example.myfinancialmanagement.data.model.Category;
import com.example.myfinancialmanagement.viewmodel.TransactionViewModel;

import java.util.List;

public class CategoryAdapter extends ArrayAdapter<Category> {

    private final TransactionViewModel viewModel;

    public CategoryAdapter(@NonNull Context context, @NonNull List<Category> categories, TransactionViewModel viewModel) {
        super(context, 0, categories);
        this.viewModel = viewModel;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        Category category = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_category, parent, false);
        }

        TextView tvCategoryName = convertView.findViewById(R.id.tvCategoryName);
        ImageButton btnDeleteCategory = convertView.findViewById(R.id.btnDeleteCategory);

        tvCategoryName.setText(category != null ? category.name : "");

        btnDeleteCategory.setOnClickListener(v -> {
            if (category != null) {
                viewModel.deleteCategoryAndResetTransactions(category);
            }
        });

        return convertView;
    }
}
