package com.gustavo.controle_energy.utils;

public class EnergyCalculator {

    public static double calcularConsumo(
            double potencia,
            double horas,
            int dias) {

        return ((potencia * horas) / 1000) * dias;
    }

    public static double calcularValor(
            double consumo,
            double tarifa) {

        return consumo * tarifa;
    }
}