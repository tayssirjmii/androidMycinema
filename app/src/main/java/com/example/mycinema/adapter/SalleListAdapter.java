package com.example.mycinema.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import com.example.mycinema.R;
import com.example.mycinema.model.Salle;
import java.util.List;

public class SalleListAdapter extends ArrayAdapter<Salle> {
    private Context context;
    private List<Salle> salles;

    public SalleListAdapter(Context context, List<Salle> salles) {
        super(context, R.layout.item_salle, salles);
        this.context = context;
        this.salles = salles;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_salle, parent, false);
        }

        Salle salle = salles.get(position);

        TextView tvNumero = convertView.findViewById(R.id.tvNumero);
        TextView tvCapacite = convertView.findViewById(R.id.tvCapacite);

        tvNumero.setText("Salle: " + salle.getNumero());
        tvCapacite.setText("Capacité: " + salle.getCapacite() + " places");

        return convertView;
    }

    @Override
    public int getCount() {
        return salles != null ? salles.size() : 0;
    }

    @Override
    public Salle getItem(int position) {
        return salles.get(position);
    }

    @Override
    public long getItemId(int position) {
        return salles.get(position).getId();
    }
}