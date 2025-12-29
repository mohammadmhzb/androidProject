package com.example.myfinancialmanagement.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;

import com.example.myfinancialmanagement.data.AppDatabase;
import com.example.myfinancialmanagement.data.model.Category;
import com.example.myfinancialmanagement.data.model.CategoryDao;
import com.example.myfinancialmanagement.data.model.DbTransaction;
import com.example.myfinancialmanagement.data.model.TransactionDao;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AppRepository {

    private final TransactionDao transactionDao;
    private final CategoryDao categoryDao;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    public AppRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        transactionDao = db.transactionDao();
        categoryDao = db.categoryDao();
    }

    public LiveData<List<DbTransaction>> getAllTransactions() {
        return transactionDao.getAllTransactions();
    }

    public void insertTransaction(DbTransaction dbTransaction) {
        executorService.execute(() -> transactionDao.insert(dbTransaction));
    }

    public void updateTransaction(DbTransaction dbTransaction) {
        executorService.execute(() -> transactionDao.update(dbTransaction));
    }

    public void deleteTransaction(DbTransaction dbTransaction) {
        executorService.execute(() -> transactionDao.delete(dbTransaction));
    }

    // ===== Category Methods =====
    public LiveData<List<Category>> getAllCategories() {
        return categoryDao.getAllCategories();
    }

    public LiveData<Category> getCategoryById(long id) {
        return categoryDao.getCategoryById(id);
    }

    public void insertCategory(Category category) {
        executorService.execute(() -> categoryDao.insert(category));
    }

    public void updateCategory(Category category) {
        executorService.execute(() -> categoryDao.update(category));
    }

    public void deleteCategory(Category category) {
        executorService.execute(() -> {
            if (category != null) {
                transactionDao.clearCategoryFromTransactions(category.id);
                categoryDao.delete(category);
            }
        });
    }
}
