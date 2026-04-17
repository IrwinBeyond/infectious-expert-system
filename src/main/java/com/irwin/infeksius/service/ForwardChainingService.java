package com.irwin.infeksius.service;

import com.irwin.infeksius.model.Fakta;
import com.irwin.infeksius.model.Rule;
import com.irwin.infeksius.repository.FaktaRepository;
import com.irwin.infeksius.repository.RuleRepository;

public class ForwardChainingService {

    private FaktaRepository faktaRepo;
    private RuleRepository ruleRepo;

    public ForwardChainingService(FaktaRepository faktaRepo, RuleRepository ruleRepo) {
        this.faktaRepo = faktaRepo;
        this.ruleRepo = ruleRepo;
    }

    public void infer() {
        boolean changed;

        do {
            changed = false;

            for (Rule rule : ruleRepo.getRules()) {

                if (isKondisiTerpenuhi(rule)) {

                    Fakta hasil = faktaRepo.get(rule.getHasil());

                    if (hasil != null && !hasil.isTrue()) {
                        hasil.setTrue(true);
                        changed = true;
                    }
                }
            }

        } while (changed);
    }

    private boolean isKondisiTerpenuhi(Rule rule) {

        for (Integer kondisiId : rule.getKondisi()) {

            Fakta fakta = faktaRepo.get(kondisiId);

            // jika fakta tidak ada atau belum true → gagal
            if (fakta == null || !fakta.isTrue()) {
                return false;
            }
        }

        return true;
    }
}