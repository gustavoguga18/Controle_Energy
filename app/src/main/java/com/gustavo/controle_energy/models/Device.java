package com.gustavo.controle_energy.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "devices")
public class Device {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String nome;
    public double potencia;
    public double horasDia;
    public int diasMes;
    public double tarifa;
    public double valorMensal;
}