package com.example.mycinema.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import com.example.mycinema.R;
import com.example.mycinema.activity.ReservationActivity;
import com.example.mycinema.model.Seance;
import java.util.List;

public class SeanceListAdapter extends ArrayAdapter<Seance> {
    private Context context;
    private List<Seance> seances;

    public SeanceListAdapter(Context context, List<Seance> seances) {
        super(context, R.layout.item_seance, seances);
        this.context = context;
        this.seances = seances;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_seance, parent, false);
        }

        Seance seance = seances.get(position);

        TextView tvFilm = convertView.findViewById(R.id.tvFilm);
        TextView tvCategory = convertView.findViewById(R.id.tvCategory);
        TextView tvSalle = convertView.findViewById(R.id.tvSalle);
        TextView tvDateTime = convertView.findViewById(R.id.tvDateTime);
        TextView tvCapacity = convertView.findViewById(R.id.tvCapacity);
        Button btnReserver = convertView.findViewById(R.id.btnReserver);

        // Remplir les données
        tvFilm.setText(seance.getFilmTitre());
        tvCategory.setText("Catégorie: " + seance.getFilmCategorie());
        tvSalle.setText("Salle: " + seance.getSalleNumero());
        tvDateTime.setText(seance.getDate() + " " + seance.getHeure());
        tvCapacity.setText("Capacité: " + seance.getSalleCapacite() + " places");

        // RENDRE LE BOUTON "RÉSERVER" FONCTIONNEL
        btnReserver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Ouvrir l'activité de réservation avec l'ID de la séance
                Intent intent = new Intent(context, ReservationActivity.class);
                intent.putExtra("SEANCE_ID", seance.getId());
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);

                // Feedback utilisateur
                Toast.makeText(context, "Réservation pour: " + seance.getFilmTitre(), Toast.LENGTH_SHORT).show();
            }
        });

        return convertView;
    }
}