package com.example.mycinema.dbhelper;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.mycinema.model.Film;
import com.example.mycinema.model.Reservation;
import com.example.mycinema.model.Salle;
import com.example.mycinema.model.Seance;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "MyCinema.db";
    private static final int DATABASE_VERSION = 1;

    // Noms des tables
    public static final String TABLE_FILM = "Film";
    public static final String TABLE_SALLE = "Salle";
    public static final String TABLE_SEANCE = "Seance";
    public static final String TABLE_USER = "User";
    public static final String TABLE_RESERVATION = "Reservation";

    // Colonnes communes
    private static final String KEY_ID = "id";

    // Colonnes Film
    private static final String KEY_TITRE = "titre";
    private static final String KEY_DUREE = "duree";
    private static final String KEY_CATEGORIE = "categorie";

    // Colonnes Salle
    private static final String KEY_NUMERO = "numero";
    private static final String KEY_CAPACITE = "capacite";

    // Colonnes Seance
    private static final String KEY_ID_FILM = "id_film";
    private static final String KEY_ID_SALLE = "id_salle";
    private static final String KEY_DATE = "date";
    private static final String KEY_HEURE = "heure";

    // Colonnes User
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_ROLE = "role";

    // Colonnes Reservation
    private static final String KEY_ID_CLIENT = "id_client";
    private static final String KEY_ID_SEANCE = "id_seance";
    private static final String KEY_NOMBRE_PLACES = "nombre_places";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Table Film
        String CREATE_FILM_TABLE = "CREATE TABLE " + TABLE_FILM + "("
                + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_TITRE + " TEXT NOT NULL,"
                + KEY_DUREE + " INTEGER,"
                + KEY_CATEGORIE + " TEXT)";
        db.execSQL(CREATE_FILM_TABLE);

        // Table Salle
        String CREATE_SALLE_TABLE = "CREATE TABLE " + TABLE_SALLE + "("
                + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_NUMERO + " TEXT NOT NULL UNIQUE,"
                + KEY_CAPACITE + " INTEGER)";
        db.execSQL(CREATE_SALLE_TABLE);

        // Table User (pour l'authentification)
        String CREATE_USER_TABLE = "CREATE TABLE " + TABLE_USER + "("
                + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_EMAIL + " TEXT UNIQUE,"
                + KEY_PASSWORD + " TEXT,"
                + KEY_ROLE + " TEXT)";
        db.execSQL(CREATE_USER_TABLE);

        // Table Seance
        String CREATE_SEANCE_TABLE = "CREATE TABLE " + TABLE_SEANCE + "("
                + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_ID_FILM + " INTEGER,"
                + KEY_ID_SALLE + " INTEGER,"
                + KEY_DATE + " TEXT,"
                + KEY_HEURE + " TEXT,"
                + "FOREIGN KEY(" + KEY_ID_FILM + ") REFERENCES " + TABLE_FILM + "(" + KEY_ID + "),"
                + "FOREIGN KEY(" + KEY_ID_SALLE + ") REFERENCES " + TABLE_SALLE + "(" + KEY_ID + "))";
        db.execSQL(CREATE_SEANCE_TABLE);

        // Table Reservation
        String CREATE_RESERVATION_TABLE = "CREATE TABLE " + TABLE_RESERVATION + "("
                + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_ID_CLIENT + " INTEGER,"
                + KEY_ID_SEANCE + " INTEGER,"
                + KEY_NOMBRE_PLACES + " INTEGER,"
                + "FOREIGN KEY(" + KEY_ID_CLIENT + ") REFERENCES " + TABLE_USER + "(" + KEY_ID + "),"
                + "FOREIGN KEY(" + KEY_ID_SEANCE + ") REFERENCES " + TABLE_SEANCE + "(" + KEY_ID + "))";
        db.execSQL(CREATE_RESERVATION_TABLE);

        // Insérer des données initiales
        insertInitialData(db);
    }

    private void insertInitialData(SQLiteDatabase db) {
        // Insérer admin
        ContentValues adminValues = new ContentValues();
        adminValues.put(KEY_EMAIL, "admin@mycinema.com");
        adminValues.put(KEY_PASSWORD, "admin123");
        adminValues.put(KEY_ROLE, "admin");
        db.insert(TABLE_USER, null, adminValues);

        // Insérer un utilisateur test
        ContentValues userValues = new ContentValues();
        userValues.put(KEY_EMAIL, "user@test.com");
        userValues.put(KEY_PASSWORD, "user123");
        userValues.put(KEY_ROLE, "user");
        db.insert(TABLE_USER, null, userValues);

        // Insérer quelques films
        String[] films = {
                "INSERT INTO " + TABLE_FILM + " (titre, duree, categorie) VALUES ('Avengers: Endgame', 181, 'Action')",
                "INSERT INTO " + TABLE_FILM + " (titre, duree, categorie) VALUES ('The Batman', 176, 'Action')",
                "INSERT INTO " + TABLE_FILM + " (titre, duree, categorie) VALUES ('Inception', 148, 'Science-Fiction')",
                "INSERT INTO " + TABLE_FILM + " (titre, duree, categorie) VALUES ('La La Land', 128, 'Musical')",
                "INSERT INTO " + TABLE_FILM + " (titre, duree, categorie) VALUES ('The Dark Knight', 152, 'Action')"
        };

        for (String film : films) {
            db.execSQL(film);
        }

        // Insérer des salles
        String[] salles = {
                "INSERT INTO " + TABLE_SALLE + " (numero, capacite) VALUES ('Salle 1', 150)",
                "INSERT INTO " + TABLE_SALLE + " (numero, capacite) VALUES ('Salle 2', 120)",
                "INSERT INTO " + TABLE_SALLE + " (numero, capacite) VALUES ('Salle 3', 200)"
        };

        for (String salle : salles) {
            db.execSQL(salle);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RESERVATION);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SEANCE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FILM);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SALLE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER);
        onCreate(db);
    }

    // ==================== MÉTHODES FILM ====================

    public long addFilm(Film film) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(KEY_TITRE, film.getTitre());
        v.put(KEY_DUREE, film.getDuree());
        v.put(KEY_CATEGORIE, film.getCategorie());
        return db.insert(TABLE_FILM, null, v);
    }

    public List<Film> getAllFilms() {
        List<Film> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_FILM + " ORDER BY " + KEY_TITRE + " ASC", null);
        while (c.moveToNext()) {
            list.add(new Film(c.getInt(0), c.getString(1), c.getInt(2), c.getString(3)));
        }
        c.close();
        return list;
    }

    public List<Film> getFilmsByCategory(String category) {
        List<Film> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_FILM + " WHERE " + KEY_CATEGORIE + " = ? ORDER BY " + KEY_TITRE + " ASC";
        Cursor c = db.rawQuery(query, new String[]{category});
        while (c.moveToNext()) {
            list.add(new Film(c.getInt(0), c.getString(1), c.getInt(2), c.getString(3)));
        }
        c.close();
        return list;
    }

    public Film getFilmById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_FILM + " WHERE id=?", new String[]{String.valueOf(id)});

        Film film = null;
        if (c.moveToFirst()) {
            film = new Film(
                    c.getInt(c.getColumnIndexOrThrow("id")),
                    c.getString(c.getColumnIndexOrThrow("titre")),
                    c.getInt(c.getColumnIndexOrThrow("duree")),
                    c.getString(c.getColumnIndexOrThrow("categorie"))
            );
        }
        c.close();
        return film;
    }

    public List<String> getDistinctCategories() {
        List<String> categories = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT DISTINCT " + KEY_CATEGORIE + " FROM " + TABLE_FILM +
                " WHERE " + KEY_CATEGORIE + " IS NOT NULL AND " + KEY_CATEGORIE + " != ''" +
                " ORDER BY " + KEY_CATEGORIE + " ASC";
        Cursor c = db.rawQuery(query, null);
        while (c.moveToNext()) {
            categories.add(c.getString(0));
        }
        c.close();
        return categories;
    }

    public int updateFilm(Film film) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(KEY_TITRE, film.getTitre());
        v.put(KEY_DUREE, film.getDuree());
        v.put(KEY_CATEGORIE, film.getCategorie());
        return db.update(TABLE_FILM, v, "id=?", new String[]{String.valueOf(film.getId())});
    }

    public void deleteFilm(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_FILM, "id=?", new String[]{String.valueOf(id)});
    }

    // ==================== MÉTHODES D'AUTHENTIFICATION ====================

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = getReadableDatabase();
        String[] columns = {KEY_ID};
        String selection = KEY_EMAIL + " = ? AND " + KEY_PASSWORD + " = ?";
        String[] selectionArgs = {email, password};

        Cursor cursor = db.query(TABLE_USER, columns, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    public String getUserRole(String email) {
        SQLiteDatabase db = getReadableDatabase();
        String[] columns = {KEY_ROLE};
        String selection = KEY_EMAIL + " = ?";
        String[] selectionArgs = {email};

        Cursor cursor = db.query(TABLE_USER, columns, selection, selectionArgs, null, null, null);
        if (cursor.moveToFirst()) {
            String role = cursor.getString(cursor.getColumnIndexOrThrow(KEY_ROLE));
            cursor.close();
            return role;
        }
        cursor.close();
        return null;
    }

    public long registerUser(String email, String password, String role) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_EMAIL, email);
        values.put(KEY_PASSWORD, password);
        values.put(KEY_ROLE, role);
        return db.insert(TABLE_USER, null, values);
    }

    public boolean checkEmailExists(String email) {
        SQLiteDatabase db = getReadableDatabase();
        String[] columns = {KEY_ID};
        String selection = KEY_EMAIL + " = ?";
        String[] selectionArgs = {email};

        Cursor cursor = db.query(TABLE_USER, columns, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    public int getUserIdByEmail(String email) {
        SQLiteDatabase db = getReadableDatabase();
        String[] columns = {KEY_ID};
        String selection = KEY_EMAIL + " = ?";
        String[] selectionArgs = {email};

        Cursor cursor = db.query(TABLE_USER, columns, selection, selectionArgs, null, null, null);
        if (cursor.moveToFirst()) {
            int userId = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID));
            cursor.close();
            return userId;
        }
        cursor.close();
        return -1;
    }
    // Dans DatabaseHelper.java - Ajoutez ces méthodes

