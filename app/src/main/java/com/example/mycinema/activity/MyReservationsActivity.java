package com.example.mycinema.activity;

import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.mycinema.R;
import com.example.mycinema.adapter.ReservationListAdapter;
import com.example.mycinema.dbhelper.DatabaseHelper;
import com.example.mycinema.model.Reservation;
import java.util.List;

public class MyReservationsActivity extends AppCompatActivity {
    private ListView lvReservations;
    private ReservationListAdapter reservationAdapter;
    private DatabaseHelper dbHelper;
    private TextView tvEmptyReservations;
    private Toolbar toolbar;
    private int clientId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_reservations);

        Log.d("MY_RESERVATIONS", "Activité MyReservationsActivity créée");

        initializeViews();
        setupToolbar();
        setupDatabase();
        getClientId();
        setupListView();
        loadReservations();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        lvReservations = findViewById(R.id.lvReservations);
        tvEmptyReservations = findViewById(R.id.tvEmptyReservations);

        if (toolbar == null) {
            Toast.makeText(this, "Toolbar non trouvée", Toast.LENGTH_SHORT).show();
        }
        if (lvReservations == null) {
            Toast.makeText(this, "ListView non trouvée", Toast.LENGTH_SHORT).show();
        }
        if (tvEmptyReservations == null) {
            Toast.makeText(this, "TextView vide non trouvée", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupToolbar() {
        try {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Mes Réservations");
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            }
            Log.d("MY_RESERVATIONS", "Toolbar configurée");
        } catch (Exception e) {
            Log.e("MY_RESERVATIONS", "Erreur configuration toolbar", e);
        }
    }

    private void setupDatabase() {
        try {
            dbHelper = new DatabaseHelper(this);
            Log.d("MY_RESERVATIONS", "Base de données initialisée");
        } catch (Exception e) {
            Toast.makeText(this, "Erreur base de données", Toast.LENGTH_LONG).show();
            Log.e("MY_RESERVATIONS", "Erreur DB", e);
            finish();
        }
    }

    private void getClientId() {
        try {
            SharedPreferences prefs = getSharedPreferences("MyCinemaPrefs", MODE_PRIVATE);
            String userEmail = prefs.getString("email", "");

            Log.d("MY_RESERVATIONS", "Email récupéré: '" + userEmail + "'");

            if (!userEmail.isEmpty()) {
                clientId = dbHelper.getUserIdByEmail(userEmail);
                Log.d("MY_RESERVATIONS", "ID client récupéré: " + clientId + " pour email: " + userEmail);

                if (clientId == -1) {
                    Toast.makeText(this, "Utilisateur non trouvé", Toast.LENGTH_LONG).show();
                    Log.e("MY_RESERVATIONS", "ID client = -1");
                    finish();
                }
            } else {
                Toast.makeText(this, "Session invalide", Toast.LENGTH_LONG).show();
                Log.e("MY_RESERVATIONS", "Email vide");
                finish();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Erreur récupération client", Toast.LENGTH_LONG).show();
            Log.e("MY_RESERVATIONS", "Erreur getClientId", e);
            finish();
        }
    }

    private void setupListView() {
        try {
            reservationAdapter = new ReservationListAdapter(this);
            lvReservations.setAdapter(reservationAdapter);

            lvReservations.setOnItemLongClickListener((parent, view, position, id) -> {
                Reservation reservation = (Reservation) parent.getItemAtPosition(position);
                showDeleteConfirmation(reservation);
                return true;
            });
            Log.d("MY_RESERVATIONS", "ListView configurée");
        } catch (Exception e) {
            Log.e("MY_RESERVATIONS", "Erreur setup ListView", e);
        }
    }

    private void loadReservations() {
        try {
            Log.d("MY_RESERVATIONS", "Chargement réservations pour client: " + clientId);
            List<Reservation> reservations = dbHelper.getReservationsByClient(clientId);

            if (reservations != null && !reservations.isEmpty()) {
                reservationAdapter.updateData(reservations);
                tvEmptyReservations.setVisibility(View.GONE);
                lvReservations.setVisibility(View.VISIBLE);

                Log.d("MY_RESERVATIONS", reservations.size() + " réservations chargées");

                // Afficher les détails dans les logs
                for (Reservation res : reservations) {
                    Log.d("RESERVATION_DETAIL",
                            "ID: " + res.getId() +
                                    ", Film: " + res.getFilmTitre() +
                                    ", Places: " + res.getNombrePlaces() +
                                    ", Date: " + res.getDate() +
                                    ", Heure: " + res.getHeure());
                }

                Toast.makeText(this, reservations.size() + " réservation(s) trouvée(s)", Toast.LENGTH_SHORT).show();
            } else {
                tvEmptyReservations.setVisibility(View.VISIBLE);
                lvReservations.setVisibility(View.GONE);
                tvEmptyReservations.setText("Aucune réservation trouvée");
                Log.d("MY_RESERVATIONS", "Aucune réservation trouvée pour client: " + clientId);
                Toast.makeText(this, "Aucune réservation", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Erreur de chargement des réservations", Toast.LENGTH_LONG).show();
            Log.e("MY_RESERVATIONS", "Erreur loadReservations", e);
            tvEmptyReservations.setText("Erreur de chargement");
            tvEmptyReservations.setVisibility(View.VISIBLE);
        }
    }

    private void showDeleteConfirmation(Reservation reservation) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Confirmer suppression");
        builder.setMessage("Annuler la réservation pour \"" + reservation.getFilmTitre() + "\" ?");

        builder.setPositiveButton("Supprimer", (dialog, which) -> deleteReservation(reservation.getId()));
        builder.setNegativeButton("Annuler", null);
        builder.show();
    }

    private void deleteReservation(int reservationId) {
        try {
            boolean success = dbHelper.deleteReservation(reservationId);
            if (success) {
                Toast.makeText(this, "Réservation annulée", Toast.LENGTH_SHORT).show();
                loadReservations();
            } else {
                Toast.makeText(this, "Erreur lors de l'annulation", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            Log.e("MY_RESERVATIONS", "Erreur delete", e);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            Log.d("MY_RESERVATIONS", "Bouton retour pressé");
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d("MY_RESERVATIONS", "onResume appelé");
        loadReservations();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
        Log.d("MY_RESERVATIONS", "Activité détruite");
    }
}