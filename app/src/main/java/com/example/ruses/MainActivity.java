package com.example.ruses;

import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.example.ruses.R;

public class MainActivity extends AppCompatActivity {

    private CartFragment cartFragment;
    private FavoritesFragment favoritesFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        cartFragment = new CartFragment();
        favoritesFragment = new FavoritesFragment();

        // Загружаем первый фрагмент (Корзина)
        loadFragment(cartFragment);

        // Кнопки нижней панели
        Button btnCart = findViewById(R.id.btn_cart);
        Button btnFavorites = findViewById(R.id.btn_favorites);

        btnCart.setOnClickListener(v -> loadFragment(cartFragment));
        btnFavorites.setOnClickListener(v -> loadFragment(favoritesFragment));
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}