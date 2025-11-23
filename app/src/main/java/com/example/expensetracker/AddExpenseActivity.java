package com.example.expensetracker;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Activity to handle user input for a new Expense or Income transaction.
 */
public class AddExpenseActivity extends AppCompatActivity {

    private EditText inputDescription, inputAmount;
    private Spinner categorySpinner;
    private TextView datePicker;
    private Button saveButton;

    private Calendar transactionCalendar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        // Initialize Calendar and Date Display
        transactionCalendar = Calendar.getInstance();
        datePicker = findViewById(R.id.date_picker);
        updateDateDisplay();

        // 1. Initialize Views (IDs must match XML)
        inputDescription = findViewById(R.id.input_description);
        inputAmount = findViewById(R.id.input_amount);
        categorySpinner = findViewById(R.id.category_spinner);
        saveButton = findViewById(R.id.save_expense_button);

        // 2. Setup Category Spinner (Assuming expense_categories is in strings.xml)
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.expense_categories, // Array defined in strings.xml
                android.R.layout.simple_spinner_dropdown_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);

        // 3. Set up listeners
        datePicker.setOnClickListener(v -> showDatePickerDialog());
        // Use the back button ID from your XML header (ImageView)
        findViewById(R.id.back_button).setOnClickListener(v -> finish());
        saveButton.setOnClickListener(v -> saveExpense());
    }

    /**
     * Shows a dialog for selecting the transaction date.
     */
    private void showDatePickerDialog() {
        DatePickerDialog.OnDateSetListener dateSetListener = (view, year, monthOfYear, dayOfMonth) -> {
            transactionCalendar.set(Calendar.YEAR, year);
            transactionCalendar.set(Calendar.MONTH, monthOfYear);
            transactionCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateDateDisplay();
        };

        new DatePickerDialog(this, dateSetListener,
                transactionCalendar.get(Calendar.YEAR),
                transactionCalendar.get(Calendar.MONTH),
                transactionCalendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    /**
     * Updates the TextView with the selected date.
     */
    private void updateDateDisplay() {
        String dateFormat = "MMM dd, yyyy";
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat(dateFormat, Locale.US);
        datePicker.setText(sdf.format(transactionCalendar.getTime()));
    }

    /**
     * Collects, validates, and saves the new transaction.
     */
    private void saveExpense() {
        String name = inputDescription.getText().toString().trim();
        String category = categorySpinner.getSelectedItem().toString();
        String amountStr = inputAmount.getText().toString().trim();

        if (name.isEmpty() || amountStr.isEmpty()) {
            Toast.makeText(this, "Please enter a description and amount.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            Date date = transactionCalendar.getTime();

            // Determine if it's income based on category
            boolean isIncome = category.equalsIgnoreCase("Income") || category.equalsIgnoreCase("Salary Deposit");

            // CRITICAL FIX: Passing 6 arguments to the Expense constructor:
            // (id, name, category, amount, date, isIncome)
            // Use 0 as a placeholder for ID; the manager will assign the final ID.
            Expense newTransaction = new Expense(
                    0,
                    name,
                    category,
                    amount,
                    date,
                    isIncome
            );

            // Save the transaction via the ExpenseManager
            ExpenseManager.getInstance(this).addExpense(newTransaction);

            Toast.makeText(this, "Transaction added successfully!", Toast.LENGTH_SHORT).show();
            finish();

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid amount entered.", Toast.LENGTH_SHORT).show();
        }
    }
}