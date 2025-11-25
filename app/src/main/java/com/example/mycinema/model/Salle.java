package com.example.mycinema.model;

public class Salle {
    private int id;
    private String numero;
    private int capacite;

    public Salle() {}

    public Salle(String numero, int capacite) {
        this.numero = numero;
        this.capacite = capacite;
    }

    // Nouveau constructeur pour getAllSalles()
    public Salle(int id, String numero, int capacite) {
        this.id = id;
        this.numero = numero;
        this.capacite = capacite;
    }

    // Getters
    public int getId() { return id; }
    public String getNumero() { return numero; }
    public int getCapacite() { return capacite; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setNumero(String numero) { this.numero = numero; }
    public void setCapacite(int capacite) { this.capacite = capacite; }
}