package com.example.mycinema.adapter;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CursorAdapter;
import android.widget.TextView;
import com.example.mycinema.R;

public class FilmAdapter extends CursorAdapter {

    public FilmAdapter(Context context, Cursor cursor) {
        super(context, cursor, 0);
    }

    @Override
    public View newView(Context context, Cursor cursor, ViewGroup parent) {
        return LayoutInflater.from(context).inflate(R.layout.item_film, parent, false);
    }

    @Override
    public void bindView(View view, Context context, Cursor cursor) {
        TextView tvTitre = view.findViewById(R.id.tvTitre);
        TextView tvDuree = view.findViewById(R.id.tvDuree);
        TextView tvCategorie = view.findViewById(R.id.tvCategorie);

        try {
            // Récupération SÉCURISÉE des colonnes
            String titre = getStringFromCursor(cursor, "titre", "Titre inconnu");
            int duree = getIntFromCursor(cursor, "duree", 0);
            String categorie = getStringFromCursor(cursor, "categorie", "Non spécifiée");

            // Affichage des données
            tvTitre.setText(titre);
            tvDuree.setText("Durée: " + duree + " min");
            tvCategorie.setText("Catégorie: " + categorie);

        } catch (Exception e) {
            // En cas d'erreur, afficher un message d'erreur
            tvTitre.setText("Erreur de chargement");
            tvDuree.setText("Données corrompues");
            tvCategorie.setText("Réessayez");
            e.printStackTrace();
        }
    }

    // Méthodes utilitaires pour une récupération sécurisée
    private String getStringFromCursor(Cursor cursor, String columnName, String defaultValue) {
        try {
            int columnIndex = cursor.getColumnIndex(columnName);
            if (columnIndex != -1) {
                String value = cursor.getString(columnIndex);
                return value != null ? value : defaultValue;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return defaultValue;
    }

    private int getIntFromCursor(Cursor cursor, String columnName, int defaultValue) {
        try {
            int columnIndex = cursor.getColumnIndex(columnName);
            if (columnIndex != -1) {
                return cursor.getInt(columnIndex);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return defaultValue;
    }

    private long getLongFromCursor(Cursor cursor, String columnName, long defaultValue) {
        try {
            int columnIndex = cursor.getColumnIndex(columnName);
            if (columnIndex != -1) {
                return cursor.getLong(columnIndex);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return defaultValue;
    }
}