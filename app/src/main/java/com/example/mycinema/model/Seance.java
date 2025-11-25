package com.example.mycinema.model;

public class Seance {
    private int id;
    private int idFilm;
    private int idSalle;
    private String date;
    private String heure;

    // Champs supplémentaires pour les détails
    private String filmTitre;
    private String filmCategorie;
    private String salleNumero;
    private int salleCapacite;

    public Seance() {}

    public Seance(int idFilm, int idSalle, String date, String heure) {
        this.idFilm = idFilm;
        this.idSalle = idSalle;
        this.date = date;
        this.heure = heure;
    }

    // Nouveau constructeur pour getAllSeances()
    public Seance(int id, int idFilm, int idSalle, String date, String heure) {
        this.id = id;
        this.idFilm = idFilm;
        this.idSalle = idSalle;
        this.date = date;
        this.heure = heure;
    }

    // Getters
    public int getId() { return id; }
    public int getIdFilm() { return idFilm; }
    public int getIdSalle() { return idSalle; }
    public String getDate() { return date; }
    public String getHeure() { return heure; }
    public String getFilmTitre() { return filmTitre; }
    public String getFilmCategorie() { return filmCategorie; }
    public String getSalleNumero() { return salleNumero; }
    public int getSalleCapacite() { return salleCapacite; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setIdFilm(int idFilm) { this.idFilm = idFilm; }
    public void setIdSalle(int idSalle) { this.idSalle = idSalle; }
    public void setDate(String date) { this.date = date; }
    public void setHeure(String heure) { this.heure = heure; }
    public void setFilmTitre(String filmTitre) { this.filmTitre = filmTitre; }
    public void setFilmCategorie(String filmCategorie) { this.filmCategorie = filmCategorie; }
    public void setSalleNumero(String salleNumero) { this.salleNumero = salleNumero; }
    public void setSalleCapacite(int salleCapacite) { this.salleCapacite = salleCapacite; }
}