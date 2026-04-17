package com.irwin.infeksius.model;

import java.util.List;

public class Rule {

    private List<Integer> kondisi;
    private int hasil;
    private double bobot;

    public Rule(List<Integer> kondisi, int hasil) {
        this.kondisi = kondisi;
        this.hasil = hasil;
        this.bobot = 1.0; // default (tanpa bobot)
    }

    public Rule(List<Integer> kondisi, int hasil, double bobot) {
        this.kondisi = kondisi;
        this.hasil = hasil;
        this.bobot = bobot;
    }

    public List<Integer> getKondisi() {
        return kondisi;
    }

    public int getHasil() {
        return hasil;
    }

    public double getBobot() {
        return bobot;
    }
}