// ==================== MÉTHODES SALLE ====================

    public long addSalle(Salle salle) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(KEY_NUMERO, salle.getNumero());
        v.put(KEY_CAPACITE, salle.getCapacite());
        return db.insert(TABLE_SALLE, null, v);
    }

    public List<Salle> getAllSalles() {
        List<Salle> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_SALLE + " ORDER BY " + KEY_NUMERO + " ASC", null);
        while (c.moveToNext()) {
            list.add(new Salle(c.getInt(0), c.getString(1), c.getInt(2)));
        }
        c.close();
        return list;
    }

    public Salle getSalleById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_SALLE + " WHERE id=?", new String[]{String.valueOf(id)});
        Salle salle = new Salle();
        if (c.moveToFirst()) {
            salle.setId(c.getInt(0));
            salle.setNumero(c.getString(1));
            salle.setCapacite(c.getInt(2));
        }
        c.close();
        return salle;
    }

    public int updateSalle(Salle salle) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(KEY_NUMERO, salle.getNumero());
        v.put(KEY_CAPACITE, salle.getCapacite());
        return db.update(TABLE_SALLE, v, "id=?", new String[]{String.valueOf(salle.getId())});
    }

    public void deleteSalle(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_SALLE, "id=?", new String[]{String.valueOf(id)});
    }
    // Dans DatabaseHelper.java - Ajoutez ces méthodes

