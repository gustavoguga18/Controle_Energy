package com.gustavo.controle_energy;

import android.content.Intent;
import android.os.Bundle;
import android.widget.PopupMenu;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import com.gustavo.controle_energy.fragments.DashboardFragment;
import com.gustavo.controle_energy.fragments.HomeFragment;

import de.hdodenhof.circleimageview.CircleImageView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;

    private CircleImageView imgPerfil;

    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // FIREBASE
        auth = FirebaseAuth.getInstance();

        // TOOLBAR
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // FOTO PERFIL
        imgPerfil = findViewById(R.id.imgPerfil);

        // USUÁRIO LOGADO
        FirebaseUser user = auth.getCurrentUser();

        // CARREGAR FOTO GOOGLE
        if (user != null && user.getPhotoUrl() != null) {

            Glide.with(this)
                    .load(user.getPhotoUrl())
                    .into(imgPerfil);
        }

        // MENU PERFIL
        imgPerfil.setOnClickListener(v -> {

            PopupMenu popupMenu =
                    new PopupMenu(
                            MainActivity.this,
                            imgPerfil
                    );

            popupMenu.getMenu().add("Minha Conta");

            popupMenu.getMenu().add("Sair");

            popupMenu.setOnMenuItemClickListener(item -> {

                String titulo =
                        item.getTitle().toString();

                // MINHA CONTA
                if (titulo.equals("Minha Conta")) {

                    return true;
                }

                // LOGOUT
                if (titulo.equals("Sair")) {

                    auth.signOut();

                    startActivity(
                            new Intent(
                                    MainActivity.this,
                                    LoginActivity.class
                            )
                    );

                    finish();

                    return true;
                }

                return false;
            });

            popupMenu.show();
        });

        // MENU INFERIOR
        bottomNavigation =
                findViewById(R.id.bottomNavigation);

        // TELA INICIAL
        loadFragment(new HomeFragment());

        // NAVEGAÇÃO
        bottomNavigation.setOnItemSelectedListener(item -> {

            // HOME
            if (item.getItemId() == R.id.menu_home) {

                loadFragment(new HomeFragment());

                return true;
            }

            // DASHBOARD
            if (item.getItemId() == R.id.menu_dashboard) {

                loadFragment(new DashboardFragment());

                return true;
            }

            return false;
        });
    }

    // TROCAR FRAGMENT
    private void loadFragment(Fragment fragment) {

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}