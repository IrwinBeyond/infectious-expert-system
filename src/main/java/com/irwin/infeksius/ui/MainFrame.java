package com.irwin.infeksius.ui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Sistem Pakar Infeksius");
        setSize(400, 200);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(2, 1));
        setLocationRelativeTo(null);

        JButton btnRule = new JButton("Rule-Based");
        JButton btnWeighted = new JButton("Weighted Rule");

        btnRule.addActionListener(e -> {
            new RuleBasedFrame().setVisible(true);
        });

        btnWeighted.addActionListener(e -> {
            new WeightedFrame().setVisible(true);
        });

        add(btnRule);
        add(btnWeighted);
    }
}