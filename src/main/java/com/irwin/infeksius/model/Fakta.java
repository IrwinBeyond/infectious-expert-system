package com.irwin.infeksius.model;

public class Fakta {

    private int id;
    private String nama;
    private FaktaType type;
    private boolean nilai;
    private String kategori; // untuk grouping UI

    public Fakta(int id, String nama, FaktaType type, String kategori) {
        this.id = id;
        this.nama = nama;
        this.type = type;
        this.kategori = kategori;
        this.nilai = false;
    }

    public int getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public FaktaType getType() {
        return type;
    }

    public boolean isTrue() {
        return nilai;
    }

    public void setTrue(boolean nilai) {
        this.nilai = nilai;
    }

    public String getKategori() {
        return kategori;
    }
}