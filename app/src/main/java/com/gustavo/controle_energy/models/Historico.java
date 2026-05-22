package com.gustavo.controle_energy.models;

public class Historico {

    private String mes;
    private double valor;

    public Historico(String mes, double valor) {
        this.mes = mes;
        this.valor = valor;
    }

    public String getMes() {
        return mes;
    }

    public double getValor() {
        return valor;
    }
}