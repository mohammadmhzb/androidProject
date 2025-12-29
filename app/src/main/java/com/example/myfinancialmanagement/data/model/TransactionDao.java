package com.example.myfinancialmanagement.data.model;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Update;
import androidx.room.Delete;
import androidx.room.Query;

import java.util.List;

@Dao
public interface TransactionDao {

    @Query("SELECT * FROM `transactions`")
    LiveData<List<DbTransaction>> getAllTransactions();

    @Insert
    void insert(DbTransaction dbTransaction);

    @Update
    void update(DbTransaction dbTransaction);

    @Delete
    void delete(DbTransaction dbTransaction);

    @Query("SELECT * FROM `transactions` WHERE categoryId = :categoryId")
    List<DbTransaction> getTransactionsByCategoryId(long categoryId);

    @Query("UPDATE `transactions` SET categoryId = NULL WHERE categoryId = :categoryId")
    void clearCategoryFromTransactions(long categoryId);
}
