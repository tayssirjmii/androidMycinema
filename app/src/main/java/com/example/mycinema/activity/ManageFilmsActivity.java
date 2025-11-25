package com.example.mycinema.activity;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.mycinema.R;
import com.example.mycinema.adapter.FilmListAdapter;
import com.example.mycinema.dbhelper.DatabaseHelper;
import com.example.mycinema.model.Film;
import java.util.List;

public class ManageFilmsActivity extends AppCompatActivity {
    private EditText etTitre, etDuree;
    private Spinner spCategorie;
    private Button btnAjouter, btnModifier, btnAnnuler;
    private ListView lvFilms;
    private DatabaseHelper dbHelper;
    private int filmIdEnCours = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_films);

        try {
            dbHelper = new DatabaseHelper(this);
            initializeViews();
            setupSpinner();
            setupButtons();
            chargerFilms();
            resetForm();

        } catch (Exception e) {
            Toast.makeText(this, "Erreur d'initialisation: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
            finish();
        }
    }

    private void initializeViews() {
        etTitre = findViewById(R.id.etTitre);
        etDuree = findViewById(R.id.etDuree);
        spCategorie = findViewById(R.id.spCategorie);
        btnAjouter = findViewById(R.id.btnAjouter);
        btnModifier = findViewById(R.id.btnModifier);
        btnAnnuler = findViewById(R.id.btnAnnuler);
        lvFilms = findViewById(R.id.lvFilms);

        if (etTitre == null || etDuree == null || spCategorie == null ||
                btnAjouter == null || btnModifier == null || btnAnnuler == null || lvFilms == null) {
            Toast.makeText(this, "Erreur: Layout incomplet", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    @SuppressWarnings("unchecked")
    private void setupSpinner() {
        try {
            String[] categories = {"Action", "Comédie", "Drame", "Science-Fiction", "Horreur", "Musical", "Aventure"};
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_item, categories);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spCategorie.setAdapter(adapter);
        } catch (Exception e) {
            Toast.makeText(this, "Erreur spinner: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void setupButtons() {
        btnAjouter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ajouterFilm();
            }
        });

        btnModifier.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                modifierFilm();
            }
        });

        btnAnnuler.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetForm();
            }
        });

        lvFilms.setOnItemClickListener((parent, view, position, id) -> {
            try {
                Film film = (Film) parent.getItemAtPosition(position);
                if (film != null) {
                    showFilmOptions(film.getId(), film.getTitre());
                }
            } catch (Exception e) {
                Toast.makeText(ManageFilmsActivity.this, "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            }
        });
    }

    private void showFilmOptions(int filmId, String titre) {
        CharSequence[] options = {"Modifier", "Supprimer", "Annuler"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Options pour: " + titre);
        builder.setItems(options, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                switch (which) {
                    case 0:
                        chargerFilmPourModification(filmId);
                        break;
                    case 1:
                        confirmerSuppression(filmId, titre);
                        break;
                    case 2:
                        dialog.dismiss();
                        break;
                }
            }
        });
        builder.show();
    }

    private void chargerFilmPourModification(int filmId) {
        try {
            Film film = dbHelper.getFilmById(filmId);
            if (film != null) {
                filmIdEnCours = filmId;
                etTitre.setText(film.getTitre());
                etDuree.setText(String.valueOf(film.getDuree()));

                String categorie = film.getCategorie();
                ArrayAdapter<String> adapter = (ArrayAdapter<String>) spCategorie.getAdapter();
                if (adapter != null && categorie != null) {
                    int position = adapter.getPosition(categorie);
                    if (position >= 0) {
                        spCategorie.setSelection(position);
                    }
                }

                btnAjouter.setVisibility(View.GONE);
                btnModifier.setVisibility(View.VISIBLE);
                btnAnnuler.setVisibility(View.VISIBLE);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Erreur lors du chargement: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmerSuppression(int filmId, String titre) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Confirmation");
        builder.setMessage("Supprimer \"" + titre + "\" ?");
        builder.setPositiveButton("Supprimer", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                supprimerFilm(filmId);
            }
        });
        builder.setNegativeButton("Annuler", null);
        builder.show();
    }

    private void ajouterFilm() {
        try {
            String titre = etTitre.getText().toString().trim();
            String dureeStr = etDuree.getText().toString().trim();
            String categorie = spCategorie.getSelectedItem().toString();

            if (titre.isEmpty() || dureeStr.isEmpty()) {
                Toast.makeText(this, "Remplir tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }

            int duree = Integer.parseInt(dureeStr);
            if (duree <= 0) {
                Toast.makeText(this, "Durée doit être > 0", Toast.LENGTH_SHORT).show();
                return;
            }

            Film film = new Film(titre, duree, categorie);
            long result = dbHelper.addFilm(film);

            if (result != -1) {
                Toast.makeText(this, "Film ajouté", Toast.LENGTH_SHORT).show();
                resetForm();
                chargerFilms();
            } else {
                Toast.makeText(this, "Erreur d'ajout", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Durée invalide", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void modifierFilm() {
        try {
            String titre = etTitre.getText().toString().trim();
            String dureeStr = etDuree.getText().toString().trim();
            String categorie = spCategorie.getSelectedItem().toString();

            if (titre.isEmpty() || dureeStr.isEmpty()) {
                Toast.makeText(this, "Remplir tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }

            int duree = Integer.parseInt(dureeStr);
            Film film = new Film(titre, duree, categorie);
            film.setId(filmIdEnCours);

            int result = dbHelper.updateFilm(film);

            if (result > 0) {
                Toast.makeText(this, "Film modifié", Toast.LENGTH_SHORT).show();
                resetForm();
                chargerFilms();
            } else {
                Toast.makeText(this, "Erreur de modification", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Durée invalide", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void supprimerFilm(int filmId) {
        try {
            dbHelper.deleteFilm(filmId);
            Toast.makeText(this, "Film supprimé", Toast.LENGTH_SHORT).show();
            chargerFilms();
        } catch (Exception e) {
            Toast.makeText(this, "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void resetForm() {
        etTitre.setText("");
        etDuree.setText("");
        if (spCategorie.getAdapter() != null && spCategorie.getAdapter().getCount() > 0) {
            spCategorie.setSelection(0);
        }
        filmIdEnCours = -1;

        btnAjouter.setVisibility(View.VISIBLE);
        btnModifier.setVisibility(View.GONE);
        btnAnnuler.setVisibility(View.GONE);
    }

    private void chargerFilms() {
        try {
            List<Film> films = dbHelper.getAllFilms();

            if (films == null || films.isEmpty()) {
                Toast.makeText(this, "Aucun film trouvé", Toast.LENGTH_SHORT).show();
            }

            FilmListAdapter adapter = new FilmListAdapter(this, films);
            lvFilms.setAdapter(adapter);

        } catch (Exception e) {
            Toast.makeText(this, "Erreur chargement : " + e.getMessage(), Toast.LENGTH_LONG).show();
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