// ==================== MÉTHODES SEANCE ====================

    public long addSeance(Seance seance) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(KEY_ID_FILM, seance.getIdFilm());
        v.put(KEY_ID_SALLE, seance.getIdSalle());
        v.put(KEY_DATE, seance.getDate());
        v.put(KEY_HEURE, seance.getHeure());
        return db.insert(TABLE_SEANCE, null, v);
    }

    public List<Seance> getAllSeances() {
        List<Seance> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_SEANCE + " ORDER BY " + KEY_DATE + " ASC, " + KEY_HEURE + " ASC";
        Cursor c = db.rawQuery(query, null);
        while (c.moveToNext()) {
            list.add(new Seance(c.getInt(0), c.getInt(1), c.getInt(2), c.getString(3), c.getString(4)));
        }
        c.close();
        return list;
    }

    public List<Seance> getSeancesWithDetails() {
        List<Seance> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT s.id as seance_id, s.date, s.heure, " +
                "f.id as film_id, f.titre as film_titre, f.categorie, " +
                "sa.id as salle_id, sa.numero as salle_numero, sa.capacite " +
                "FROM " + TABLE_SEANCE + " s " +
                "INNER JOIN " + TABLE_FILM + " f ON s." + KEY_ID_FILM + " = f.id " +
                "INNER JOIN " + TABLE_SALLE + " sa ON s." + KEY_ID_SALLE + " = sa.id " +
                "WHERE s.date >= date('now') " +
                "ORDER BY s." + KEY_DATE + " ASC, s." + KEY_HEURE + " ASC";

        Cursor c = db.rawQuery(query, null);
        while (c.moveToNext()) {
            Seance seance = new Seance();
            seance.setId(c.getInt(c.getColumnIndexOrThrow("seance_id")));
            seance.setDate(c.getString(c.getColumnIndexOrThrow("date")));
            seance.setHeure(c.getString(c.getColumnIndexOrThrow("heure")));
            seance.setIdFilm(c.getInt(c.getColumnIndexOrThrow("film_id")));
            seance.setIdSalle(c.getInt(c.getColumnIndexOrThrow("salle_id")));

            // Stocker les détails supplémentaires
            seance.setFilmTitre(c.getString(c.getColumnIndexOrThrow("film_titre")));
            seance.setFilmCategorie(c.getString(c.getColumnIndexOrThrow("categorie")));
            seance.setSalleNumero(c.getString(c.getColumnIndexOrThrow("salle_numero")));
            seance.setSalleCapacite(c.getInt(c.getColumnIndexOrThrow("capacite")));

            list.add(seance);
        }
        c.close();
        return list;
    }

    public Seance getSeanceById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT s.id as seance_id, s.date, s.heure, " +
                "f.id as film_id, f.titre as film_titre, f.categorie, " +
                "sa.id as salle_id, sa.numero as salle_numero, sa.capacite " +
                "FROM " + TABLE_SEANCE + " s " +
                "INNER JOIN " + TABLE_FILM + " f ON s." + KEY_ID_FILM + " = f.id " +
                "INNER JOIN " + TABLE_SALLE + " sa ON s." + KEY_ID_SALLE + " = sa.id " +
                "WHERE s.id = ?";

        Cursor c = db.rawQuery(query, new String[]{String.valueOf(id)});
        Seance seance = new Seance();
        if (c.moveToFirst()) {
            seance.setId(c.getInt(c.getColumnIndexOrThrow("seance_id")));
            seance.setDate(c.getString(c.getColumnIndexOrThrow("date")));
            seance.setHeure(c.getString(c.getColumnIndexOrThrow("heure")));
            seance.setIdFilm(c.getInt(c.getColumnIndexOrThrow("film_id")));
            seance.setIdSalle(c.getInt(c.getColumnIndexOrThrow("salle_id")));
            seance.setFilmTitre(c.getString(c.getColumnIndexOrThrow("film_titre")));
            seance.setFilmCategorie(c.getString(c.getColumnIndexOrThrow("categorie")));
            seance.setSalleNumero(c.getString(c.getColumnIndexOrThrow("salle_numero")));
            seance.setSalleCapacite(c.getInt(c.getColumnIndexOrThrow("capacite")));
        }
        c.close();
        return seance;
    }


    public boolean isSalleOccupee(int idSalle, String date, String heure) {
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT COUNT(*) as count FROM " + TABLE_SEANCE +
                " WHERE " + KEY_ID_SALLE + " = ? AND " + KEY_DATE + " = ? AND " + KEY_HEURE + " = ?";
        Cursor c = db.rawQuery(query, new String[]{String.valueOf(idSalle), date, heure});
        int count = 0;
        if (c.moveToFirst()) {
            count = c.getInt(0);
        }
        c.close();
        return count > 0;
    }

    public int updateSeance(Seance seance) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(KEY_ID_FILM, seance.getIdFilm());
        v.put(KEY_ID_SALLE, seance.getIdSalle());
        v.put(KEY_DATE, seance.getDate());
        v.put(KEY_HEURE, seance.getHeure());
        return db.update(TABLE_SEANCE, v, "id=?", new String[]{String.valueOf(seance.getId())});
    }

    public void deleteSeance(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_SEANCE, "id=?", new String[]{String.valueOf(id)});
    }
    // Dans DatabaseHelper.java - Ajoutez ces méthodes

