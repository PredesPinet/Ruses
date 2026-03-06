package com.example.ruses;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.ruses.adapter.CartAdapter;
import com.example.ruses.data.Product;
import com.example.ruses.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CartFragment extends Fragment implements CartAdapter.OnItemActionListener {

    private RecyclerView recyclerView;
    private CartAdapter adapter;
    private List<Product> products = new ArrayList<>();
    private LinearLayout emptyState;
    private EditText inputProduct;
    private FloatingActionButton fabDelete;
    private boolean isDeleteMode = false;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cart, container, false);

        recyclerView = view.findViewById(R.id.recycler_cart);
        emptyState = view.findViewById(R.id.empty_state);
        inputProduct = view.findViewById(R.id.input_product);
        fabDelete = view.findViewById(R.id.fab_delete);

        // Устанавливаем рандомную подсказку
        setRandomHint();

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new CartAdapter(products, this);
        recyclerView.setAdapter(adapter);

        // Кнопка удаления (изначально скрыта)
        fabDelete.hide();
        fabDelete.setOnClickListener(v -> {
            // Удаляем выбранные товары
            adapter.deleteSelected();
        });

        // Обработка ввода (Enter)
        inputProduct.setOnEditorActionListener((v, actionId, event) -> {
            if (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER) {
                addProduct();
                return true;
            }
            return false;
        });

        updateUI();
        return view;
    }

    private void setRandomHint() {
        String[] products = getResources().getStringArray(R.array.hint_products);
        Random random = new Random();

        // Выбираем 3 случайных индекса
        int index1 = random.nextInt(products.length);
        int index2 = random.nextInt(products.length);
        int index3 = random.nextInt(products.length);

        // Формируем подсказку
        String hint = products[index1] + ", " + products[index2] + ", " + products[index3];
        inputProduct.setHint(hint);
    }

    private void addProduct() {
        String name = inputProduct.getText().toString().trim();
        if (!name.isEmpty()) {
            Product product = new Product();
            product.setId(System.currentTimeMillis());
            product.setName(name);
            product.setChecked(false);
            product.setFavorite(false);
            product.setSelected(false);

            products.add(product);
            adapter.updateData(products);
            inputProduct.setText("");
            updateUI();

            // Обновляем подсказку после добавления
            setRandomHint();
        }
    }

    private void updateUI() {
        if (products.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            emptyState.setVisibility(View.VISIBLE);
            // Выходим из режима удаления если пусто
            if (isDeleteMode) {
                exitDeleteMode();
            }
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyState.setVisibility(View.GONE);
        }
    }

    private void enterDeleteMode() {
        isDeleteMode = true;
        adapter.setDeleteMode(true);
        fabDelete.show();
        Toast.makeText(getContext(), "Выберите товары для удаления", Toast.LENGTH_SHORT).show();
    }

    private void exitDeleteMode() {
        isDeleteMode = false;
        adapter.setDeleteMode(false);
        fabDelete.hide();

        // Снимаем выделение со всех товаров
        for (Product p : products) {
            p.setSelected(false);
        }
    }

    // Методы интерфейса CartAdapter.OnItemActionListener

    @Override
    public void onEdit(Product product, String newName) {
        product.setName(newName);
        adapter.updateData(products);
        Toast.makeText(getContext(), "Товар обновлен", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onItemLongClick(Product product) {
        // Входим в режим удаления при долгом нажатии
        if (!isDeleteMode) {
            enterDeleteMode();
            // Отмечаем текущий товар
            product.setSelected(true);
            adapter.notifyDataSetChanged();
            onSelectionChanged(); // обновляем кнопку
        }
    }

    @Override
    public void onSelectionChanged() {
        // Показываем количество выбранных
        int selectedCount = 0;
        for (Product p : products) {
            if (p.isSelected()) selectedCount++;
        }

        if (selectedCount > 0) {
            // Можно показать количество на кнопке
            fabDelete.show();
        } else {
            // Если ничего не выбрано - выходим из режима
            exitDeleteMode();
        }
    }

    @Override
    public void onDeleteSelected(List<Product> selectedProducts) {
        products.removeAll(selectedProducts);
        adapter.updateData(products);
        updateUI();
        exitDeleteMode();
        Toast.makeText(getContext(), "Удалено " + selectedProducts.size() + " товаров", Toast.LENGTH_SHORT).show();
    }

    // Обработка нажатия назад для выхода из режима удаления
    public boolean onBackPressed() {
        if (isDeleteMode) {
            exitDeleteMode();
            return true; // Мы обработали нажатие
        }
        return false; // Пусть система обработает
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Выходим из режима удаления при уничтожении фрагмента
        if (isDeleteMode) {
            exitDeleteMode();
        }
    }
}