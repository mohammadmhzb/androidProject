package com.example.myfinancialmanagement.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.myfinancialmanagement.data.model.Category;
import com.example.myfinancialmanagement.data.model.DbTransaction;
import com.example.myfinancialmanagement.repository.AppRepository;
import com.example.myfinancialmanagement.repository.TransactionRepository;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TransactionViewModel extends AndroidViewModel {

    private final TransactionRepository transactionRepository;
    private final AppRepository appRepository;
    private final LiveData<List<DbTransaction>> allTransactions;
    private final LiveData<List<Category>> allCategories;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public TransactionViewModel(@NonNull Application application) {
        super(application);
        transactionRepository = new TransactionRepository(application);
        appRepository = new AppRepository(application);
        allTransactions = transactionRepository.getAllTransactions();
        allCategories = appRepository.getAllCategories();
    }

    public LiveData<List<DbTransaction>> getAllTransactions() {
        return allTransactions;
    }

    public void insert(DbTransaction dbTransaction) {
        transactionRepository.insert(dbTransaction);
    }

    public void update(DbTransaction dbTransaction) {
        transactionRepository.update(dbTransaction);
    }

    public void delete(DbTransaction dbTransaction) {
        transactionRepository.delete(dbTransaction);
    }


    public LiveData<List<Category>> getAllCategories() {
        return allCategories;
    }

    public void insertCategory(Category category) {
        appRepository.insertCategory(category);
    }

    public void updateCategory(Category category) {
        appRepository.updateCategory(category);
    }

    public void deleteCategory(Category category) {
        appRepository.deleteCategory(category);
    }

    public void deleteCategoryAndResetTransactions(Category category) {
        executor.execute(() -> {
            List<DbTransaction> relatedDbTransactions = transactionRepository.getTransactionsByCategoryId(category.id);
            for (DbTransaction t : relatedDbTransactions) {
                t.categoryId = null;
                transactionRepository.update(t);
            }
            appRepository.deleteCategory(category);
        });
    }
}
