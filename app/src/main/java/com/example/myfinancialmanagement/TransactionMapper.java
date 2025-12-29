package com.example.myfinancialmanagement;

import com.example.myfinancialmanagement.data.model.DbTransaction;

public class TransactionMapper {
    public static DbTransaction toUI(DbTransaction db, String categoryName) {
        DbTransaction ui = new DbTransaction();
        ui.setTitle(db.title != null ? db.title : "");
        ui.setAmount(db.amount);
        ui.setDescription(db.description != null ? db.description : "");
        ui.setDate(db.date != null ? db.date : "");
        ui.setType(db.type != null ? db.type : "");
        ui.setCategory(categoryName != null ? categoryName : "");
        return ui;
    }
}
