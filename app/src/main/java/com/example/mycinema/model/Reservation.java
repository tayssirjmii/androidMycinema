package com.example.mycinema.model;

public class Reservation {
    private int id;
    private int idClient;
    private int idSeance;
    private int nombrePlaces;

    // Champs supplémentaires pour l'affichage
    private String date;
    private String heure;
    private String filmTitre;
    private String salleNumero;
    private String clientEmail;

    public Reservation() {}

    // CONSTRUCTEUR POUR LA CRÉATION DE RÉSERVATION
    public Reservation(int idClient, int idSeance, int nombrePlaces) {
        this.idClient = idClient;
        this.idSeance = idSeance;
        this.nombrePlaces = nombrePlaces;
    }

    // Getters
    public int getId() { return id; }
    public int getIdClient() { return idClient; }
    public int getIdSeance() { return idSeance; }
    public int getNombrePlaces() { return nombrePlaces; }
    public String getDate() { return date; }
    public String getHeure() { return heure; }
    public String getFilmTitre() { return filmTitre; }
    public String getSalleNumero() { return salleNumero; }
    public String getClientEmail() { return clientEmail; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setIdClient(int idClient) { this.idClient = idClient; }
    public void setIdSeance(int idSeance) { this.idSeance = idSeance; }
    public void setNombrePlaces(int nombrePlaces) { this.nombrePlaces = nombrePlaces; }
    public void setDate(String date) { this.date = date; }
    public void setHeure(String heure) { this.heure = heure; }
    public void setFilmTitre(String filmTitre) { this.filmTitre = filmTitre; }
    public void setSalleNumero(String salleNumero) { this.salleNumero = salleNumero; }
    public void setClientEmail(String clientEmail) { this.clientEmail = clientEmail; }
}