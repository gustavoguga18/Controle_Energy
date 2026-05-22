package com.gustavo.controle_energy;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.gustavo.controle_energy.fragments.DashboardFragment;
import com.gustavo.controle_energy.fragments.HomeFragment;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // TOOLBAR
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // MENU
        bottomNavigation =
                findViewById(R.id.bottomNavigation);

        // TELA INICIAL
        loadFragment(new HomeFragment());

        // TROCA DE TELAS
        bottomNavigation.setOnItemSelectedListener(item -> {

            if(item.getItemId() == R.id.menu_home){

                loadFragment(new HomeFragment());

                return true;
            }

            if(item.getItemId() == R.id.menu_dashboard){

                loadFragment(new DashboardFragment());

                return true;
            }

            return false;
        });
    }

    // CARREGAR FRAGMENT
    private void loadFragment(Fragment fragment){

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}