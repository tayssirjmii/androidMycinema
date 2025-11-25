package com.example.mycinema.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.mycinema.R;

public class AdminMainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_main);

        setupToolbar();
        initializeButtons();
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.topAppBar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("MyCinema - Administration");
        }
    }

    private void initializeButtons() {
        Button btnManageFilms = findViewById(R.id.btnManageFilms);
        Button btnManageSalles = findViewById(R.id.btnManageSalles);
        Button btnManageSeances = findViewById(R.id.btnManageSeances);
        Button btnViewReservations = findViewById(R.id.btnViewReservations);

        btnManageFilms.setOnClickListener(v ->
                startActivity(new Intent(this, ManageFilmsActivity.class))
        );

        btnManageSalles.setOnClickListener(v ->
                startActivity(new Intent(this, ManageSallesActivity.class))
        );

        btnManageSeances.setOnClickListener(v ->
                startActivity(new Intent(this, ManageSeancesActivity.class))
        );

        // CORRECTION : Ouvrir ViewReservationsActivity au lieu du Toast
        btnViewReservations.setOnClickListener(v ->
                startActivity(new Intent(this, ViewReservationsActivity.class))
        );
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_admin_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_logout) {
            logout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        SharedPreferences prefs = getSharedPreferences("MyCinemaPrefs", MODE_PRIVATE);
        prefs.edit().clear().apply();

        Toast.makeText(this, "Déconnexion réussie", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}