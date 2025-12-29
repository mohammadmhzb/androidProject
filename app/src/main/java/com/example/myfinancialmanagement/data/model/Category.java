package com.example.myfinancialmanagement.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.io.Serializable;

@Entity(tableName = "categories")
public class Category implements Serializable {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public String name;

    public Category(String name) {
        this.name = name;
    }
}
