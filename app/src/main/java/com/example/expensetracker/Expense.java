package com.example.expensetracker;

import java.util.Date;

public class Expense {

    private long id;
    private String name;
    private String category;
    private double amount;
    private Date date;
    private boolean isIncome;

    /**
     * CRITICAL FIX: Empty constructor for Gson/SharedPreferences deserialization.
     * This is what resolves the "Expected no arguments" error.
     */
    public Expense() {
        // Required for Gson to create an instance when loading from SharedPreferences
    }

    /**
     * Main constructor for creating a new transaction.
     */
    public Expense(long id, String name, String category, double amount, Date date, boolean isIncome) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.amount = amount;
        this.date = date;
        this.isIncome = isIncome;
    }

    // --- Getters ---
    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public Date getDate() {
        return date;
    }

    public boolean isIncome() {
        return isIncome;
    }

    // --- Setters ---
    public void setId(long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public void setIsIncome(boolean isIncome) {
        this.isIncome = isIncome;
    }
}