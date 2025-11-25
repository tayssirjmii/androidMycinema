package com.example.mycinema.activity;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.mycinema.R;
import com.example.mycinema.adapter.SalleListAdapter;
import com.example.mycinema.dbhelper.DatabaseHelper;
import com.example.mycinema.model.Salle;
import java.util.List;

public class ManageSallesActivity extends AppCompatActivity {
    private EditText etNumero, etCapacite;
    private Button btnAjouter, btnModifier, btnAnnuler;
    private ListView lvSalles;
    private DatabaseHelper dbHelper;
    private int salleIdEnCours = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_salles);

        try {
            dbHelper = new DatabaseHelper(this);

            etNumero = findViewById(R.id.etNumero);
            etCapacite = findViewById(R.id.etCapacite);
            btnAjouter = findViewById(R.id.btnAjouter);
            btnModifier = findViewById(R.id.btnModifier);
            btnAnnuler = findViewById(R.id.btnAnnuler);
            lvSalles = findViewById(R.id.lvSalles);

            if (etNumero == null || etCapacite == null || btnAjouter == null ||
                    btnModifier == null || btnAnnuler == null || lvSalles == null) {
                Toast.makeText(this, "Erreur: Layout incomplet", Toast.LENGTH_LONG).show();
                finish();
                return;
            }

            setupButtons();
            chargerSalles();
            resetForm();

        } catch (Exception e) {
            Toast.makeText(this, "Erreur d'initialisation: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
            finish();
        }
    }

    private void setupButtons() {
        btnAjouter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ajouterSalle();
            }
        });

        btnModifier.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                modifierSalle();
            }
        });

        btnAnnuler.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetForm();
            }
        });

        // Gestion des clics sur les salles dans la liste
        lvSalles.setOnItemClickListener((parent, view, position, id) -> {
            try {
                Salle salle = (Salle) parent.getItemAtPosition(position);
                if (salle != null) {
                    // Afficher les options (Modifier/Supprimer)
                    showSalleOptions(salle.getId(), salle.getNumero());
                }
            } catch (Exception e) {
                Toast.makeText(ManageSallesActivity.this, "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            }
        });
    }

    private void showSalleOptions(int salleId, String numero) {
        CharSequence[] options = {"Modifier", "Supprimer", "Annuler"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Options pour: " + numero);
        builder.setItems(options, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                switch (which) {
                    case 0: // Modifier
                        chargerSallePourModification(salleId);
                        break;
                    case 1: // Supprimer
                        confirmerSuppression(salleId, numero);
                        break;
                    case 2: // Annuler
                        dialog.dismiss();
                        break;
                }
            }
        });
        builder.show();
    }

    private void chargerSallePourModification(int salleId) {
        try {
            Salle salle = dbHelper.getSalleById(salleId);
            if (salle != null) {
                salleIdEnCours = salleId;
                etNumero.setText(salle.getNumero());
                etCapacite.setText(String.valueOf(salle.getCapacite()));

                // Changer le mode du formulaire
                btnAjouter.setVisibility(View.GONE);
                btnModifier.setVisibility(View.VISIBLE);
                btnAnnuler.setVisibility(View.VISIBLE);
            } else {
                Toast.makeText(this, "Salle non trouvée", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Erreur lors du chargement de la salle: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private void confirmerSuppression(int salleId, String numero) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Confirmation de suppression");
        builder.setMessage("Êtes-vous sûr de vouloir supprimer la salle \"" + numero + "\" ?");
        builder.setPositiveButton("Supprimer", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                supprimerSalle(salleId);
            }
        });
        builder.setNegativeButton("Annuler", null);
        builder.show();
    }

    private void ajouterSalle() {
        try {
            String numero = etNumero.getText().toString().trim();
            String capaciteStr = etCapacite.getText().toString().trim();

            if (numero.isEmpty() || capaciteStr.isEmpty()) {
                Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }

            int capacite = Integer.parseInt(capaciteStr);
            if (capacite <= 0) {
                Toast.makeText(this, "La capacité doit être supérieure à 0", Toast.LENGTH_SHORT).show();
                return;
            }

            Salle salle = new Salle(numero, capacite);
            long result = dbHelper.addSalle(salle);

            if (result != -1) {
                Toast.makeText(this, "Salle ajoutée avec succès", Toast.LENGTH_SHORT).show();
                resetForm();
                chargerSalles();
            } else {
                Toast.makeText(this, "Erreur lors de l'ajout", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Capacité invalide", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private void modifierSalle() {
        try {
            String numero = etNumero.getText().toString().trim();
            String capaciteStr = etCapacite.getText().toString().trim();

            if (numero.isEmpty() || capaciteStr.isEmpty()) {
                Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }

            int capacite = Integer.parseInt(capaciteStr);
            if (capacite <= 0) {
                Toast.makeText(this, "La capacité doit être supérieure à 0", Toast.LENGTH_SHORT).show();
                return;
            }

            Salle salle = new Salle(numero, capacite);
            salle.setId(salleIdEnCours);

            int result = dbHelper.updateSalle(salle);

            if (result > 0) {
                Toast.makeText(this, "Salle modifiée avec succès", Toast.LENGTH_SHORT).show();
                resetForm();
                chargerSalles();
            } else {
                Toast.makeText(this, "Erreur lors de la modification", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Capacité invalide", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private void supprimerSalle(int salleId) {
        try {
            dbHelper.deleteSalle(salleId);
            Toast.makeText(this, "Salle supprimée avec succès", Toast.LENGTH_SHORT).show();
            chargerSalles();
        } catch (Exception e) {
            Toast.makeText(this, "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private void resetForm() {
        etNumero.setText("");
        etCapacite.setText("");
        salleIdEnCours = -1;

        btnAjouter.setVisibility(View.VISIBLE);
        btnModifier.setVisibility(View.GONE);
        btnAnnuler.setVisibility(View.GONE);
    }

    private void chargerSalles() {
        try {
            List<Salle> salles = dbHelper.getAllSalles();
            SalleListAdapter adapter = new SalleListAdapter(this, salles);
            lvSalles.setAdapter(adapter);

            if (salles.isEmpty()) {
                Toast.makeText(this, "Aucune salle dans la base", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, salles.size() + " salle(s) chargée(s)", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Erreur chargement salles: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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