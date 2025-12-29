package com.example.myfinancialmanagement.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myfinancialmanagement.R;
import com.example.myfinancialmanagement.data.model.DbTransaction;
import com.example.myfinancialmanagement.TransactionMapper;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    public interface OnItemClickListener {
        void onEdit(int position);
        void onDelete(int position);
    }

    private final List<DbTransaction> dbTransactions;
    private final OnItemClickListener listener;

    public TransactionAdapter(List<DbTransaction> dbTransactions, OnItemClickListener listener) {
        this.dbTransactions = dbTransactions;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        DbTransaction dbTransaction = dbTransactions.get(position);
        DbTransaction transaction = TransactionMapper.toUI(dbTransaction, "");

        holder.tvTitle.setText(transaction.getTitle());
        holder.tvAmount.setText(String.format("%.2f", transaction.getAmount()));
        holder.tvType.setText(transaction.getType().equals("Expense") ? "هزینه" : "درآمد");
        holder.tvDescription.setText(transaction.getDescription());

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(position);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(position);
        });
    }

    @Override
    public int getItemCount() {
        return dbTransactions.size();
    }

    public static class TransactionViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvAmount, tvType, tvDescription;
        MaterialButton btnEdit, btnDelete;

        public TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvType = itemView.findViewById(R.id.tvType);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
