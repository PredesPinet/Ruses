package com.example.ruses;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.ruses.adapter.FavoritesAdapter;
import com.example.ruses.data.FavoriteItem;
import com.example.ruses.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class FavoritesFragment extends Fragment implements FavoritesAdapter.OnItemActionListener {

    private RecyclerView recyclerView;
    private FavoritesAdapter adapter;
    private List<FavoriteItem> items = new ArrayList<>();
    private LinearLayout emptyState;
    private FloatingActionButton fabAdd;
    private FloatingActionButton fabDelete;
    private boolean isDeleteMode = false;
    private Handler handler = new Handler(Looper.getMainLooper());
    private Timer timer;

    private static final String PREFS_NAME = "favorites_prefs";
    private static final String FAVORITES_KEY = "favorites_list";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_favorites, container, false);

        recyclerView = view.findViewById(R.id.recycler_favorites);
        emptyState = view.findViewById(R.id.empty_state);
        fabAdd = view.findViewById(R.id.fab_add_favorite);
        fabDelete = view.findViewById(R.id.fab_delete_favorite);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Загружаем сохраненные данные
        loadFavorites();

        adapter = new FavoritesAdapter(items, this);
        recyclerView.setAdapter(adapter);

        fabAdd.setOnClickListener(v -> showAddFavoriteDialog());

        // Кнопка удаления
        fabDelete.hide();
        fabDelete.setOnClickListener(v -> {
            adapter.deleteSelected();
        });

        // Запускаем проверку полуночи
        startMidnightChecker();

        updateUI();
        return view;
    }

    // Сохранение данных
    private void saveFavorites() {
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        Gson gson = new Gson();
        String json = gson.toJson(items);
        editor.putString(FAVORITES_KEY, json);
        editor.apply();
    }

    // Загрузка данных
    private void loadFavorites() {
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        Gson gson = new Gson();
        String json = prefs.getString(FAVORITES_KEY, "");

        if (!json.isEmpty()) {
            Type type = new TypeToken<List<FavoriteItem>>(){}.getType();
            items = gson.fromJson(json, type);
        } else {
            items = new ArrayList<>();
            addTestData();
        }

        if (items == null) {
            items = new ArrayList<>();
        }
    }

    // Добавление тестовых данных
    private void addTestData() {
        FavoriteItem bread = new FavoriteItem(1, "Хлеб", 3);
        FavoriteItem milk = new FavoriteItem(2, "Молоко", 7);
        milk.setLastResetTime(System.currentTimeMillis() - (8 * 24 * 60 * 60 * 1000L));
        items.add(bread);
        items.add(milk);
        saveFavorites();
    }

    private void startMidnightChecker() {
        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                checkMidnight();
            }
        }, 0, 60 * 60 * 1000);
    }

    private void checkMidnight() {
        Calendar now = Calendar.getInstance();
        if (now.get(Calendar.HOUR_OF_DAY) == 0 && now.get(Calendar.MINUTE) == 0) {
            handler.post(() -> {
                for (FavoriteItem item : items) {
                    item.resetAtMidnight();
                }
                adapter.updateData(items);
                saveFavorites();
                Toast.makeText(getContext(), "Таймеры сброшены", Toast.LENGTH_SHORT).show();
            });
        }
    }

    private void showAddFavoriteDialog() {
        Dialog dialog = new Dialog(getContext());
        dialog.setContentView(R.layout.dialog_add_favorite);

        EditText editName = dialog.findViewById(R.id.edit_product_name);
        EditText editNumber = dialog.findViewById(R.id.edit_number);
        Spinner spinnerPeriod = dialog.findViewById(R.id.spinner_period);
        Button btnCancel = dialog.findViewById(R.id.btn_cancel);
        Button btnAdd = dialog.findViewById(R.id.btn_add);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(getContext(),
                R.array.periods_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPeriod.setAdapter(adapter);

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnAdd.setOnClickListener(v -> {
            String name = editName.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(getContext(), "Введите название", Toast.LENGTH_SHORT).show();
                return;
            }

            String numberStr = editNumber.getText().toString().trim();
            if (numberStr.isEmpty()) {
                Toast.makeText(getContext(), "Введите число", Toast.LENGTH_SHORT).show();
                return;
            }

            int number;
            try {
                number = Integer.parseInt(numberStr);
            } catch (NumberFormatException e) {
                Toast.makeText(getContext(), "Введите корректное число", Toast.LENGTH_SHORT).show();
                return;
            }

            if (number <= 0) {
                Toast.makeText(getContext(), "Число должно быть больше 0", Toast.LENGTH_SHORT).show();
                return;
            }

            String selectedPeriod = spinnerPeriod.getSelectedItem().toString();
            int days = number;

            if (selectedPeriod.equals("Неделя")) {
                days = number * 7;
            } else if (selectedPeriod.equals("Месяц")) {
                days = number * 30;
            }

            FavoriteItem item = new FavoriteItem(
                    System.currentTimeMillis(),
                    name,
                    days
            );

            items.add(item);
            this.adapter.updateData(items);
            saveFavorites();
            updateUI();
            dialog.dismiss();
            Toast.makeText(getContext(), "Товар добавлен в избранное", Toast.LENGTH_SHORT).show();
        });

        dialog.show();
    }

    private void showEditIntervalDialog(FavoriteItem item) {
        Dialog dialog = new Dialog(getContext());
        dialog.setContentView(R.layout.dialog_add_favorite);
        dialog.setTitle("Изменить интервал");

        EditText editName = dialog.findViewById(R.id.edit_product_name);
        EditText editNumber = dialog.findViewById(R.id.edit_number);
        Spinner spinnerPeriod = dialog.findViewById(R.id.spinner_period);
        Button btnCancel = dialog.findViewById(R.id.btn_cancel);
        Button btnAdd = dialog.findViewById(R.id.btn_add);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(getContext(),
                R.array.periods_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPeriod.setAdapter(adapter);

        editName.setText(item.getName());
        editName.setSelection(editName.getText().length());

        int days = item.getDaysInterval();

        if (days % 30 == 0 && days >= 30) {
            editNumber.setText(String.valueOf(days / 30));
            spinnerPeriod.setSelection(2);
        } else if (days % 7 == 0 && days >= 7) {
            editNumber.setText(String.valueOf(days / 7));
            spinnerPeriod.setSelection(1);
        } else {
            editNumber.setText(String.valueOf(days));
            spinnerPeriod.setSelection(0);
        }

        btnAdd.setText("Сохранить");

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnAdd.setOnClickListener(v -> {
            String name = editName.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(getContext(), "Введите название", Toast.LENGTH_SHORT).show();
                return;
            }

            String numberStr = editNumber.getText().toString().trim();
            if (numberStr.isEmpty()) {
                Toast.makeText(getContext(), "Введите число", Toast.LENGTH_SHORT).show();
                return;
            }

            int number;
            try {
                number = Integer.parseInt(numberStr);
            } catch (NumberFormatException e) {
                Toast.makeText(getContext(), "Введите корректное число", Toast.LENGTH_SHORT).show();
                return;
            }

            if (number <= 0) {
                Toast.makeText(getContext(), "Число должно быть больше 0", Toast.LENGTH_SHORT).show();
                return;
            }

            String selectedPeriod = spinnerPeriod.getSelectedItem().toString();
            int daysNew = number;

            if (selectedPeriod.equals("Неделя")) {
                daysNew = number * 7;
            } else if (selectedPeriod.equals("Месяц")) {
                daysNew = number * 30;
            }

            item.setName(name);
            item.setDaysInterval(daysNew);
            this.adapter.updateData(items);
            saveFavorites();
            dialog.dismiss();
            Toast.makeText(getContext(), "Интервал обновлен", Toast.LENGTH_SHORT).show();
        });

        dialog.show();
    }

    private void enterDeleteMode() {
        isDeleteMode = true;
        adapter.setDeleteMode(true);
        fabAdd.hide();
        fabDelete.show();
        Toast.makeText(getContext(), "Выберите товары для удаления", Toast.LENGTH_SHORT).show();
    }

    private void exitDeleteMode() {
        isDeleteMode = false;
        adapter.setDeleteMode(false);
        fabAdd.show();
        fabDelete.hide();

        for (FavoriteItem item : items) {
            item.setSelected(false);
        }
    }

    private void updateUI() {
        if (items == null || items.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            emptyState.setVisibility(View.VISIBLE);
            if (isDeleteMode) {
                exitDeleteMode();
            }
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyState.setVisibility(View.GONE);
        }
    }

    @Override
    public void onCheckboxClick(FavoriteItem item, boolean isChecked) {
        item.setChecked(isChecked);
        adapter.updateData(items);
        saveFavorites();
    }

    @Override
    public void onItemLongClick(FavoriteItem item) {
        if (!isDeleteMode) {
            enterDeleteMode();
            item.setSelected(true);
            adapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onItemClick(FavoriteItem item) {
        if (!isDeleteMode) {
            showEditIntervalDialog(item);
        }
    }

    @Override
    public void onSelectionChanged() {
        int selectedCount = 0;
        for (FavoriteItem item : items) {
            if (item.isSelected()) selectedCount++;
        }

        if (selectedCount == 0) {
            exitDeleteMode();
        }
    }

    @Override
    public void onDeleteSelected(List<FavoriteItem> selectedItems) {
        items.removeAll(selectedItems);
        adapter.updateData(items);
        saveFavorites();
        updateUI();
        exitDeleteMode();
        Toast.makeText(getContext(), "Удалено " + selectedItems.size() + " товаров", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (timer != null) {
            timer.cancel();
        }
    }
}