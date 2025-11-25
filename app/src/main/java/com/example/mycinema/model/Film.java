package com.example.mycinema.model;

public class Film {
    private int id;
    private String titre;
    private int duree;
    private String categorie;

    public Film() {}

    public Film(String titre, int duree, String categorie) {
        this.titre = titre;
        this.duree = duree;
        this.categorie = categorie;
    }

    // Nouveau constructeur pour getAllFilms()
    public Film(int id, String titre, int duree, String categorie) {
        this.id = id;
        this.titre = titre;
        this.duree = duree;
        this.categorie = categorie;
    }

    // Getters
    public int getId() { return id; }
    public String getTitre() { return titre; }
    public int getDuree() { return duree; }
    public String getCategorie() { return categorie; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setTitre(String titre) { this.titre = titre; }
    public void setDuree(int duree) { this.duree = duree; }
    public void setCategorie(String categorie) { this.categorie = categorie; }
}