package com.example.mycinema.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import com.example.mycinema.R;
import com.example.mycinema.model.Film;
import java.util.List;

public class FilmListAdapter extends ArrayAdapter<Film> {
    private Context context;
    private List<Film> films;

    public FilmListAdapter(Context context, List<Film> films) {
        super(context, R.layout.item_film, films);
        this.context = context;
        this.films = films;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_film, parent, false);
        }

        Film film = films.get(position);

        TextView tvTitre = convertView.findViewById(R.id.tvTitre);
        TextView tvDuree = convertView.findViewById(R.id.tvDuree);
        TextView tvCategorie = convertView.findViewById(R.id.tvCategorie);

        tvTitre.setText(film.getTitre());
        tvDuree.setText("Durée: " + film.getDuree() + " min");
        tvCategorie.setText("Catégorie: " + film.getCategorie());

        return convertView;
    }

    @Override
    public int getCount() {
        return films != null ? films.size() : 0;
    }

    @Override
    public Film getItem(int position) {
        return films.get(position);
    }

    @Override
    public long getItemId(int position) {
        return films.get(position).getId();
    }
}