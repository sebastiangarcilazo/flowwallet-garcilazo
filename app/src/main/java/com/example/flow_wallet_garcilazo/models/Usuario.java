package com.example.flow_wallet_garcilazo.models;

public class Usuario {

    private String uid;
    private String nombre;
    private String email;
    private double saldo;
    public Usuario() {
    }

    public Usuario(String uid, String nombre, String email, double saldo) {
        this.uid = uid;
        this.nombre = nombre;
        this.email = email;
        this.saldo = saldo;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public double getSaldo() {
        return saldo;
    }

    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }
}

