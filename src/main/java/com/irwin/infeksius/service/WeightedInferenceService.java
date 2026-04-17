package com.irwin.infeksius.service;

import com.irwin.infeksius.model.Fakta;
import com.irwin.infeksius.model.WeightedRule;
import com.irwin.infeksius.repository.FaktaRepository;
import com.irwin.infeksius.repository.WeightedRuleRepository;

import java.util.*;

public class WeightedInferenceService {

    private FaktaRepository faktaRepo;
    private WeightedRuleRepository ruleRepo;

    public WeightedInferenceService(FaktaRepository faktaRepo, WeightedRuleRepository ruleRepo) {
        this.faktaRepo = faktaRepo;
        this.ruleRepo = ruleRepo;
    }

    public Map<Integer, Double> infer() {

        Map<Integer, Double> hasil = new HashMap<>();

        for (WeightedRule rule : ruleRepo.getRules()) {

            double score = 0.0;

            // hitung bobot terpenuhi
            for (Map.Entry<Integer, Double> entry : rule.getKondisi().entrySet()) {

                int faktaId = entry.getKey();
                double bobot = entry.getValue();

                Fakta fakta = faktaRepo.get(faktaId);

                if (fakta != null && fakta.isTrue()) {
                    score += bobot;
                }
            }

            // normalisasi ke persen
            double persen = (score / rule.getTotalBobot()) * 100.0;

            hasil.put(rule.getHasil(), persen);
        }

        return sortDescending(hasil);
    }

    // sorting descending berdasarkan nilai
    private Map<Integer, Double> sortDescending(Map<Integer, Double> map) {

        List<Map.Entry<Integer, Double>> list = new ArrayList<>(map.entrySet());

        list.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));

        Map<Integer, Double> sorted = new LinkedHashMap<>();

        for (Map.Entry<Integer, Double> entry : list) {
            sorted.put(entry.getKey(), entry.getValue());
        }

        return sorted;
    }
}