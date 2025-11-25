package com.example.mycinema.activity;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TimePicker;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.mycinema.R;
import com.example.mycinema.adapter.SeanceListAdapter;
import com.example.mycinema.dbhelper.DatabaseHelper;
import com.example.mycinema.model.Film;
import com.example.mycinema.model.Salle;
import com.example.mycinema.model.Seance;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class ManageSeancesActivity extends AppCompatActivity {
    private Spinner spFilm, spSalle;
    private EditText etDate, etHeure;
    private Button btnAjouter, btnModifier, btnAnnuler, btnCalendar, btnTime;
    private ListView lvSeances;
    private DatabaseHelper dbHelper;
    private int seanceIdEnCours = -1;
    private List<Film> filmsList;
    private List<Salle> sallesList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_seances);

        try {
            dbHelper = new DatabaseHelper(this);
            filmsList = new ArrayList<>();
            sallesList = new ArrayList<>();
            initializeViews();
            setupSpinners();
            setupButtons();
            chargerSeances();
            resetForm();

        } catch (Exception e) {
            Toast.makeText(this, "Erreur d'initialisation: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
            finish();
        }
    }

    private void initializeViews() {
        spFilm = findViewById(R.id.spFilm);
        spSalle = findViewById(R.id.spSalle);
        etDate = findViewById(R.id.etDate);
        etHeure = findViewById(R.id.etHeure);
        btnAjouter = findViewById(R.id.btnAjouter);
        btnModifier = findViewById(R.id.btnModifier);
        btnAnnuler = findViewById(R.id.btnAnnuler);
        btnCalendar = findViewById(R.id.btnCalendar);
        btnTime = findViewById(R.id.btnTime);
        lvSeances = findViewById(R.id.lvSeances);
    }

    private void setupSpinners() {
        try {
            // Charger les films
            filmsList = dbHelper.getAllFilms();
            List<String> filmTitles = new ArrayList<>();
            filmTitles.add("Sélectionner un film");
            for (Film film : filmsList) {
                filmTitles.add(film.getTitre() + " (" + film.getDuree() + " min)");
            }

            ArrayAdapter<String> filmAdapter = new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_item, filmTitles);
            filmAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spFilm.setAdapter(filmAdapter);

            // Charger les salles
            sallesList = dbHelper.getAllSalles();
            List<String> salleNumbers = new ArrayList<>();
            salleNumbers.add("Sélectionner une salle");
            for (Salle salle : sallesList) {
                salleNumbers.add("Salle " + salle.getNumero() + " (" + salle.getCapacite() + " places)");
            }

            ArrayAdapter<String> salleAdapter = new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_item, salleNumbers);
            salleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spSalle.setAdapter(salleAdapter);

        } catch (Exception e) {
            Toast.makeText(this, "Erreur spinners: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private void setupButtons() {
        btnAjouter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ajouterSeance();
            }
        });

        btnModifier.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                modifierSeance();
            }
        });

        btnAnnuler.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetForm();
            }
        });

        // Gestion du calendrier pour la date
        btnCalendar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker();
            }
        });

        // Gestion du sélecteur d'heure
        btnTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showTimePicker();
            }
        });

        // Gestion du clic sur le champ date
        etDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker();
            }
        });

        // Gestion du clic sur le champ heure
        etHeure.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showTimePicker();
            }
        });

        lvSeances.setOnItemClickListener((parent, view, position, id) -> {
            try {
                Seance seance = (Seance) parent.getItemAtPosition(position);
                if (seance != null) {
                    showSeanceOptions(seance.getId());
                }
            } catch (Exception e) {
                Toast.makeText(ManageSeancesActivity.this, "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showDatePicker() {
        try {
            // Obtenir la date actuelle
            final Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            // Vérifier s'il y a déjà une date sélectionnée
            String currentDate = etDate.getText().toString().trim();
            if (!currentDate.isEmpty() && currentDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
                String[] dateParts = currentDate.split("-");
                year = Integer.parseInt(dateParts[0]);
                month = Integer.parseInt(dateParts[1]) - 1; // Calendar.MONTH commence à 0
                day = Integer.parseInt(dateParts[2]);
            }

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    this,
                    new DatePickerDialog.OnDateSetListener() {
                        @Override
                        public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                            // Formater la date en YYYY-MM-DD
                            String selectedDate = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);
                            etDate.setText(selectedDate);
                        }
                    },
                    year, month, day
            );

            // Définir la date minimale (aujourd'hui)
            datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);

            datePickerDialog.show();
        } catch (Exception e) {
            Toast.makeText(this, "Erreur calendrier: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private void showTimePicker() {
        try {
            // Obtenir l'heure actuelle
            final Calendar calendar = Calendar.getInstance();
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);

            // Vérifier s'il y a déjà une heure sélectionnée
            String currentTime = etHeure.getText().toString().trim();
            if (!currentTime.isEmpty() && currentTime.matches("\\d{2}:\\d{2}")) {
                String[] timeParts = currentTime.split(":");
                hour = Integer.parseInt(timeParts[0]);
                minute = Integer.parseInt(timeParts[1]);
            }

            TimePickerDialog timePickerDialog = new TimePickerDialog(
                    this,
                    new TimePickerDialog.OnTimeSetListener() {
                        @Override
                        public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                            // Formater l'heure en HH:MM
                            String selectedTime = String.format("%02d:%02d", hourOfDay, minute);
                            etHeure.setText(selectedTime);
                        }
                    },
                    hour, minute, true // true pour le format 24h
            );

            timePickerDialog.setTitle("Sélectionner l'heure");
            timePickerDialog.show();
        } catch (Exception e) {
            Toast.makeText(this, "Erreur sélecteur d'heure: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private void showSeanceOptions(int seanceId) {
        CharSequence[] options = {"Modifier", "Supprimer", "Annuler"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Options séance");
        builder.setItems(options, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                switch (which) {
                    case 0:
                        chargerSeancePourModification(seanceId);
                        break;
                    case 1:
                        confirmerSuppression(seanceId);
                        break;
                    case 2:
                        dialog.dismiss();
                        break;
                }
            }
        });
        builder.show();
    }

    private void chargerSeancePourModification(int seanceId) {
        try {
            Seance seance = dbHelper.getSeanceById(seanceId);
            if (seance != null) {
                seanceIdEnCours = seanceId;

                // Trouver la position du film
                int filmPosition = 0;
                for (int i = 0; i < filmsList.size(); i++) {
                    if (filmsList.get(i).getId() == seance.getIdFilm()) {
                        filmPosition = i + 1;
                        break;
                    }
                }

                // Trouver la position de la salle
                int sallePosition = 0;
                for (int i = 0; i < sallesList.size(); i++) {
                    if (sallesList.get(i).getId() == seance.getIdSalle()) {
                        sallePosition = i + 1;
                        break;
                    }
                }

                spFilm.setSelection(filmPosition);
                spSalle.setSelection(sallePosition);
                etDate.setText(seance.getDate());
                etHeure.setText(seance.getHeure());

                btnAjouter.setVisibility(View.GONE);
                btnModifier.setVisibility(View.VISIBLE);
                btnAnnuler.setVisibility(View.VISIBLE);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Erreur chargement: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private void confirmerSuppression(int seanceId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Confirmation");
        builder.setMessage("Êtes-vous sûr de vouloir supprimer cette séance ?");
        builder.setPositiveButton("Supprimer", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                supprimerSeance(seanceId);
            }
        });
        builder.setNegativeButton("Annuler", null);
        builder.show();
    }

    private void ajouterSeance() {
        try {
            if (spFilm.getSelectedItemPosition() == 0 || spSalle.getSelectedItemPosition() == 0) {
                Toast.makeText(this, "Veuillez sélectionner un film et une salle", Toast.LENGTH_SHORT).show();
                return;
            }

            String date = etDate.getText().toString().trim();
            String heure = etHeure.getText().toString().trim();

            if (date.isEmpty() || heure.isEmpty()) {
                Toast.makeText(this, "Veuillez remplir la date et l'heure", Toast.LENGTH_SHORT).show();
                return;
            }

            // Récupérer les IDs
            int filmIndex = spFilm.getSelectedItemPosition() - 1;
            int salleIndex = spSalle.getSelectedItemPosition() - 1;

            int idFilm = filmsList.get(filmIndex).getId();
            int idSalle = sallesList.get(salleIndex).getId();

            // Vérifier si la salle est occupée
            if (dbHelper.isSalleOccupee(idSalle, date, heure)) {
                Toast.makeText(this, "La salle est déjà occupée à cette date/heure", Toast.LENGTH_SHORT).show();
                return;
            }

            Seance seance = new Seance(idFilm, idSalle, date, heure);
            long result = dbHelper.addSeance(seance);

            if (result != -1) {
                Toast.makeText(this, "Séance ajoutée avec succès", Toast.LENGTH_SHORT).show();
                resetForm();
                chargerSeances();
            } else {
                Toast.makeText(this, "Erreur lors de l'ajout de la séance", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private void modifierSeance() {
        try {
            if (spFilm.getSelectedItemPosition() == 0 || spSalle.getSelectedItemPosition() == 0) {
                Toast.makeText(this, "Veuillez sélectionner un film et une salle", Toast.LENGTH_SHORT).show();
                return;
            }

            String date = etDate.getText().toString().trim();
            String heure = etHeure.getText().toString().trim();

            if (date.isEmpty() || heure.isEmpty()) {
                Toast.makeText(this, "Veuillez remplir la date et l'heure", Toast.LENGTH_SHORT).show();
                return;
            }

            // Récupérer les IDs
            int filmIndex = spFilm.getSelectedItemPosition() - 1;
            int salleIndex = spSalle.getSelectedItemPosition() - 1;

            int idFilm = filmsList.get(filmIndex).getId();
            int idSalle = sallesList.get(salleIndex).getId();

            Seance seance = new Seance(idFilm, idSalle, date, heure);
            seance.setId(seanceIdEnCours);

            int result = dbHelper.updateSeance(seance);

            if (result > 0) {
                Toast.makeText(this, "Séance modifiée avec succès", Toast.LENGTH_SHORT).show();
                resetForm();
                chargerSeances();
            } else {
                Toast.makeText(this, "Erreur lors de la modification", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private void supprimerSeance(int seanceId) {
        try {
            dbHelper.deleteSeance(seanceId);
            Toast.makeText(this, "Séance supprimée avec succès", Toast.LENGTH_SHORT).show();
            chargerSeances();
        } catch (Exception e) {
            Toast.makeText(this, "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private void resetForm() {
        etDate.setText("");
        etHeure.setText("");
        spFilm.setSelection(0);
        spSalle.setSelection(0);
        seanceIdEnCours = -1;

        btnAjouter.setVisibility(View.VISIBLE);
        btnModifier.setVisibility(View.GONE);
        btnAnnuler.setVisibility(View.GONE);
    }

    private void chargerSeances() {
        try {
            List<Seance> seances = dbHelper.getSeancesWithDetails();

            SeanceListAdapter adapter = new SeanceListAdapter(this, seances);
            lvSeances.setAdapter(adapter);

            if (seances == null || seances.isEmpty()) {
                Toast.makeText(this, "Aucune séance trouvée", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Toast.makeText(this, "Erreur chargement : " + e.getMessage(), Toast.LENGTH_LONG).show();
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