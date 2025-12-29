package com.example.myfinancialmanagement.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.myfinancialmanagement.data.model.Category;
import com.example.myfinancialmanagement.data.model.CategoryDao;
import com.example.myfinancialmanagement.data.model.DbTransaction;
import com.example.myfinancialmanagement.data.model.TransactionDao;

@Database(entities = {DbTransaction.class, Category.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase instance;

    public abstract TransactionDao transactionDao();
    public abstract CategoryDao categoryDao();

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "MyFinance_db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }
}