// ==================== MÉTHODES RÉSERVATION ====================


    public long createReservation(Reservation reservation) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(KEY_ID_CLIENT, reservation.getIdClient());
        v.put(KEY_ID_SEANCE, reservation.getIdSeance());
        v.put(KEY_NOMBRE_PLACES, reservation.getNombrePlaces());

        long result = db.insert(TABLE_RESERVATION, null, v);

        Log.d("DB_RESERVATION", "Création réservation - Client: " + reservation.getIdClient() +
                ", Séance: " + reservation.getIdSeance() +
                ", Places: " + reservation.getNombrePlaces() +
                ", Result: " + result);

        return result;
    }
    public List<Reservation> getReservationsByClient(int clientId) {
        List<Reservation> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        String query = "SELECT r.id as reservation_id, r.nombre_places, " +
                "s.date, s.heure, f.titre as film_titre, sa.numero as salle_numero " +
                "FROM " + TABLE_RESERVATION + " r " +
                "INNER JOIN " + TABLE_SEANCE + " s ON r." + KEY_ID_SEANCE + " = s.id " +
                "INNER JOIN " + TABLE_FILM + " f ON s." + KEY_ID_FILM + " = f.id " +
                "INNER JOIN " + TABLE_SALLE + " sa ON s." + KEY_ID_SALLE + " = sa.id " +
                "WHERE r." + KEY_ID_CLIENT + " = ? " +
                "ORDER BY s.date DESC, s.heure DESC";

        Log.d("DB_QUERY", "Recherche réservations pour client: " + clientId);

        Cursor c = db.rawQuery(query, new String[]{String.valueOf(clientId)});

        Log.d("DB_QUERY", "Nombre de résultats: " + c.getCount());

        while (c.moveToNext()) {
            Reservation reservation = new Reservation();
            reservation.setId(c.getInt(c.getColumnIndexOrThrow("reservation_id")));
            reservation.setNombrePlaces(c.getInt(c.getColumnIndexOrThrow("nombre_places")));
            reservation.setDate(c.getString(c.getColumnIndexOrThrow("date")));
            reservation.setHeure(c.getString(c.getColumnIndexOrThrow("heure")));
            reservation.setFilmTitre(c.getString(c.getColumnIndexOrThrow("film_titre")));
            reservation.setSalleNumero(c.getString(c.getColumnIndexOrThrow("salle_numero")));
            reservation.setIdClient(clientId);

            list.add(reservation);

            Log.d("DB_RESULT", "Réservation trouvée: " + reservation.getFilmTitre() +
                    " - " + reservation.getNombrePlaces() + " places");
        }
        c.close();
        return list;
    }

    public List<Reservation> getAllReservations() {
        List<Reservation> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT r.id as reservation_id, r.nombre_places, " +
                "s.date, s.heure, f.titre as film_titre, sa.numero as salle_numero, " +
                "u.email as client_email " +
                "FROM " + TABLE_RESERVATION + " r " +
                "INNER JOIN " + TABLE_SEANCE + " s ON r." + KEY_ID_SEANCE + " = s.id " +
                "INNER JOIN " + TABLE_FILM + " f ON s." + KEY_ID_FILM + " = f.id " +
                "INNER JOIN " + TABLE_SALLE + " sa ON s." + KEY_ID_SALLE + " = sa.id " +
                "INNER JOIN " + TABLE_USER + " u ON r." + KEY_ID_CLIENT + " = u.id " +
                "ORDER BY s.date DESC, s.heure DESC";

        Cursor c = db.rawQuery(query, null);
        while (c.moveToNext()) {
            Reservation reservation = new Reservation();
            reservation.setId(c.getInt(c.getColumnIndexOrThrow("reservation_id")));
            reservation.setNombrePlaces(c.getInt(c.getColumnIndexOrThrow("nombre_places")));
            reservation.setDate(c.getString(c.getColumnIndexOrThrow("date")));
            reservation.setHeure(c.getString(c.getColumnIndexOrThrow("heure")));
            reservation.setFilmTitre(c.getString(c.getColumnIndexOrThrow("film_titre")));
            reservation.setSalleNumero(c.getString(c.getColumnIndexOrThrow("salle_numero")));
            reservation.setClientEmail(c.getString(c.getColumnIndexOrThrow("client_email")));

            list.add(reservation);
        }
        c.close();
        return list;
    }

    public boolean deleteReservation(int id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_RESERVATION, "id=?", new String[]{String.valueOf(id)}) > 0;
    }

    public int getPlacesRestantes(int seanceId) {
        SQLiteDatabase db = getReadableDatabase();

        // Récupérer la capacité de la salle
        String capaciteQuery = "SELECT sa.capacite FROM " + TABLE_SEANCE + " s " +
                "INNER JOIN " + TABLE_SALLE + " sa ON s." + KEY_ID_SALLE + " = sa.id " +
                "WHERE s.id = ?";
        Cursor capaciteCursor = db.rawQuery(capaciteQuery, new String[]{String.valueOf(seanceId)});

        int capacite = 0;
        if (capaciteCursor.moveToFirst()) {
            capacite = capaciteCursor.getInt(0);
        }
        capaciteCursor.close();

        // Récupérer le nombre de places réservées
        String placesQuery = "SELECT SUM(" + KEY_NOMBRE_PLACES + ") as total_places FROM " + TABLE_RESERVATION +
                " WHERE " + KEY_ID_SEANCE + " = ?";
        Cursor placesCursor = db.rawQuery(placesQuery, new String[]{String.valueOf(seanceId)});

        int placesReservees = 0;
        if (placesCursor.moveToFirst()) {
            placesReservees = placesCursor.getInt(0);
        }
        placesCursor.close();

        return capacite - placesReservees;
    }
}