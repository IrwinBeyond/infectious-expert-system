package com.irwin.infeksius.repository;

import com.irwin.infeksius.model.WeightedRule;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class WeightedRuleRepository {

    private List<WeightedRule> rules;

    public WeightedRuleRepository() {
        rules = new ArrayList<>();
        init();
    }

    private void init() {

        // ======================
        // Influenza (18)
        // ======================
      rules.add(new WeightedRule(
              autoWeight(1, 2, 3, 4),
              18
      ));

        // ======================
        // Demam Berdarah (19)
        // ======================
        rules.add(new WeightedRule(
                autoWeight(5, 6, 7, 8),
                19
        ));

        // ======================
        // Diabetes (20)
        // ======================
        rules.add(new WeightedRule(
                autoWeight(9, 10, 11, 12),
                20
        ));

        // ======================
        // Hipertensi (21)
        // ======================
        rules.add(new WeightedRule(
                autoWeight(13, 14, 15, 16,17),
                21
        ));
    }

    private Map<Integer, Double> autoWeight(int... gejalaIds) {
      double bobot = 1.0 / gejalaIds.length;

      Map<Integer, Double> map = new java.util.HashMap<>();
      for (int id : gejalaIds) {
        map.put(id, bobot);
      }
      return map;
    }

    public List<WeightedRule> getRules() {
      return rules;
    }
}