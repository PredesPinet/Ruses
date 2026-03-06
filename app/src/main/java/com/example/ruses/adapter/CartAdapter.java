package com.example.ruses.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import com.example.ruses.R;
import com.example.ruses.data.Product;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    private List<Product> products;
    private boolean isDeleteMode = false;
    private OnItemActionListener listener;

    // ИНТЕРФЕЙС ДОЛЖЕН БЫТЬ ЗДЕСЬ
    public interface OnItemActionListener {
        void onEdit(Product product, String newName);
        void onItemLongClick(Product product);  // Долгое нажатие
        void onSelectionChanged();
        void onDeleteSelected(List<Product> selectedProducts);
    }

    public CartAdapter(List<Product> products, OnItemActionListener listener) {
        this.products = products;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = products.get(position);
        holder.productName.setText(product.getName());

        // Долгое нажатие для входа в режим удаления
        holder.itemView.setOnLongClickListener(v -> {
            if (!isDeleteMode && listener != null) {
                listener.onItemLongClick(product);
                return true;
            }
            return false;
        });

        // В режиме удаления
        if (isDeleteMode) {
            holder.btnEdit.setVisibility(View.GONE);

            // Устанавливаем цвет в зависимости от отметки
            if (product.isSelected()) {
                // Отмечен - зеленый
                holder.itemView.setBackgroundColor(Color.parseColor("#E8F5E9"));
                holder.checkboxSelect.setChecked(true);
            } else {
                // Не отмечен - красный
                holder.itemView.setBackgroundColor(Color.parseColor("#FFEBEE"));
                holder.checkboxSelect.setChecked(false);
            }
        }
        // Обычный режим
        else {
            holder.btnEdit.setVisibility(View.VISIBLE);
            holder.itemView.setBackgroundColor(Color.WHITE);

            // В обычном режиме галочка просто отмечает товар
            holder.checkboxSelect.setChecked(product.isChecked());
        }

        // Обработка чекбокса
        holder.checkboxSelect.setOnCheckedChangeListener(null);
        holder.checkboxSelect.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isDeleteMode) {
                // В режиме удаления - выбираем для удаления
                product.setSelected(isChecked);

                // Меняем цвет сразу при клике
                if (isChecked) {
                    holder.itemView.setBackgroundColor(Color.parseColor("#E8F5E9")); // зеленый
                } else {
                    holder.itemView.setBackgroundColor(Color.parseColor("#FFEBEE")); // красный
                }

                if (listener != null) {
                    listener.onSelectionChanged();
                }
            } else {
                // В обычном режиме - просто отмечаем товар
                product.setChecked(isChecked);
            }
        });

        // Обработка редактирования
        holder.btnEdit.setOnClickListener(v -> {
            showEditDialog(holder.itemView, product);
        });
    }

    private void showEditDialog(View view, Product product) {
        AlertDialog.Builder builder = new AlertDialog.Builder(view.getContext());
        builder.setTitle("Редактировать товар");

        final EditText input = new EditText(view.getContext());
        input.setText(product.getName());
        builder.setView(input);

        builder.setPositiveButton("Сохранить", (dialog, which) -> {
            String newName = input.getText().toString().trim();
            if (!newName.isEmpty() && listener != null) {
                listener.onEdit(product, newName);
            }
        });
        builder.setNegativeButton("Отмена", null);
        builder.show();
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    public void setDeleteMode(boolean enabled) {
        this.isDeleteMode = enabled;
        notifyDataSetChanged();
    }

    public void deleteSelected() {
        if (listener != null) {
            List<Product> selected = new java.util.ArrayList<>();
            for (Product p : products) {
                if (p.isSelected()) {
                    selected.add(p);
                }
            }
            listener.onDeleteSelected(selected);
        }
    }

    public void updateData(List<Product> newProducts) {
        this.products = newProducts;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageButton btnEdit;
        TextView productName;
        CheckBox checkboxSelect;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            btnEdit = itemView.findViewById(R.id.btn_edit);
            productName = itemView.findViewById(R.id.product_name);
            checkboxSelect = itemView.findViewById(R.id.checkbox_select);
        }
    }
}