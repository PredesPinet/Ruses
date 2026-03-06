package com.example.ruses.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.ruses.R;
import com.example.ruses.data.FavoriteItem;
import java.util.List;

public class FavoritesAdapter extends RecyclerView.Adapter<FavoritesAdapter.ViewHolder> {

    private List<FavoriteItem> items;
    private boolean isDeleteMode = false;
    private OnItemActionListener listener;

    public interface OnItemActionListener {
        void onCheckboxClick(FavoriteItem item, boolean isChecked);
        void onItemLongClick(FavoriteItem item);
        void onItemClick(FavoriteItem item); // для обычного режима
        void onSelectionChanged();
        void onDeleteSelected(List<FavoriteItem> selectedItems);
    }

    public FavoritesAdapter(List<FavoriteItem> items, OnItemActionListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_favorite, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FavoriteItem item = items.get(position);

        holder.productName.setText(item.getName());
        holder.timerText.setText(item.getDaysInterval() + " дней");

        // Долгое нажатие для входа в режим удаления
        holder.itemView.setOnLongClickListener(v -> {
            if (!isDeleteMode && listener != null) {
                listener.onItemLongClick(item);
                return true;
            }
            return false;
        });

        // Обычный клик
        holder.itemView.setOnClickListener(v -> {
            if (isDeleteMode) {
                // В режиме удаления - отмечаем для удаления
                item.setSelected(!item.isSelected());
                if (item.isSelected()) {
                    holder.itemView.setBackgroundColor(Color.parseColor("#E8F5E9")); // зеленый
                } else {
                    holder.itemView.setBackgroundColor(Color.parseColor("#FFEBEE")); // красный
                }
                if (listener != null) {
                    listener.onSelectionChanged();
                }
            } else {
                // В обычном режиме - открываем редактирование
                if (listener != null) {
                    listener.onItemClick(item);
                }
            }
        });

        // В режиме удаления
        if (isDeleteMode) {
            if (item.isSelected()) {
                holder.itemView.setBackgroundColor(Color.parseColor("#E8F5E9")); // зеленый
            } else {
                holder.itemView.setBackgroundColor(Color.parseColor("#FFEBEE")); // красный
            }
        } else {
            // Проверяем, нужно ли показать, что время вышло
            if (item.shouldShowCross()) {
                holder.itemView.setBackgroundColor(Color.parseColor("#FFEBEE")); // светло-красный
                holder.timerText.setTextColor(Color.RED);
                holder.timerText.setText("Просрочено!");
            } else {
                holder.itemView.setBackgroundColor(Color.WHITE);
                holder.timerText.setTextColor(Color.parseColor("#999999"));
                holder.timerText.setText(item.getDaysInterval() + " дней");
            }
        }

        // Устанавливаем состояние чекбокса
        holder.checkbox.setChecked(item.isChecked());

        // Обработка чекбокса
        holder.checkbox.setOnCheckedChangeListener(null);
        holder.checkbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isDeleteMode) {
                // В режиме удаления чекбокс не используется для отметки
                // Он только для выбора
            } else {
                if (listener != null) {
                    listener.onCheckboxClick(item, isChecked);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void setDeleteMode(boolean enabled) {
        this.isDeleteMode = enabled;
        notifyDataSetChanged();
    }

    public void deleteSelected() {
        if (listener != null) {
            List<FavoriteItem> selected = new java.util.ArrayList<>();
            for (FavoriteItem item : items) {
                if (item.isSelected()) {
                    selected.add(item);
                }
            }
            listener.onDeleteSelected(selected);
        }
    }

    public void updateData(List<FavoriteItem> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView productName;
        TextView timerText;
        CheckBox checkbox;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            productName = itemView.findViewById(R.id.product_name);
            timerText = itemView.findViewById(R.id.timer_text);
            checkbox = itemView.findViewById(R.id.checkbox_favorite);
        }
    }
}