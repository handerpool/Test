package com.example.p1.activities;

import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.p1.R;
import com.example.p1.SessionManager;
import com.example.p1.database.DBHelper;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class AddExpenseActivity extends AppCompatActivity {

    EditText etTitle, etAmount, etDate, etDescription;
    Spinner spinnerCategory;
    Button btnSave, btnCancel;
    DBHelper dbHelper;
    SessionManager session;
    String selectedDate;

    // Quick category buttons
    Button btnFood, btnTransport, btnShopping, btnHealth, btnBills, btnEntertainment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        initViews();
        setupSpinner();
        setupListeners();
        setupQuickCategories();
    }

    private void initViews() {
        etTitle = findViewById(R.id.editTextTitle);
        etAmount = findViewById(R.id.editTextAmount);
        etDate = findViewById(R.id.editTextDate);
        etDescription = findViewById(R.id.editTextDescription);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnSave = findViewById(R.id.buttonSave);
        btnCancel = findViewById(R.id.buttonCancel);

        // Initialize quick category buttons
        btnFood = findViewById(R.id.btnFood);
        btnTransport = findViewById(R.id.btnTransport);
        btnShopping = findViewById(R.id.btnShopping);
        btnHealth = findViewById(R.id.btnHealth);
        btnBills = findViewById(R.id.btnBills);
        btnEntertainment = findViewById(R.id.btnEntertainment);

        dbHelper = new DBHelper(this);
        session = new SessionManager(this);

        // Setup toolbar navigation instead of backButton
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }

    // Handle toolbar back button
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void setupSpinner() {
        try {
            ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                    this, R.array.categories_array, android.R.layout.simple_spinner_item);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerCategory.setAdapter(adapter);
        } catch (Resources.NotFoundException e) {
            // Fallback if arrays.xml doesn't exist
            String[] categories = {
                    "Alimentation", "Transport", "Shopping", "Santé",
                    "Factures", "Loisirs", "Éducation", "Autre"
            };
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this, android.R.layout.simple_spinner_item, categories);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerCategory.setAdapter(adapter);
        }
    }

    private void setupListeners() {
        // Cancel button click listener
        btnCancel.setOnClickListener(v -> finish());

        // Date picker
        etDate.setOnClickListener(v -> showDatePicker());

        // Save button
        btnSave.setOnClickListener(v -> saveExpense());
    }

    private void setupQuickCategories() {
        // Map buttons to EXACT spinner category names
        Map<Button, String> categoryMap = new HashMap<>();
        categoryMap.put(btnFood, "Alimentation");
        categoryMap.put(btnTransport, "Transport");
        categoryMap.put(btnShopping, "Shopping");
        categoryMap.put(btnHealth, "Santé");
        categoryMap.put(btnBills, "Factures");
        categoryMap.put(btnEntertainment, "Loisirs");

        for (Map.Entry<Button, String> entry : categoryMap.entrySet()) {
            Button button = entry.getKey();
            String category = entry.getValue();

            button.setOnClickListener(v -> {
                // Set spinner selection
                setSpinnerSelection(category);

                // Visual feedback
                resetAllCategoryButtons();
                button.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.primary)));
                button.setTextColor(ContextCompat.getColor(this, R.color.on_primary));

                // Show confirmation
                Toast.makeText(this, "Catégorie sélectionnée: " + category, Toast.LENGTH_SHORT).show();
            });
        }
    }

    private void resetAllCategoryButtons() {
        Button[] buttons = {btnFood, btnTransport, btnShopping, btnHealth, btnBills, btnEntertainment};
        int surfaceVariantColor = ContextCompat.getColor(this, R.color.surface_variant);
        int onSurfaceColor = ContextCompat.getColor(this, R.color.on_surface);

        for (Button button : buttons) {
            button.setBackgroundTintList(ColorStateList.valueOf(surfaceVariantColor));
            button.setTextColor(onSurfaceColor);
        }
    }

    private void setSpinnerSelection(String category) {
        ArrayAdapter adapter = (ArrayAdapter) spinnerCategory.getAdapter();
        if (adapter != null) {
            for (int i = 0; i < adapter.getCount(); i++) {
                String item = adapter.getItem(i).toString();
                if (item.equals(category)) {
                    spinnerCategory.setSelection(i);
                    break;
                }
            }
        }
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dp = new DatePickerDialog(this, (DatePicker view, int y, int m, int d) -> {
            selectedDate = String.format("%04d-%02d-%02d", y, m + 1, d);
            etDate.setText(selectedDate);
        }, year, month, day);
        dp.show();
    }

    private void saveExpense() {
        String title = etTitle.getText().toString().trim();
        String amountTxt = etAmount.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();
        String date = etDate.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (title.isEmpty() || amountTxt.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs obligatoires", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountTxt);
            if (amount <= 0) {
                Toast.makeText(this, "Le montant doit être supérieur à 0", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException ex) {
            Toast.makeText(this, "Montant invalide", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get current user email and find user_id
        String userEmail = session.getUser();
        if (userEmail == null) {
            Toast.makeText(this, "Erreur: Utilisateur non connecté", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        // First, get user_id from email
        int userId = getUserId(db, userEmail);
        if (userId == -1) {
            Toast.makeText(this, "Erreur: Utilisateur non trouvé", Toast.LENGTH_SHORT).show();
            db.close();
            return;
        }

        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("category", category);
        values.put("amount", amount);
        values.put("date", date);
        values.put("description", description);
        values.put("user_id", userId); // Add user_id

        long result = db.insert("expenses", null, values);
        db.close();

        if (result != -1) {
            Toast.makeText(this, "Dépense enregistrée !", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Erreur lors de l'enregistrement", Toast.LENGTH_SHORT).show();
        }
    }

    private int getUserId(SQLiteDatabase db, String email) {
        android.database.Cursor cursor = db.rawQuery(
                "SELECT id FROM users WHERE email = ?",
                new String[]{email}
        );

        int userId = -1;
        if (cursor.moveToFirst()) {
            userId = cursor.getInt(0);
        }
        cursor.close();
        return userId;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Clean up resources if needed
    }
}