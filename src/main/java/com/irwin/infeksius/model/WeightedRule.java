package com.irwin.infeksius.model;

import java.util.Map;

public class WeightedRule {

    private Map<Integer, Double> kondisi; // gejala + bobot
    private int hasil; // penyakit

    public WeightedRule(Map<Integer, Double> kondisi, int hasil) {
        this.kondisi = kondisi;
        this.hasil = hasil;
    }

    public Map<Integer, Double> getKondisi() {
        return kondisi;
    }

    public int getHasil() {
        return hasil;
    }

    // total bobot
    public double getTotalBobot() {
        return kondisi.values().stream().mapToDouble(Double::doubleValue).sum();
    }
}