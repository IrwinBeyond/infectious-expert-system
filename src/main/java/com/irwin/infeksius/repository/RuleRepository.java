package com.irwin.infeksius.repository;

import com.irwin.infeksius.model.Rule;

import java.util.ArrayList;
import java.util.List;

public class RuleRepository {

    private List<Rule> rules;

    public RuleRepository() {
        rules = new ArrayList<>();
        init();
    }

    private void init() {

        // ======================
        // GEJALA → PENYAKIT
        // ======================

        // Influenza (18)
        rules.add(new Rule(List.of(1, 2, 3, 4), 18));

        // Demam Berdarah (19)
        rules.add(new Rule(List.of(5, 6, 7, 8), 19));

        // Diabetes (20)
        rules.add(new Rule(List.of(9, 10, 11, 12), 20));

        // Hipertensi (21)
        rules.add(new Rule(List.of(13, 14, 15, 16,17), 21));

        // ======================
        // PENYAKIT → KATEGORI
        // ======================

        // Infeksi (22)
        rules.add(new Rule(List.of(18), 22));
        rules.add(new Rule(List.of(19), 22));

        // Non-Infeksi (23)
        rules.add(new Rule(List.of(20), 23));
        rules.add(new Rule(List.of(21), 23));
    }

    public List<Rule> getRules() {
        return rules;
    }
}