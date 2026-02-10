package com.example.bbdd_antroid2.db;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasca")
public class Tasca {

    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo(name = "titol")
    public String titol;

    @ColumnInfo(name = "descripcio")
    public String descripcio;

    @ColumnInfo(name = "estat")
    public String estat;

    @ColumnInfo(name = "data_creacio")
    public long dataCreacio;

    @ColumnInfo(name = "data_canvi")
    public long dataCanvi;

    public Tasca(String titol, String descripcio, String estat, long dataCreacio, long dataCanvi) {
        this.titol = titol;
        this.descripcio = descripcio;
        this.estat = estat;
        this.dataCreacio = dataCreacio;
        this.dataCanvi = dataCanvi;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setTitol(String titol) {
        this.titol = titol;
    }

    public void setDescripcio(String descripcio) {
        this.descripcio = descripcio;
    }

    public void setEstat(String estat) {
        this.estat = estat;
    }

    public void setDataCreacio(long dataCreacio) {
        this.dataCreacio = dataCreacio;
    }

    public void setDataCanvi(long dataCanvi) {
        this.dataCanvi = dataCanvi;
    }

    // Getters
    public int getId() { return id; }
    public String getTitol() { return titol; }
    public String getDescripcio() { return descripcio; }
    public String getEstat() { return estat; }
    public long getDataCreacio() { return dataCreacio; }
    public long getDataCanvi() { return dataCanvi; }
}