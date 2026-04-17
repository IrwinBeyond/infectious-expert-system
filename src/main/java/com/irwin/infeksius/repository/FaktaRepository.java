package com.irwin.infeksius.repository;

import com.irwin.infeksius.model.Fakta;
import com.irwin.infeksius.model.FaktaType;

import java.util.HashMap;
import java.util.Map;

public class FaktaRepository {

    private Map<Integer, Fakta> faktaMap;

    public FaktaRepository() {
        faktaMap = new HashMap<>();
        init();
    }

    private void init() {

        // ======================
        // INPUT (1–17)
        // ======================
        faktaMap.put(1, new Fakta(1, "Demam", FaktaType.INPUT, "Gejala Umum"));
        faktaMap.put(2, new Fakta(2, "Batuk", FaktaType.INPUT, "Gejala Pernapasan"));
        faktaMap.put(3, new Fakta(3, "Pilek", FaktaType.INPUT, "Gejala Pernapasan"));
        faktaMap.put(4, new Fakta(4, "Sakit tenggorokan", FaktaType.INPUT, "Gejala Pernapasan"));
        faktaMap.put(5, new Fakta(5, "Demam tinggi", FaktaType.INPUT, "Gejala Umum"));
        faktaMap.put(6, new Fakta(6, "Nyeri sendi", FaktaType.INPUT, "Gejala Umum"));
        faktaMap.put(7, new Fakta(7, "Ruam kulit", FaktaType.INPUT, "Gejala Kulit"));
        faktaMap.put(8, new Fakta(8, "Mual", FaktaType.INPUT, "Gejala Pencernaan"));
        faktaMap.put(9, new Fakta(9, "Sering haus", FaktaType.INPUT, "Gejala Metabolik"));
        faktaMap.put(10, new Fakta(10, "Sering buang air kecil", FaktaType.INPUT, "Gejala Metabolik"));
        faktaMap.put(11, new Fakta(11, "Mudah lelah", FaktaType.INPUT, "Gejala Umum"));
        faktaMap.put(12, new Fakta(12, "Luka sulit sembuh", FaktaType.INPUT, "Gejala Metabolik"));
        faktaMap.put(13, new Fakta(13, "Sakit kepala", FaktaType.INPUT, "Gejala Umum"));
        faktaMap.put(14, new Fakta(14, "Pusing", FaktaType.INPUT, "Gejala Umum"));
        faktaMap.put(15, new Fakta(15, "Penglihatan kabur", FaktaType.INPUT, "Gejala Metabolik"));
        faktaMap.put(16, new Fakta(16, "Tekanan darah tinggi", FaktaType.INPUT, "Gejala Kardiovaskular"));
        faktaMap.put(17, new Fakta(17, "Mimisan", FaktaType.INPUT, "Gejala Kardiovaskular"));

        // ======================
        // INTERMEDIATE (18–21)
        // ======================
        faktaMap.put(18, new Fakta(18, "Influenza", FaktaType.INTERMEDIATE, "Penyakit"));
        faktaMap.put(19, new Fakta(19, "Demam Berdarah", FaktaType.INTERMEDIATE, "Penyakit"));
        faktaMap.put(20, new Fakta(20, "Diabetes", FaktaType.INTERMEDIATE, "Penyakit"));
        faktaMap.put(21, new Fakta(21, "Hipertensi", FaktaType.INTERMEDIATE, "Penyakit"));

        // ======================
        // OUTPUT (22–23)
        // ======================
        faktaMap.put(22, new Fakta(22, "Infeksi", FaktaType.OUTPUT, "Kategori"));
        faktaMap.put(23, new Fakta(23, "Non-Infeksi", FaktaType.OUTPUT, "Kategori"));
    }

    public Fakta get(int id) {
        return faktaMap.get(id);
    }

    public Map<Integer, Fakta> getAll() {
        return faktaMap;
    }
}