package com.example.p1.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.p1.R;
import com.example.p1.models.Expense;

import java.util.List;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ViewHolder> {

    private List<Expense> expenses;
    private Context context;
    private OnExpenseClickListener listener;

    public interface OnExpenseClickListener {
        void onExpenseClick(Expense expense);
        void onExpenseLongClick(Expense expense);
    }

    public ExpenseAdapter(Context context, List<Expense> expenses, OnExpenseClickListener listener) {
        this.context = context;
        this.expenses = expenses;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.expense_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Expense expense = expenses.get(position);

        // Afficher le titre
        holder.title.setText(expense.getTitle() != null ? expense.getTitle() : "Sans titre");

        // Afficher la catégorie
        holder.category.setText(expense.getCategory() != null ? expense.getCategory() : "Non catégorisé");

        // Afficher le montant
        holder.amount.setText(String.format("%.2f DT", expense.getAmount()));

        // Afficher la date
        holder.date.setText(expense.getDate() != null ? expense.getDate() : "");

        // Choisir l'icône selon la catégorie
        setIconByCategory(holder.icon, expense.getCategory());
    }

    private void setIconByCategory(ImageView icon, String category) {
        if (category == null) {
            icon.setImageResource(R.drawable.ic_other);
            return;
        }

        String cat = category.toLowerCase();

        if (cat.contains("nourriture") || cat.contains("food") || cat.contains("alimentation")) {
            icon.setImageResource(R.drawable.ic_food);
        } else if (cat.contains("transport") || cat.contains("voiture") || cat.contains("bus") || cat.contains("taxi")) {
            icon.setImageResource(R.drawable.ic_transport);
        } else if (cat.contains("shopping") || cat.contains("achat") || cat.contains("magasin") || cat.contains("vêtement") || cat.contains("vetement")) {
            icon.setImageResource(R.drawable.ic_shopping);
        } else if (cat.contains("santé") || cat.contains("sante") || cat.contains("health") || cat.contains("médecin") || cat.contains("medecin") || cat.contains("hôpital") || cat.contains("hopital")) {
            icon.setImageResource(R.drawable.ic_health);
        } else if (cat.contains("logement") || cat.contains("home") || cat.contains("maison") || cat.contains("appartement") || cat.contains("loyer")) {
            icon.setImageResource(R.drawable.ic_home);
        } else if (cat.contains("loisirs") || cat.contains("divertissement") || cat.contains("entertainment") || cat.contains("cinéma") || cat.contains("cinema") || cat.contains("sport")) {
            icon.setImageResource(R.drawable.ic_entertainment);
        } else if (cat.contains("éducation") || cat.contains("education") || cat.contains("école") || cat.contains("ecole") || cat.contains("livre") || cat.contains("formation")) {
            icon.setImageResource(R.drawable.ic_education);
        } else if (cat.contains("factures") || cat.contains("bills") || cat.contains("électricité") || cat.contains("electricite") || cat.contains("eau") || cat.contains("internet")) {
            icon.setImageResource(R.drawable.ic_bills);
        } else {
            icon.setImageResource(R.drawable.ic_other);
        }
    }

    @Override
    public int getItemCount() {
        return expenses != null ? expenses.size() : 0;
    }

    public void updateList(List<Expense> newList) {
        this.expenses = newList;
        notifyDataSetChanged();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        ImageView icon;
        TextView title, category, amount, date;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.expenseIcon);
            title = itemView.findViewById(R.id.expenseTitle);
            category = itemView.findViewById(R.id.expenseCategory);
            amount = itemView.findViewById(R.id.expenseAmount);
            date = itemView.findViewById(R.id.expenseDate);

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onExpenseClick(expenses.get(position));
                    }
                }
            });

            itemView.setOnLongClickListener(v -> {
                if (listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onExpenseLongClick(expenses.get(position));
                        return true;
                    }
                }
                return false;
            });
        }
    }
}