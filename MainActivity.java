package com.example.weatherinformer;

import android.content.Context;
import android.os.Bundle;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.example.weatherinformer.ui.WeatherFragment;

public class MainActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private EditText etCitySearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        toolbar = findViewById(R.id.toolbar);
        etCitySearch = findViewById(R.id.etCitySearch);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new WeatherFragment(), "WEATHER_FRAGMENT")
                    .commit();
        }

        ImageView ivRefresh = findViewById(R.id.ivRefresh);
        ivRefresh.setOnClickListener(v -> {
            WeatherFragment fragment = (WeatherFragment) getSupportFragmentManager().findFragmentByTag("WEATHER_FRAGMENT");
            if (fragment != null) {
                fragment.refreshWeather(ivRefresh);
            }
        });

        etCitySearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                String city = etCitySearch.getText().toString().trim();
                if (!city.isEmpty()) {
                    WeatherFragment fragment = (WeatherFragment) getSupportFragmentManager().findFragmentByTag("WEATHER_FRAGMENT");
                    if (fragment != null) {
                        fragment.searchByCity(city);
                        hideKeyboard();
                    }
                }
                return true;
            }
            return false;
        });
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(etCitySearch.getWindowToken(), 0);
        }
        etCitySearch.clearFocus();
    }

    public void updateSystemBarsColor(int color) {
        if (toolbar != null) {
            toolbar.setBackgroundColor(color);
        }
        Window window = getWindow();
        window.setStatusBarColor(color);
    }
}
