package com.example.mycinema.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.mycinema.R;
import com.example.mycinema.adapter.SeanceListAdapter;
import com.example.mycinema.dbhelper.DatabaseHelper;
import com.example.mycinema.model.Seance;
import java.util.ArrayList;
import java.util.List;

public class UserMainActivity extends AppCompatActivity {
    private ListView lvSeances;
    private Button btnByCategory;
    private SeanceListAdapter seanceAdapter;
    private DatabaseHelper dbHelper;
    private List<Seance> seanceList;
    private Toolbar toolbar;
    private TextView tvSeanceCount, tvEmptySeances, tvWelcome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_main);

        initializeViews();
        setupToolbar();
        setupDatabase();
        setupListView();
        loadSeances();
        setupButtonListeners();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        lvSeances = findViewById(R.id.lvSeances);
        btnByCategory = findViewById(R.id.btnByCategory);
        tvSeanceCount = findViewById(R.id.tvSeanceCount);
        tvEmptySeances = findViewById(R.id.tvEmptySeances);
        tvWelcome = findViewById(R.id.tvWelcome);

        // Vérifier que toutes les vues sont trouvées
        if (toolbar == null || lvSeances == null || btnByCategory == null ||
                tvSeanceCount == null || tvEmptySeances == null || tvWelcome == null) {
            Toast.makeText(this, "Erreur: Layout incomplet", Toast.LENGTH_LONG).show();
            Log.e("INIT_VIEWS", "Certaines vues n'ont pas été trouvées");
            finish();
            return;
        }

        // Personnaliser le message de bienvenue - CORRECTION: utiliser "email" au lieu de "user_email"
        try {
            SharedPreferences prefs = getSharedPreferences("MyCinemaPrefs", MODE_PRIVATE);
            String userEmail = prefs.getString("email", ""); // CHANGÉ: "email" au lieu de "user_email"
            if (!userEmail.isEmpty()) {
                String userName = userEmail.split("@")[0];
                String welcomeText = "Bonjour " + userName + " ! Découvrez les films à l'affiche";
                tvWelcome.setText(welcomeText);
            }
        } catch (Exception e) {
            Log.e("WELCOME_MSG", "Erreur lors de la personnalisation du message de bienvenue", e);
        }
    }

    private void setupToolbar() {
        try {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("MyCinema");
                getSupportActionBar().setSubtitle("Espace Client");
            }
        } catch (Exception e) {
            Log.e("TOOLBAR_SETUP", "Erreur lors de la configuration de la toolbar", e);
        }
    }

    private void setupDatabase() {
        try {
            dbHelper = new DatabaseHelper(this);
        } catch (Exception e) {
            Toast.makeText(this, "Erreur d'initialisation de la base de données", Toast.LENGTH_LONG).show();
            Log.e("DB_SETUP", "Erreur d'initialisation de la base de données", e);
            finish();
        }
    }

    private void setupListView() {
        try {
            seanceList = new ArrayList<>();
            seanceAdapter = new SeanceListAdapter(this, seanceList);
            lvSeances.setAdapter(seanceAdapter);

            // Gérer le clic sur une séance
            lvSeances.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                    try {
                        Seance seance = seanceList.get(position);
                        Intent intent = new Intent(UserMainActivity.this, ReservationActivity.class);
                        intent.putExtra("SEANCE_ID", seance.getId());
                        startActivity(intent);
                    } catch (Exception e) {
                        Toast.makeText(UserMainActivity.this, "Erreur lors de l'ouverture de la réservation", Toast.LENGTH_SHORT).show();
                        Log.e("SEANCE_CLICK", "Erreur lors du clic sur une séance", e);
                    }
                }
            });
        } catch (Exception e) {
            Log.e("LISTVIEW_SETUP", "Erreur lors de la configuration de la ListView", e);
        }
    }

    private void setupButtonListeners() {
        btnByCategory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    startActivity(new Intent(UserMainActivity.this, FilmsByCategoryActivity.class));
                } catch (Exception e) {
                    Toast.makeText(UserMainActivity.this, "Erreur lors de l'ouverture des catégories", Toast.LENGTH_SHORT).show();
                    Log.e("CATEGORY_BTN", "Erreur lors du clic sur le bouton catégorie", e);
                }
            }
        });
    }

    private void loadSeances() {
        try {
            List<Seance> loadedSeances = dbHelper.getSeancesWithDetails();

            if (loadedSeances != null && !loadedSeances.isEmpty()) {
                seanceList.clear();
                seanceList.addAll(loadedSeances);
                seanceAdapter.notifyDataSetChanged();

                // Mettre à jour le compteur
                tvSeanceCount.setText(loadedSeances.size() + " séances");
                tvEmptySeances.setVisibility(View.GONE);
                lvSeances.setVisibility(View.VISIBLE);

                Toast.makeText(this, loadedSeances.size() + " séances chargées", Toast.LENGTH_SHORT).show();
                Log.d("LOAD_SEANCES", loadedSeances.size() + " séances chargées avec succès");

            } else {
                // Aucune séance disponible
                tvEmptySeances.setVisibility(View.VISIBLE);
                lvSeances.setVisibility(View.GONE);
                tvSeanceCount.setText("0 séance");
                Toast.makeText(this, "Aucune séance disponible", Toast.LENGTH_SHORT).show();
                Log.d("LOAD_SEANCES", "Aucune séance trouvée dans la base");
            }

        } catch (Exception e) {
            Toast.makeText(this, "Erreur de chargement des séances", Toast.LENGTH_LONG).show();
            Log.e("LOAD_SEANCES", "Erreur lors du chargement des séances", e);

            // Afficher le message d'erreur
            tvEmptySeances.setText("❌ Erreur de chargement des séances");
            tvEmptySeances.setVisibility(View.VISIBLE);
            lvSeances.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSeances();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        try {
            getMenuInflater().inflate(R.menu.menu_user_menu, menu);
            return true;
        } catch (Exception e) {
            Log.e("MENU_CREATION", "Erreur lors de la création du menu", e);
            return false;
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_my_reservations) {
            Log.d("USER_MAIN", "Clic sur Mes Réservations");
            try {
                Intent intent = new Intent(UserMainActivity.this, MyReservationsActivity.class);
                startActivity(intent);
                Log.d("USER_MAIN", "Intent lancé vers MyReservationsActivity");
            } catch (Exception e) {
                Toast.makeText(this, "Erreur ouverture réservations", Toast.LENGTH_SHORT).show();
                Log.e("USER_MAIN", "Erreur Intent", e);
            }
            return true;
        } else if (id == R.id.menu_logout) {
            logout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        try {
            SharedPreferences prefs = getSharedPreferences("MyCinemaPrefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.clear();
            editor.apply();

            Toast.makeText(this, "Déconnexion réussie", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        } catch (Exception e) {
            Toast.makeText(this, "Erreur lors de la déconnexion", Toast.LENGTH_SHORT).show();
            Log.e("LOGOUT", "Erreur lors de la déconnexion", e);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            if (dbHelper != null) {
                dbHelper.close();
            }
        } catch (Exception e) {
            Log.e("ON_DESTROY", "Erreur lors de la fermeture de la base de données", e);
        }
    }
}