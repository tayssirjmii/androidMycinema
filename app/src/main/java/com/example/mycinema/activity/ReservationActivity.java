package com.example.mycinema.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.mycinema.R;
import com.example.mycinema.dbhelper.DatabaseHelper;
import com.example.mycinema.model.Reservation;
import com.example.mycinema.model.Seance;

public class ReservationActivity extends AppCompatActivity {
    private TextView tvFilmInfo, tvSalleInfo, tvDateTime;
    private EditText etNombrePlaces;
    private Button btnConfirmer;
    private DatabaseHelper dbHelper;
    private int seanceId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation);

        initializeViews();
        setupDatabase();
        getSeanceIdFromIntent();
        afficherDetailsSeance();
        setupButtonListener();
    }

    private void initializeViews() {
        tvFilmInfo = findViewById(R.id.tvFilmInfo);
        tvSalleInfo = findViewById(R.id.tvSalleInfo);
        tvDateTime = findViewById(R.id.tvDateTime);
        etNombrePlaces = findViewById(R.id.etNombrePlaces);
        btnConfirmer = findViewById(R.id.btnConfirmer);

        if (tvFilmInfo == null || tvSalleInfo == null || tvDateTime == null ||
                etNombrePlaces == null || btnConfirmer == null) {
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

    private void getSeanceIdFromIntent() {
        seanceId = getIntent().getIntExtra("SEANCE_ID", -1);
        if (seanceId == -1) {
            Toast.makeText(this, "Erreur: Séance non trouvée", Toast.LENGTH_SHORT).show();
            finish();
        }
        Log.d("RESERVATION", "Seance ID reçu: " + seanceId);
    }

    private void setupButtonListener() {
        btnConfirmer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmerReservation();
            }
        });
    }

    private void afficherDetailsSeance() {
        try {
            Seance seance = dbHelper.getSeanceById(seanceId);

            if (seance != null && seance.getFilmTitre() != null) {
                tvFilmInfo.setText(seance.getFilmTitre() + " (" + seance.getFilmCategorie() + ")");
                tvSalleInfo.setText("Salle: " + seance.getSalleNumero() + " - Capacité: " + seance.getSalleCapacite() + " places");
                tvDateTime.setText("Le " + seance.getDate() + " à " + seance.getHeure());

            } else {
                Toast.makeText(this, "Détails de la séance non trouvés", Toast.LENGTH_SHORT).show();
                finish();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Erreur de chargement des détails: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
            finish();
        }
    }

    private void confirmerReservation() {
        String nbPlacesStr = etNombrePlaces.getText().toString().trim();

        if (nbPlacesStr.isEmpty()) {
            Toast.makeText(this, "Veuillez saisir le nombre de places", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int nbPlaces = Integer.parseInt(nbPlacesStr);

            if (nbPlaces <= 0) {
                Toast.makeText(this, "Le nombre de places doit être supérieur à 0", Toast.LENGTH_SHORT).show();
                return;
            }

            // Vérifier la disponibilité
            int placesRestantes = dbHelper.getPlacesRestantes(seanceId);
            if (nbPlaces > placesRestantes) {
                Toast.makeText(this, "Il ne reste que " + placesRestantes + " places disponibles", Toast.LENGTH_SHORT).show();
                return;
            }

            // Récupérer l'ID du client connecté
            SharedPreferences prefs = getSharedPreferences("MyCinemaPrefs", MODE_PRIVATE);
            String email = prefs.getString("email", "");

            if (email.isEmpty()) {
                Toast.makeText(this, "Erreur: Utilisateur non connecté", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, LoginActivity.class));
                finish();
                return;
            }

            int clientId = dbHelper.getUserIdByEmail(email);

            if (clientId != -1) {
                // CORRECTION : Créer un objet Reservation avec le constructeur par défaut
                // Créer la réservation
                Reservation reservation = new Reservation();
                reservation.setIdClient(clientId);
                reservation.setIdSeance(seanceId);
                reservation.setNombrePlaces(nbPlaces);

                // Sauvegarder dans la base
                long result = dbHelper.createReservation(reservation);

                if (result != -1) {
                    Toast.makeText(this, "Réservation confirmée!", Toast.LENGTH_SHORT).show();
                    // Retour à l'écran principal
                } else {
                    Toast.makeText(this, "Erreur lors de la réservation", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Erreur: Utilisateur non trouvé", Toast.LENGTH_SHORT).show();
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Veuillez saisir un nombre valide", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Erreur lors de la réservation: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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