package com.example.expensetracker;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {

    // --- Interface to communicate deletion back to HomeActivity ---
    public interface OnExpenseDeleteListener {
        void onExpenseDeleted();
    }

    private List<Expense> expenseList;
    private Context context;
    private OnExpenseDeleteListener deleteListener;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.US);

    // Constructor updated to accept the listener
    public ExpenseAdapter(Context context, List<Expense> expenseList, OnExpenseDeleteListener deleteListener) {
        this.context = context;
        this.expenseList = expenseList;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.expense_list_item, parent, false);
        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense expense = expenseList.get(position);

        holder.nameTextView.setText(expense.getName());

        // Format the category and date
        String categoryDateText = expense.getCategory() + " • " + dateFormat.format(expense.getDate());
        holder.categoryDateTextView.setText(categoryDateText);

        // --- Logic for Amount Display, Coloring, and Icons ---
        double amountValue = expense.getAmount();
        String amountText;
        int color;

        if (expense.isIncome()) {
            amountText = String.format(Locale.US, "+₹%.2f", amountValue);
            color = Color.parseColor("#4CAF50"); // Green for Income
        } else {
            amountText = String.format(Locale.US, "-₹%.2f", amountValue);
            color = Color.parseColor("#FF6347"); // Red for Expense
        }

        // Set Icon based on Category
        holder.categoryIcon.setImageResource(getIconResource(expense.getCategory()));

        holder.amountTextView.setText(amountText);
        holder.amountTextView.setTextColor(color);
        // -----------------------------------------------------

        // --- Delete Icon Click Listener ---
        holder.deleteIcon.setOnClickListener(v -> {
            // Confirm deletion before proceeding
            new android.app.AlertDialog.Builder(context)
                    .setTitle("Delete Transaction")
                    .setMessage("Are you sure you want to delete '" + expense.getName() + "'?")
                    .setPositiveButton("DELETE", (dialog, which) -> {
                        // 1. Delete from ExpenseManager
                        ExpenseManager.getInstance(context).deleteExpense(expense.getId());
                        // 2. Notify the listener (HomeActivity) to refresh the screen
                        deleteListener.onExpenseDeleted();
                        Toast.makeText(context, "Transaction deleted.", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return expenseList.size();
    }

    public void setExpenses(List<Expense> newExpenses) {
        this.expenseList = newExpenses;
        notifyDataSetChanged();
    }

    /**
     * Maps the Category string to the correct Drawable resource ID.
     */
    private int getIconResource(String category) {
        switch (category.toLowerCase(Locale.ROOT)) {
            case "income":
            case "salary deposit":
                return R.drawable.ic_income;
            case "travel":
            case "trip":
                return R.drawable.ic_trip;
            case "shopping":
            case "new laptop":
                return R.drawable.ic_shopping_cart;
            case "groceries":
            case "food":
                return R.drawable.ic_daily;
            case "fees":
            case "rent":
                return R.drawable.ic_fees;
            default:
                return R.drawable.ic_other;
        }
    }

    /**
     * ViewHolder holds references to all views in the expense_list_item.xml.
     */
    public static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView;
        TextView categoryDateTextView;
        TextView amountTextView;
        ImageView categoryIcon;
        ImageView deleteIcon; // New delete icon reference

        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.text_expense_name);
            categoryDateTextView = itemView.findViewById(R.id.text_category_date);
            amountTextView = itemView.findViewById(R.id.text_expense_amount);
            categoryIcon = itemView.findViewById(R.id.icon_category);
            deleteIcon = itemView.findViewById(R.id.icon_delete); // Initialize the delete icon
        }
    }
}