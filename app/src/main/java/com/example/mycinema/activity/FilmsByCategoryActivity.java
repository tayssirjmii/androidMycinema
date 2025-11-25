package com.example.mycinema.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.mycinema.R;
import com.example.mycinema.adapter.FilmListAdapter;
import com.example.mycinema.dbhelper.DatabaseHelper;
import com.example.mycinema.model.Film;
import java.util.ArrayList;
import java.util.List;

public class FilmsByCategoryActivity extends AppCompatActivity {
    private Spinner spCategories;
    private ListView lvFilms;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_films_by_category);

        initializeViews();
        setupDatabase();
        chargerCategories();
        setupSpinnerListener();
    }

    private void initializeViews() {
        spCategories = findViewById(R.id.spCategories);
        lvFilms = findViewById(R.id.lvFilms);

        if (spCategories == null || lvFilms == null) {
            Toast.makeText(this, "Erreur: Layout incomplet", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void setupDatabase() {
        try {
            dbHelper = new DatabaseHelper(this);
        } catch (Exception e) {
            Toast.makeText(this, "Erreur d'initialisation de la base de données", Toast.LENGTH_LONG).show();
            e.printStackTrace();
            finish();
        }
    }

    private void setupSpinnerListener() {
        spCategories.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0) {
                    chargerFilmsParCategorie();
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }

    private void chargerCategories() {
        List<String> categories = new ArrayList<>();
        categories.add("Toutes les catégories");

        try {
            List<String> categoriesFromDB = dbHelper.getDistinctCategories();
            categories.addAll(categoriesFromDB);

            if (categories.size() == 1) {
                Toast.makeText(this, "Aucune catégorie trouvée dans la base", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Toast.makeText(this, "Erreur de chargement des catégories: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategories.setAdapter(adapter);

        if (categories.size() > 1) {
            chargerFilmsParCategorie();
        }
    }

    private void chargerFilmsParCategorie() {
        if (spCategories.getSelectedItem() == null) {
            return;
        }

        String categorieSelectionnee = spCategories.getSelectedItem().toString();
        List<Film> films = new ArrayList<>();

        try {
            if ("Toutes les catégories".equals(categorieSelectionnee)) {
                films = dbHelper.getAllFilms();
            } else {
                films = dbHelper.getFilmsByCategory(categorieSelectionnee);
            }

            if (!films.isEmpty()) {
                FilmListAdapter adapter = new FilmListAdapter(this, films);
                lvFilms.setAdapter(adapter);

                String message = films.size() + " film(s) trouvé(s)";
                if (!"Toutes les catégories".equals(categorieSelectionnee)) {
                    message += " dans " + categorieSelectionnee;
                }
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            } else {
                lvFilms.setAdapter(null);
                String message = "Aucun film trouvé";
                if (!"Toutes les catégories".equals(categorieSelectionnee)) {
                    message += " dans " + categorieSelectionnee;
                }
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Erreur lors du chargement: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}