package com.example.expensetracker;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

public class LimitManager {

    private static final String PREF_NAME = "LimitPrefs";
    private static final String KEY_LIMITS = "categoryLimitsMap";

    private SharedPreferences prefs;
    private Gson gson = new Gson();
    private Map<String, Double> categoryLimits;

    private static LimitManager instance;

    public static synchronized LimitManager getInstance(Context context) {
        if (instance == null) {
            instance = new LimitManager(context.getApplicationContext());
        }
        return instance;
    }

    private LimitManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        loadLimits();
    }

    private void loadLimits() {
        String json = prefs.getString(KEY_LIMITS, null);
        Type type = new TypeToken<HashMap<String, Double>>() {}.getType();

        categoryLimits = json == null ? new HashMap<>() : gson.fromJson(json, type);
    }

    private void saveLimits() {
        String json = gson.toJson(categoryLimits);
        prefs.edit().putString(KEY_LIMITS, json).apply();
    }

    // --- Public Methods ---

    public void setLimit(String category, double limit) {
        categoryLimits.put(category, limit);
        saveLimits();
    }

    public double getLimit(String category) {
        // Return the limit or 0.0 if not set
        return categoryLimits.getOrDefault(category, 0.0);
    }

    public Map<String, Double> getAllLimits() {
        return categoryLimits;
    }
}