package com.example.myfinancialmanagement.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;

import com.example.myfinancialmanagement.data.AppDatabase;
import com.example.myfinancialmanagement.data.model.DbTransaction;
import com.example.myfinancialmanagement.data.model.TransactionDao;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TransactionRepository {

    private final TransactionDao transactionDao;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    public TransactionRepository(Context context) {
        AppDatabase database = AppDatabase.getInstance(context);
        transactionDao = database.transactionDao();
    }

    public LiveData<List<DbTransaction>> getAllTransactions() {
        return transactionDao.getAllTransactions();
    }

    public void insert(DbTransaction dbTransaction) {
        executorService.execute(() -> transactionDao.insert(dbTransaction));
    }

    public void update(DbTransaction dbTransaction) {
        executorService.execute(() -> transactionDao.update(dbTransaction));
    }

    public void delete(DbTransaction dbTransaction) {
        executorService.execute(() -> transactionDao.delete(dbTransaction));
    }

    public List<DbTransaction> getTransactionsByCategoryId(long categoryId) {
        return transactionDao.getTransactionsByCategoryId(categoryId);
    }

    public void updateTransactions(List<DbTransaction> dbTransactions) {
        executorService.execute(() -> {
            for (DbTransaction t : dbTransactions) {
                transactionDao.update(t);
            }
        });
    }
}
