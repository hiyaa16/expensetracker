package com.example.expensetracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Spinner;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

// Required for Dialog and Data Structures
import android.app.AlertDialog;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import androidx.core.content.ContextCompat; // CRITICAL FIX: Modern way to get colors

import java.util.Calendar;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Locale;
import java.util.Arrays; // CRITICAL FIX: Import Arrays
import java.util.Collections;
import java.util.Comparator;


public class HomeActivity extends AppCompatActivity implements ExpenseAdapter.OnExpenseDeleteListener {

    private TextView balanceAmountTextView;
    private TextView limitAlertTextView;
    private FloatingActionButton fabAddExpense;
    private RecyclerView expensesRecyclerView;
    private ExpenseAdapter expenseAdapter;
    private Spinner sortSpinner;
    // Removed unused 'settingsIcon' field

    // Managers
    private ExpenseManager expenseManager;
    private LimitManager limitManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Initialize Managers
        expenseManager = ExpenseManager.getInstance(this);
        limitManager = LimitManager.getInstance(this);

        // 1. Initialize Views
        balanceAmountTextView = findViewById(R.id.balance_amount);
        limitAlertTextView = findViewById(R.id.limit_alert);
        fabAddExpense = findViewById(R.id.fab_add_expense);
        expensesRecyclerView = findViewById(R.id.expenses_recycler_view);
        sortSpinner = findViewById(R.id.sort_spinner);

        // TEMPORARY CLICK LISTENER for Limit Setting Dialog (using the Balance Label)
        TextView balanceLabel = findViewById(R.id.balance_label);
        balanceLabel.setOnClickListener(v -> showLimitsDialog());

        // 2. Setup RecyclerView
        setupExpenseRecyclerView();

        // 3. Setup Sorting Spinner
        setupSortSpinner();

        // 4. Set Custom Category Limits
        setAllCategoryLimits();

