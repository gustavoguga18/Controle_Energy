package com.gustavo.controle_energy.models;

public class MonthlyHistory {

    public String mes;
    public String aparelho;
    public double valor;

    public MonthlyHistory(String mes, String aparelho, double valor) {
        this.mes = mes;
        this.aparelho = aparelho;
        this.valor = valor;
    }
}