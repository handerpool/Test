package com.example.p1.activities;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.example.p1.R;
import com.example.p1.SessionManager;
import com.example.p1.database.DBHelper;
import com.example.p1.utils.PdfExportUtil;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.io.File;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StatsActivity extends AppCompatActivity {

    private SessionManager session;
    private DBHelper dbHelper;

    private TextView budgetProgressText, totalExpensesAmount, averageDailyAmount, transactionsCount;
    private TextView trendComparison, largestExpense;
    private LinearProgressIndicator budgetProgressBar;
    private LinearLayout categoriesList, noCategoriesData;
    private LinearLayout pieChartContainer, lineChartContainer;

    private PieChart pieChart;
    private LineChart lineChart;

    private DecimalFormat decimalFormat = new DecimalFormat("#.##");
    private Map<String, Double> categoryData = new HashMap<>();
    private double totalExpenses = 0;
    private double averageDaily = 0;
    private int transactionCount = 0;
    private double largestExpenseValue = 0;
    private double budget = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        session = new SessionManager(this);
        dbHelper = new DBHelper(this);

        initViews();
        setupToolbar();
        setupBackPressedHandler();
        setupButtonListeners();
        loadStatistics();
    }

    private void initViews() {
        budgetProgressText = findViewById(R.id.budgetProgressText);
        totalExpensesAmount = findViewById(R.id.totalExpensesAmount);
        averageDailyAmount = findViewById(R.id.averageDailyAmount);
        transactionsCount = findViewById(R.id.transactionsCount);
        trendComparison = findViewById(R.id.trendComparison);
        largestExpense = findViewById(R.id.largestExpense);
        budgetProgressBar = findViewById(R.id.budgetProgressBar);
        categoriesList = findViewById(R.id.categoriesList);
        noCategoriesData = findViewById(R.id.noCategoriesData);
        pieChartContainer = findViewById(R.id.pieChartContainer);
        lineChartContainer = findViewById(R.id.lineChartContainer);

        // Initialize charts
        setupCharts();
    }

    private void setupCharts() {
        // Replace placeholders with actual charts
        pieChartContainer.removeAllViews();
        lineChartContainer.removeAllViews();

        pieChart = new PieChart(this);
        lineChart = new LineChart(this);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
        );

        pieChart.setLayoutParams(params);
        lineChart.setLayoutParams(params);

        pieChartContainer.addView(pieChart);
        lineChartContainer.addView(lineChart);

        // Configure pie chart
        setupPieChart();
        setupLineChart();
    }

    private void setupPieChart() {
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setExtraOffsets(5, 10, 5, 5);
        pieChart.setDragDecelerationFrictionCoef(0.95f);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(android.graphics.Color.TRANSPARENT);
        pieChart.setTransparentCircleRadius(61f);
        pieChart.setEntryLabelColor(android.graphics.Color.BLACK);
        pieChart.setEntryLabelTextSize(12f);

        pieChart.animateY(1000);
    }

    private void setupLineChart() {
        lineChart.getDescription().setEnabled(false);
        lineChart.setTouchEnabled(true);
        lineChart.setDragEnabled(true);
        lineChart.setScaleEnabled(true);
        lineChart.setDrawGridBackground(false);
        lineChart.setPinchZoom(true);

        XAxis xAxis = lineChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);

        YAxis leftAxis = lineChart.getAxisLeft();
        leftAxis.setGranularity(1f);

        lineChart.getAxisRight().setEnabled(false);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);

        if (toolbar == null) {
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle("Statistiques");
            }
            return;
        }

        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle("Statistiques");
        }

        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> {
                getOnBackPressedDispatcher().onBackPressed();
            });
        }
    }

    private void setupBackPressedHandler() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
            }
        });
    }

    private void setupButtonListeners() {
        View exportButton = findViewById(R.id.exportButton);
        if (exportButton != null) {
            exportButton.setOnClickListener(v -> {
                exportToPdf();
            });
        }

        View shareButton = findViewById(R.id.shareButton);
        if (shareButton != null) {
            shareButton.setOnClickListener(v -> {
                shareStatistics();
            });
        }
    }

    private void exportToPdf() {
        if (categoryData.isEmpty()) {
            Toast.makeText(this, "Aucune donnée à exporter", Toast.LENGTH_SHORT).show();
            return;
        }

        // Export without chart images
        String filePath = PdfExportUtil.exportStatisticsToPdf(
                this,
                categoryData,
                totalExpenses,
                averageDaily,
                transactionCount,
                largestExpenseValue,
                budget
        );

        if (filePath != null) {
            // Share the PDF
            sharePdfFile(filePath);
        }
    }

    private void sharePdfFile(String filePath) {
        try {
            File file = new File(filePath);
            android.net.Uri uri = androidx.core.content.FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".provider",
                    file
            );

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("application/pdf");
            shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Mes statistiques CashBuddy");
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            startActivity(Intent.createChooser(shareIntent, "Partager le PDF"));
        } catch (Exception e) {
            Toast.makeText(this, "Erreur lors du partage: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void shareStatistics() {
        StringBuilder shareData = new StringBuilder();
        shareData.append("📊 Mes statistiques CashBuddy 📊\n\n");

        if (totalExpensesAmount != null) {
            shareData.append("💵 Dépenses totales: ").append(totalExpensesAmount.getText()).append("\n");
        }
        if (averageDailyAmount != null) {
            shareData.append("📈 Moyenne/jour: ").append(averageDailyAmount.getText()).append("\n");
        }
        if (transactionsCount != null) {
            shareData.append("🔢 Transactions: ").append(transactionsCount.getText()).append("\n");
        }
        if (largestExpense != null) {
            shareData.append("💰 Plus grosse dépense: ").append(largestExpense.getText()).append("\n");
        }

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Mes statistiques CashBuddy");
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareData.toString());

        try {
            startActivity(Intent.createChooser(shareIntent, "Partager les statistiques"));
        } catch (Exception e) {
            Toast.makeText(this, "Aucune application de partage disponible", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadStatistics() {
        String userEmail = session.getUser();
        if (userEmail == null) {
            Toast.makeText(this, "Utilisateur non connecté", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        int userId = getUserId(db, userEmail);

        if (userId == -1) {
            Toast.makeText(this, "Utilisateur non trouvé", Toast.LENGTH_SHORT).show();
            db.close();
            return;
        }

        Calendar cal = Calendar.getInstance();
        int currentMonth = cal.get(Calendar.MONTH) + 1;
        int currentYear = cal.get(Calendar.YEAR);

        loadBasicStats(db, userId, currentMonth, currentYear);
        loadCategories(db, userId, currentMonth, currentYear);
        loadChartsData(db, userId, currentMonth, currentYear);

        db.close();
    }

    private void loadBasicStats(SQLiteDatabase db, int userId, int month, int year) {
        totalExpenses = getTotalExpensesForMonth(db, userId, month, year);
        transactionCount = getTransactionCountForMonth(db, userId, month, year);
        budget = session.getBudget();

        if (totalExpensesAmount != null) {
            totalExpensesAmount.setText(decimalFormat.format(totalExpenses));
        }
        if (transactionsCount != null) {
            transactionsCount.setText(String.valueOf(transactionCount));
        }

        int daysInMonth = Calendar.getInstance().getActualMaximum(Calendar.DAY_OF_MONTH);
        averageDaily = totalExpenses / daysInMonth;
        if (averageDailyAmount != null) {
            averageDailyAmount.setText(decimalFormat.format(averageDaily));
        }

        if (budgetProgressText != null) {
            budgetProgressText.setText(decimalFormat.format(totalExpenses) + "/" + decimalFormat.format(budget) + " DT");
        }

        if (budget > 0 && budgetProgressBar != null) {
            int progress = (int) ((totalExpenses / budget) * 100);
            budgetProgressBar.setProgress(Math.min(progress, 100));

            if (progress > 90) {
                budgetProgressBar.setIndicatorColor(ContextCompat.getColor(this, R.color.error));
            } else if (progress > 70) {
                budgetProgressBar.setIndicatorColor(ContextCompat.getColor(this, R.color.warning));
            } else {
                budgetProgressBar.setIndicatorColor(ContextCompat.getColor(this, R.color.primary));
            }
        }

        largestExpenseValue = getLargestExpense(db, userId, month, year);
        if (largestExpense != null) {
            largestExpense.setText(decimalFormat.format(largestExpenseValue) + " DT");
        }

        double previousMonthTotal = getTotalExpensesForMonth(db, userId, month - 1, year);
        double trend = previousMonthTotal > 0 ? ((totalExpenses - previousMonthTotal) / previousMonthTotal) * 100 : 0;

        if (trendComparison != null) {
            if (trend > 0) {
                trendComparison.setText("+" + decimalFormat.format(trend) + "%");
                trendComparison.setTextColor(ContextCompat.getColor(this, R.color.error));
            } else if (trend < 0) {
                trendComparison.setText(decimalFormat.format(trend) + "%");
                trendComparison.setTextColor(ContextCompat.getColor(this, R.color.success));
            } else {
                trendComparison.setText("0%");
                trendComparison.setTextColor(ContextCompat.getColor(this, R.color.on_surface_variant));
            }
        }
    }

    private void loadCategories(SQLiteDatabase db, int userId, int month, int year) {
        categoryData = getCategoryTotals(db, userId, month, year);

        if (categoryData.isEmpty()) {
            if (noCategoriesData != null) noCategoriesData.setVisibility(View.VISIBLE);
            if (categoriesList != null) categoriesList.setVisibility(View.GONE);
            return;
        }

        if (noCategoriesData != null) noCategoriesData.setVisibility(View.GONE);
        if (categoriesList != null) {
            categoriesList.setVisibility(View.VISIBLE);
            categoriesList.removeAllViews();

            for (Map.Entry<String, Double> entry : categoryData.entrySet()) {
                String category = entry.getKey();
                double amount = entry.getValue();
                double percentage = (amount / totalExpenses) * 100;

                View categoryView = createCategoryView(category, amount, percentage);
                categoriesList.addView(categoryView);
            }
        }
    }

    private void loadChartsData(SQLiteDatabase db, int userId, int month, int year) {
        // Pie Chart Data
        List<PieEntry> pieEntries = new ArrayList<>();
        for (Map.Entry<String, Double> entry : categoryData.entrySet()) {
            if (entry.getValue() > 0) {
                pieEntries.add(new PieEntry(entry.getValue().floatValue(), entry.getKey()));
            }
        }

        if (!pieEntries.isEmpty()) {
            PieDataSet dataSet = new PieDataSet(pieEntries, "Dépenses par Catégorie");
            dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
            dataSet.setValueTextSize(12f);
            dataSet.setValueTextColor(android.graphics.Color.BLACK);

            PieData pieData = new PieData(dataSet);
            pieData.setValueFormatter(new ValueFormatter() {
                @Override
                public String getFormattedValue(float value) {
                    return String.format("%.1f DT", value);
                }
            });

            pieChart.setData(pieData);
            pieChart.invalidate();
        }

        // Line Chart Data (Last 6 months)
        List<Entry> lineEntries = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            Calendar tempCal = Calendar.getInstance();
            tempCal.add(Calendar.MONTH, -i);
            int tempMonth = tempCal.get(Calendar.MONTH) + 1;
            int tempYear = tempCal.get(Calendar.YEAR);

            double monthlyTotal = getTotalExpensesForMonth(db, userId, tempMonth, tempYear);
            lineEntries.add(new Entry(5 - i, (float) monthlyTotal));
        }

        if (!lineEntries.isEmpty()) {
            LineDataSet lineDataSet = new LineDataSet(lineEntries, "Dépenses Mensuelles");
            lineDataSet.setColor(ContextCompat.getColor(this, R.color.primary));
            lineDataSet.setCircleColor(ContextCompat.getColor(this, R.color.primary));
            lineDataSet.setLineWidth(2f);
            lineDataSet.setCircleRadius(4f);
            lineDataSet.setValueTextSize(10f);

            LineData lineData = new LineData(lineDataSet);
            lineData.setValueFormatter(new ValueFormatter() {
                @Override
                public String getFormattedValue(float value) {
                    return String.format("%.0f DT", value);
                }
            });

            lineChart.setData(lineData);
            lineChart.invalidate();
        }
    }

    private View createCategoryView(String category, double amount, double percentage) {
        try {
            View categoryView = getLayoutInflater().inflate(R.layout.item_category_stat, null);

            TextView categoryName = categoryView.findViewById(R.id.categoryName);
            TextView categoryAmount = categoryView.findViewById(R.id.categoryAmount);
            TextView categoryPercentage = categoryView.findViewById(R.id.categoryPercentage);
            LinearProgressIndicator categoryProgress = categoryView.findViewById(R.id.categoryProgress);

            categoryName.setText(category);
            categoryAmount.setText(decimalFormat.format(amount) + " DT");
            categoryPercentage.setText(decimalFormat.format(percentage) + "%");
            if (categoryProgress != null) {
                categoryProgress.setProgress((int) percentage);
            }

            return categoryView;
        } catch (Exception e) {
            TextView textView = new TextView(this);
            textView.setText(category + ": " + decimalFormat.format(amount) + " DT (" + decimalFormat.format(percentage) + "%)");
            textView.setPadding(0, dpToPx(8), 0, dpToPx(8));
            return textView;
        }
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    // Database methods
    private double getTotalExpensesForMonth(SQLiteDatabase db, int userId, int month, int year) {
        String query = "SELECT SUM(amount) FROM expenses WHERE user_id = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        double total = 0;
        if (cursor.moveToFirst()) total = cursor.getDouble(0);
        cursor.close();
        return total;
    }

    private int getTransactionCountForMonth(SQLiteDatabase db, int userId, int month, int year) {
        String query = "SELECT COUNT(*) FROM expenses WHERE user_id = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    private Map<String, Double> getCategoryTotals(SQLiteDatabase db, int userId, int month, int year) {
        Map<String, Double> totals = new HashMap<>();
        String query = "SELECT category, SUM(amount) FROM expenses WHERE user_id = ? GROUP BY category";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        while (cursor.moveToNext()) {
            totals.put(cursor.getString(0), cursor.getDouble(1));
        }
        cursor.close();
        return totals;
    }

    private double getLargestExpense(SQLiteDatabase db, int userId, int month, int year) {
        String query = "SELECT MAX(amount) FROM expenses WHERE user_id = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        double largest = 0;
        if (cursor.moveToFirst()) largest = cursor.getDouble(0);
        cursor.close();
        return largest;
    }

    private int getUserId(SQLiteDatabase db, String email) {
        Cursor cursor = db.rawQuery("SELECT id FROM users WHERE email = ?", new String[]{email});
        int userId = -1;
        if (cursor.moveToFirst()) userId = cursor.getInt(0);
        cursor.close();
        return userId;
    }
}