        // 5. Set up listeners (FAB)
        fabAddExpense.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, AddExpenseActivity.class);
            startActivity(intent);
        });

        // 6. Check and prompt for initial balance
        checkAndShowBalancePrompt();
    }

    @Override
    public void onExpenseDeleted() {
        // Calling onResume() forces the Activity to refresh its data (list, net worth, alerts)
        onResume();
    }

    private void checkAndShowBalancePrompt() {
        if (expenseManager.getInitialBalance() == 0.0 && expenseManager.getExpenses().isEmpty()) {
            new android.os.Handler().post(() -> promptForInitialBalance());

        } else if (expenseManager.getInitialBalance() == 0.0 && !expenseManager.getExpenses().isEmpty()) {
            Toast.makeText(this, "Balance is required for accurate Net Worth!", Toast.LENGTH_LONG).show();
            new android.os.Handler().postDelayed(() -> promptForInitialBalance(), 1000);
        }
    }

    private void setAllCategoryLimits() {
        limitManager.setLimit("Shopping", 10000.00);
        limitManager.setLimit("Trip", 30000.00);
        limitManager.setLimit("Daily Expenses", 3000.00);
        limitManager.setLimit("Other", 50000.00);
    }

    private void setupExpenseRecyclerView() {
        expensesRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Pass 'this' (the activity) as the delete listener to the adapter constructor
        expenseAdapter = new ExpenseAdapter(this, expenseManager.getExpenses(), this);
        expensesRecyclerView.setAdapter(expenseAdapter);
    }

    // ---------------------------------------------------------------------
    // SORTING METHODS
    // ---------------------------------------------------------------------
    private void setupSortSpinner() {
        String[] options = {"Date (Newest)", "Date (Oldest)", "Amount (Highest)", "Amount (Lowest)"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, options);
        // Use the custom dark text layout for the dropdown view (spinner_dropdown_item_dark.xml)
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item_dark);
        sortSpinner.setAdapter(adapter);

        sortSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedOption = (String) parent.getItemAtPosition(position);
                sortAndRefreshList(selectedOption);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Default to Date (Newest)
                sortAndRefreshList("Date (Newest)");
            }
        });
    }

    private void sortAndRefreshList(String sortOption) {
        List<Expense> currentExpenses = expenseManager.getExpenses();

        switch (sortOption) {
            case "Date (Newest)":
                currentExpenses.sort((e1, e2) -> e2.getDate().compareTo(e1.getDate()));
                break;
            case "Date (Oldest)":
                currentExpenses.sort((e1, e2) -> e1.getDate().compareTo(e2.getDate()));
                break;
            case "Amount (Highest)":
                currentExpenses.sort((e1, e2) -> Double.compare(Math.abs(e2.getAmount()), Math.abs(e1.getAmount())));
                break;
            case "Amount (Lowest)":
                currentExpenses.sort((e1, e2) -> Double.compare(Math.abs(e1.getAmount()), Math.abs(e2.getAmount())));
                break;
            default:
                currentExpenses.sort((e1, e2) -> e2.getDate().compareTo(e1.getDate()));
                break;
        }

        expenseAdapter.setExpenses(currentExpenses);
    }
    // ---------------------------------------------------------------------

    @Override
    protected void onResume() {
        super.onResume();

        // Re-apply sorting on resume
        String lastSortOption = (String) sortSpinner.getSelectedItem();
        if (lastSortOption != null) {
            sortAndRefreshList(lastSortOption);
        } else {
            sortAndRefreshList("Date (Newest)");
        }

        List<Expense> updatedExpenses = expenseManager.getExpenses();

        updateTotalBalance(updatedExpenses);
        checkLimitsAndShowAlert(updatedExpenses);
    }

    /**
     * Shows a dialog to ask the user for their starting balance.
     */
    private void promptForInitialBalance() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Set Initial Balance");
        builder.setMessage("Please enter your current starting balance:");

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint("e.g., 50000.00");

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(30, 10, 30, 10);
        container.addView(input);
        builder.setView(container);

        builder.setPositiveButton("SET", (dialog, which) -> {
            String amountStr = input.getText().toString().trim();
            if (!amountStr.isEmpty()) {
                try {
                    double balance = Double.parseDouble(amountStr);
                    expenseManager.setInitialBalance(balance);
                    updateTotalBalance(expenseManager.getExpenses());
                    Toast.makeText(this, "Starting balance set to ₹" + String.format("%.2f", balance), Toast.LENGTH_SHORT).show();
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Invalid amount. Balance remains unchanged.", Toast.LENGTH_LONG).show();
                }
            } else {
                Toast.makeText(this, "Balance set to ₹0.00. You can change it later.", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("SKIP", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    // ---------------------------------------------------------------------
    // LIMITS DIALOG METHOD (The key feature)
    // ---------------------------------------------------------------------
    private void showLimitsDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Set Category Limits");

        // 1. Get Categories (must match your Spinner array)
        String[] categoryArray = getResources().getStringArray(R.array.expense_categories);
        List<String> categories = Arrays.asList(categoryArray); // FIX: Arrays is now imported

        // 2. Create Scrollable Layout for inputs
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(30, 20, 30, 0);

        ScrollView scrollView = new ScrollView(this);
        LinearLayout scrollContent = new LinearLayout(this);
        scrollContent.setOrientation(LinearLayout.VERTICAL);

        Map<String, EditText> inputFields = new HashMap<>();

        // 3. Dynamically create a TextView and EditText for each category
        for (String category : categories) {
            // Skip Income/Salary categories
            if (category.equalsIgnoreCase("Income") || category.equalsIgnoreCase("Salary Deposit")) {
                continue;
            }

            double currentLimit = limitManager.getLimit(category);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setWeightSum(2);
            row.setPadding(0, 15, 0, 15);

            TextView categoryName = new TextView(this);
            categoryName.setText(category);
            categoryName.setTextSize(16);
            // FIX: Use ContextCompat to get dark text color
            categoryName.setTextColor(ContextCompat.getColor(this, android.R.color.black));
            LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
            categoryName.setLayoutParams(nameParams);
            row.addView(categoryName);

            EditText inputLimit = new EditText(this);
            inputLimit.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
            inputLimit.setHint("₹ Limit");
            inputLimit.setText(currentLimit > 0.0 ? String.format(Locale.US, "%.0f", currentLimit) : "");
            // FIX: Use ContextCompat to set text and underline colors
            inputLimit.setTextColor(ContextCompat.getColor(this, android.R.color.black));
            inputLimit.setBackgroundTintList(ContextCompat.getColorStateList(this, android.R.color.black));
            LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
            inputLimit.setLayoutParams(inputParams);
            row.addView(inputLimit);

            scrollContent.addView(row);
            inputFields.put(category, inputLimit);
        }

        scrollView.addView(scrollContent);
        container.addView(scrollView);
        builder.setView(container);

        // 4. Save Button Logic
        builder.setPositiveButton("SAVE ALL LIMITS", (dialog, which) -> {
            boolean success = true;
            for (Map.Entry<String, EditText> entry : inputFields.entrySet()) {
                String category = entry.getKey();
                String amountStr = entry.getValue().getText().toString().trim();

                if (!amountStr.isEmpty()) {
                    try {
                        double limit = Double.parseDouble(amountStr);
                        limitManager.setLimit(category, limit); // Save limit
                    } catch (NumberFormatException e) {
                        limitManager.setLimit(category, 0.0); // Reset invalid input to 0
                        success = false;
                    }
                } else {
                    limitManager.setLimit(category, 0.0); // Reset empty field to 0
                }
            }
            if (success) {
                Toast.makeText(this, "Limits saved successfully!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Limits saved with some errors (check invalid input).", Toast.LENGTH_LONG).show();
            }
            // Refresh the screen to update alerts
            onResume();
        });

        builder.setNegativeButton("CANCEL", (dialog, which) -> dialog.cancel());
        builder.show();
    }
    // ---------------------------------------------------------------------


    /**
     * Calculates the total balance (Initial Balance + Income - Expenses) and updates the UI.
     */
    private void updateTotalBalance(List<Expense> expenses) {
        double netBalance = expenseManager.getInitialBalance();

        for (Expense expense : expenses) {
            if (expense.isIncome()) {
                netBalance += expense.getAmount();
            } else {
                netBalance -= expense.getAmount();
            }
        }

        balanceAmountTextView.setText(String.format(Locale.US, "₹%.2f", netBalance));
    }

    /**
     * Checks monthly spending against category limits and shows an alert if exceeded.
     */
    private void checkLimitsAndShowAlert(List<Expense> expenses) {
        Calendar calendar = Calendar.getInstance();
        int currentMonth = calendar.get(Calendar.MONTH);

        Map<String, Double> monthlySpending = new HashMap<>();

        for (Expense expense : expenses) {
            if (expense.getDate() == null) continue;

            calendar.setTime(expense.getDate());

            if (!expense.isIncome() && calendar.get(Calendar.MONTH) == currentMonth) {
                String category = expense.getCategory();
                double currentSpend = monthlySpending.getOrDefault(category, 0.0);
                monthlySpending.put(category, currentSpend + expense.getAmount());
            }
        }

        for (Map.Entry<String, Double> entry : monthlySpending.entrySet()) {
            String category = entry.getKey();
            double spent = entry.getValue();
            double limit = limitManager.getLimit(category);

            if (limit > 0.0 && spent > limit) {
                double excess = spent - limit;
                limitAlertTextView.setText(String.format(Locale.US, "⚠️ Limit Alert: %s exceeded budget by ₹%.2f!", category, excess));
                limitAlertTextView.setVisibility(View.VISIBLE);
                return;
            }
        }

        limitAlertTextView.setVisibility(View.GONE);
    }
}