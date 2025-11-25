package com.example.mycinema.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import com.example.mycinema.R;
import com.example.mycinema.model.Reservation;
import java.util.ArrayList;
import java.util.List;

public class ReservationListAdapter extends ArrayAdapter<Reservation> {
    private Context context;
    private List<Reservation> reservations;

    public ReservationListAdapter(Context context) {
        super(context, R.layout.item_reservation);
        this.context = context;
        this.reservations = new ArrayList<>();
    }

    public void updateData(List<Reservation> newReservations) {
        this.reservations.clear();
        if (newReservations != null) {
            this.reservations.addAll(newReservations);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return reservations.size();
    }

    @Override
    public Reservation getItem(int position) {
        return reservations.get(position);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_reservation, parent, false);
        }

        Reservation reservation = reservations.get(position);

        TextView tvFilm = convertView.findViewById(R.id.tvFilm);
        TextView tvSalle = convertView.findViewById(R.id.tvSalle);
        TextView tvDateTime = convertView.findViewById(R.id.tvDateTime);
        TextView tvPlaces = convertView.findViewById(R.id.tvPlaces);
        TextView tvStatus = convertView.findViewById(R.id.tvStatus);

        tvFilm.setText(reservation.getFilmTitre());
        tvSalle.setText("Salle: " + reservation.getSalleNumero());
        tvDateTime.setText(reservation.getDate() + " à " + reservation.getHeure());
        tvPlaces.setText(reservation.getNombrePlaces() + " place(s)");
        tvStatus.setText("Confirmée");

        // Changer la couleur selon le statut
        tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));

        return convertView;
    }
}