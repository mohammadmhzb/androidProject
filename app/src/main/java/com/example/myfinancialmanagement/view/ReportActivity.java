package com.example.myfinancialmanagement.view;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.myfinancialmanagement.R;
import com.example.myfinancialmanagement.data.model.DbTransaction;
import com.example.myfinancialmanagement.TransactionMapper;
import com.example.myfinancialmanagement.viewmodel.TransactionViewModel;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.PercentFormatter;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class ReportActivity extends AppCompatActivity {

    private PieChart pieChart;
    private BarChart barChart;
    private androidx.appcompat.widget.AppCompatSpinner spTimeRange;

    private List<DbTransaction> allDbTransactions = new ArrayList<>();
    private TransactionViewModel transactionViewModel;

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.forth_activity);

        pieChart = findViewById(R.id.pieChart);
        barChart = findViewById(R.id.barChart);
        spTimeRange = findViewById(R.id.spTimeRange);

        initSpinner();

        transactionViewModel = new ViewModelProvider(this).get(TransactionViewModel.class);
        transactionViewModel.getAllTransactions().observe(this, transactions -> {
            allDbTransactions.clear();
            allDbTransactions.addAll(transactions);
            loadAndRenderData(spTimeRange.getSelectedItem().toString());
        });
    }

    private void initSpinner() {
        String[] ranges = {"هفته", "ماه", "سال", "همه"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, ranges);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spTimeRange.setAdapter(adapter);

        spTimeRange.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                loadAndRenderData(ranges[i]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {}
        });
    }

    private void loadAndRenderData(String timeRange) {
        Date startDate = calculateStartDate(timeRange);
        List<DbTransaction> filteredDbTransactions = filterTransactionsByDate(startDate);

        HashMap<String, Float> categoryTotals = calculateCategoryTotals(filteredDbTransactions);

        updatePieChart(new ArrayList<>(categoryTotals.keySet()), new ArrayList<>(categoryTotals.values()));
        prepareAndUpdateBarChart(filteredDbTransactions);
    }

    private Date calculateStartDate(String timeRange) {
        Calendar cal = Calendar.getInstance();
        switch (timeRange) {
            case "هفته":
                cal.add(Calendar.DAY_OF_YEAR, -6);
                return cal.getTime();
            case "ماه":
                cal.set(Calendar.DAY_OF_MONTH, 1);
                return cal.getTime();
            case "سال":
                cal.set(Calendar.DAY_OF_YEAR, 1);
                return cal.getTime();
            case "همه":
            default:
                return null;
        }
    }

    private List<DbTransaction> filterTransactionsByDate(Date startDate) {
        List<DbTransaction> filtered = new ArrayList<>();
        for (DbTransaction t : allDbTransactions) {
            try {
                Date tDate = dateFormat.parse(t.date);
                if (tDate != null && (startDate == null || !tDate.before(startDate))) {
                    filtered.add(t);
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        return filtered;
    }

    private HashMap<String, Float> calculateCategoryTotals(List<DbTransaction> filteredDbTransactions) {
        HashMap<String, Float> categoryTotals = new HashMap<>();
        for (DbTransaction dbTransaction : filteredDbTransactions) {
            DbTransaction t = TransactionMapper.toUI(dbTransaction, dbTransaction.categoryId != null ? dbTransaction.categoryId.toString() : "");
            String category = t.getCategory();
            float amount = (float) t.getAmount();
            String key = "Income".equalsIgnoreCase(t.getType()) ? "Income: " + category : "Expense: " + category;
            categoryTotals.put(key, categoryTotals.getOrDefault(key, 0f) + amount);
        }
        return categoryTotals;
    }

    private void prepareAndUpdateBarChart(List<DbTransaction> filteredDbTransactions) {
        float[] income = new float[12];
        float[] expense = new float[12];
        String[] monthsLabels = new String[12];
        Calendar cal = Calendar.getInstance();

        for (int i = 0; i < 12; i++) monthsLabels[i] = String.format(Locale.getDefault(), "Month %d", i + 1);

        for (DbTransaction dbTransaction : filteredDbTransactions) {
            try {
                Date tDate = dateFormat.parse(dbTransaction.date);
                if (tDate == null) continue;
                cal.setTime(tDate);
                int monthIndex = cal.get(Calendar.MONTH);
                if ("Income".equalsIgnoreCase(dbTransaction.type)) income[monthIndex] += dbTransaction.amount;
                else expense[monthIndex] += dbTransaction.amount;
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }

        updateBarChart(income, expense, monthsLabels);
    }

    private void updatePieChart(List<String> categories, List<Float> values) {
        ArrayList<PieEntry> entries = new ArrayList<>();
        for (int i = 0; i < categories.size(); i++) {
            entries.add(new PieEntry(values.get(i), categories.get(i)));
        }

        PieDataSet dataSet = new PieDataSet(entries, "Income and Expense Categories");
        ArrayList<Integer> colors = new ArrayList<>();
        for (String category : categories) {
            colors.add(category.startsWith("Income:") ?
                    ContextCompat.getColor(this, android.R.color.holo_green_light) :
                    ContextCompat.getColor(this, android.R.color.holo_red_light));
        }
        dataSet.setColors(colors);
        dataSet.setValueTextSize(12f);
        dataSet.setValueFormatter(new PercentFormatter(pieChart));

        PieData data = new PieData(dataSet);
        pieChart.setData(data);
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.getLegend().setEnabled(true);
        pieChart.animateY(800);
        pieChart.invalidate();
    }

    private void updateBarChart(float[] income, float[] expense, String[] labels) {
        ArrayList<BarEntry> entries = new ArrayList<>();
        for (int i = 0; i < labels.length; i++) {
            entries.add(new BarEntry(i, new float[]{expense[i], income[i]}));
        }

        BarDataSet dataSet = new BarDataSet(entries, "Expense and Income");
        dataSet.setColors(
                ContextCompat.getColor(this, android.R.color.holo_red_light),
                ContextCompat.getColor(this, android.R.color.holo_green_light)
        );
        dataSet.setStackLabels(new String[]{"Expense", "Income"});

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.5f);

        barChart.setData(barData);
        barChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        barChart.getXAxis().setGranularity(1f);
        barChart.getXAxis().setDrawGridLines(false);
        barChart.getAxisLeft().setDrawGridLines(false);
        barChart.getAxisRight().setEnabled(false);
        barChart.getLegend().setEnabled(true);
        barChart.getDescription().setEnabled(false);
        barChart.getXAxis().setPosition(com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM);
        barChart.animateY(800);
        barChart.invalidate();
    }
}
