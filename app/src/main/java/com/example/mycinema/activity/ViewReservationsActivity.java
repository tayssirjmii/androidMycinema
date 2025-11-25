package com.example.mycinema.activity;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.mycinema.R;
import com.example.mycinema.dbhelper.DatabaseHelper;

public class ViewReservationsActivity extends AppCompatActivity {
    private ListView lvReservations;
    private DatabaseHelper dbHelper;
    private TextView tvEmptyReservations;
    private Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_reservations);

        initializeViews();
        setupToolbar();
        setupDatabase();
        chargerToutesReservations();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        lvReservations = findViewById(R.id.lvReservations);
        tvEmptyReservations = findViewById(R.id.tvEmptyReservations);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Toutes les Réservations");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void setupDatabase() {
        dbHelper = new DatabaseHelper(this);
    }

    private void chargerToutesReservations() {
        try {
            String query = "SELECT r.id as _id, f.titre, s.date, s.heure, sa.numero, " +
                    "r.nombre_places, u.email as client_email " +
                    "FROM " + DatabaseHelper.TABLE_RESERVATION + " r " +
                    "INNER JOIN " + DatabaseHelper.TABLE_SEANCE + " s ON r.id_seance = s.id " +
                    "INNER JOIN " + DatabaseHelper.TABLE_FILM + " f ON s.id_film = f.id " +
                    "INNER JOIN " + DatabaseHelper.TABLE_SALLE + " sa ON s.id_salle = sa.id " +
                    "INNER JOIN " + DatabaseHelper.TABLE_USER + " u ON r.id_client = u.id " +
                    "ORDER BY s.date DESC, s.heure DESC";

            Cursor cursor = dbHelper.getReadableDatabase().rawQuery(query, null);

            if (cursor != null && cursor.getCount() > 0) {
                String[] from = {"titre", "date", "heure", "numero", "nombre_places", "client_email"};
                int[] to = {R.id.tvFilm, R.id.tvDate, R.id.tvHeure, R.id.tvSalle, R.id.tvPlaces, R.id.tvClient};

                SimpleCursorAdapter adapter = new SimpleCursorAdapter(
                        this, R.layout.item_reservation_admin, cursor, from, to, 0
                );
                lvReservations.setAdapter(adapter);

                tvEmptyReservations.setVisibility(View.GONE);
                lvReservations.setVisibility(View.VISIBLE);

                Toast.makeText(this, cursor.getCount() + " réservations trouvées", Toast.LENGTH_SHORT).show();
            } else {
                tvEmptyReservations.setVisibility(View.VISIBLE);
                lvReservations.setVisibility(View.GONE);
                tvEmptyReservations.setText("Aucune réservation trouvée");
                Toast.makeText(this, "Aucune réservation", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Erreur de chargement des réservations", Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}