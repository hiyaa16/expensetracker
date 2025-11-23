package com.example.expensetracker;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class ExpenseManager {

    // --- SharedPreferences Keys and Internal Fields ---
    public static final String PREF_NAME = "ExpenseTrackerPrefs";
    private static final String KEY_EXPENSES = "expensesList";
    private static final String KEY_LAST_ID = "lastId";
    private static final String KEY_INITIAL_BALANCE = "initialBalance"; // Key for user's starting balance

    private SharedPreferences prefs;
    private Gson gson = new Gson();

    private List<Expense> expensesList;
    private long lastId = 0;

    private static ExpenseManager instance;

    // --- Singleton Pattern ---
    public static synchronized ExpenseManager getInstance(Context context) {
        if (instance == null) {
            // Use application context to prevent memory leaks
            instance = new ExpenseManager(context.getApplicationContext());
        }
        return instance;
    }

    // --- Private Constructor ---
    private ExpenseManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        loadExpenses();
    }

    // --- Data Loading and Saving ---
    private void loadExpenses() {
        lastId = prefs.getLong(KEY_LAST_ID, 0);

        String json = prefs.getString(KEY_EXPENSES, null);

        // Defines the structure for Gson to deserialize the JSON string into List<Expense>
        Type type = new TypeToken<ArrayList<Expense>>() {}.getType();

        // If JSON is null, initialize an empty list; otherwise, load from JSON
        expensesList = json == null ? new ArrayList<>() : gson.fromJson(json, type);
    }

    private void saveExpenses() {
        String json = gson.toJson(expensesList);
        prefs.edit()
                .putString(KEY_EXPENSES, json)
                .putLong(KEY_LAST_ID, lastId)
                .apply(); // Apply saves the changes asynchronously
    }

    // --- Core Functionality: Add, Delete, and Get Balance ---

    public void addExpense(Expense transaction) {
        // Increment the ID counter
        lastId++;

        // Assign the new unique ID to the transaction object
        transaction.setId(lastId);

        expensesList.add(transaction);

        // Save the updated list and counter
        saveExpenses();
    }

    public boolean deleteExpense(long id) {
        // Iterate through the list to find and remove the item by its ID
        for (int i = 0; i < expensesList.size(); i++) {
            if (expensesList.get(i).getId() == id) {
                expensesList.remove(i);
                saveExpenses(); // Save the updated list
                return true;
            }
        }
        return false;
    }

    public List<Expense> getExpenses() {
        return expensesList;
    }

    // --- Initial Balance Methods ---

    public double getInitialBalance() {
        // Retrieve the initial balance, defaulting to 0.0f (float is used for SharedPreferences)
        return prefs.getFloat(KEY_INITIAL_BALANCE, 0.0f);
    }

    public void setInitialBalance(double balance) {
        // Save the new balance value
        prefs.edit().putFloat(KEY_INITIAL_BALANCE, (float) balance).apply();
    }
}