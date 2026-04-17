package com.irwin.infeksius.ui;

import com.irwin.infeksius.model.Fakta;
import com.irwin.infeksius.model.FaktaType;
import com.irwin.infeksius.repository.FaktaRepository;
import com.irwin.infeksius.repository.RuleRepository;
import com.irwin.infeksius.service.ForwardChainingService;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class RuleBasedFrame extends JFrame {

    private FaktaRepository faktaRepo;
    private RuleRepository ruleRepo;
    private ForwardChainingService service;

    private Map<Integer, JCheckBox> checkboxMap;
    private JTextArea resultArea;

    public RuleBasedFrame() {
        faktaRepo = new FaktaRepository();
        ruleRepo = new RuleRepository();
        service = new ForwardChainingService(faktaRepo, ruleRepo);

        checkboxMap = new LinkedHashMap<>();

        setTitle("Rule-Based Diagnosis");
        setSize(600, 600);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        initUI();
    }

    private void initUI() {

        JPanel panelGejala = new JPanel();
        panelGejala.setLayout(new BoxLayout(panelGejala, BoxLayout.Y_AXIS));

        // kategori → panel (pakai LinkedHashMap biar urut)
        Map<String, JPanel> kategoriPanelMap = new LinkedHashMap<>();

        // generate checkbox
        faktaRepo.getAll().values().stream()
                .filter(f -> f.getType() == FaktaType.INPUT)
                .sorted((a, b) -> Integer.compare(a.getId(), b.getId()))
                .forEach(fakta -> {

                    kategoriPanelMap.putIfAbsent(
                            fakta.getKategori(),
                            createKategoriPanel(fakta.getKategori())
                    );

                    JPanel kategoriPanel = kategoriPanelMap.get(fakta.getKategori());

                    JCheckBox cb = new JCheckBox(fakta.getId() + ". " + fakta.getNama());
                    checkboxMap.put(fakta.getId(), cb);

                    kategoriPanel.add(cb);
                });

        // tambahkan ke panel utama
        for (JPanel p : kategoriPanelMap.values()) {
            panelGejala.add(p);
            panelGejala.add(Box.createVerticalStrut(10));
        }

        JButton btnDiagnosa = new JButton("Diagnosa");
        JButton btnReset = new JButton("Reset");

        resultArea = new JTextArea();
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setEditable(false);

        btnDiagnosa.addActionListener(e -> prosesDiagnosa());
        btnReset.addActionListener(e -> resetForm());

        JPanel panelButton = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelButton.add(btnDiagnosa);
        panelButton.add(btnReset);

        JScrollPane gejalaScroll = new JScrollPane(panelGejala);
        JScrollPane resultScroll = new JScrollPane(resultArea);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                gejalaScroll,
                resultScroll
        );

        splitPane.setDividerLocation(350);
        splitPane.setResizeWeight(0.7);

        add(splitPane, BorderLayout.CENTER);
        add(panelButton, BorderLayout.SOUTH);
    }

    private void prosesDiagnosa() {

        // ======================
        // VALIDASI INPUT
        // ======================
        int jumlah = 0;
        for (JCheckBox cb : checkboxMap.values()) {
            if (cb.isSelected()) jumlah++;
        }

        if (jumlah < 2) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih minimal 2 gejala.",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // reset fakta
        for (Fakta f : faktaRepo.getAll().values()) {
            f.setTrue(false);
        }

        // set input
        for (Map.Entry<Integer, JCheckBox> entry : checkboxMap.entrySet()) {
            if (entry.getValue().isSelected()) {
                faktaRepo.get(entry.getKey()).setTrue(true);
            }
        }

        // inferensi
        service.infer();

        StringBuilder hasil = new StringBuilder();

        // ======================
        // HASIL DIAGNOSA
        // ======================
        hasil.append("=== HASIL DIAGNOSA ===\n\n");

        boolean adaPenyakit = false;
        for (Fakta f : faktaRepo.getAll().values()) {
            if (f.getType() == FaktaType.INTERMEDIATE && f.isTrue()) {
                hasil.append("Penyakit: ").append(f.getNama()).append("\n");
                adaPenyakit = true;
            }
        }

        boolean adaKategori = false;
        for (Fakta f : faktaRepo.getAll().values()) {
            if (f.getType() == FaktaType.OUTPUT && f.isTrue()) {
                hasil.append("Kategori: ").append(f.getNama()).append("\n");
                adaKategori = true;
            }
        }

        if (!adaPenyakit && !adaKategori) {
            hasil.append("Gejala belum cukup untuk menentukan diagnosis.\n");
        }

        // ======================
        // GEJALA INPUT
        // ======================
        hasil.append("\n=== GEJALA YANG DIPILIH ===\n");

        for (Map.Entry<Integer, JCheckBox> entry : checkboxMap.entrySet()) {
            if (entry.getValue().isSelected()) {
                Fakta f = faktaRepo.get(entry.getKey());

                hasil.append(f.getId())
                        .append(". ")
                        .append(f.getNama())
                        .append("\n");
            }
        }

        resultArea.setText(hasil.toString());
        resultArea.setCaretPosition(0);
    }

    private void resetForm() {

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin mereset semua input?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        for (JCheckBox cb : checkboxMap.values()) {
            cb.setSelected(false);
        }

        for (Fakta f : faktaRepo.getAll().values()) {
            f.setTrue(false);
        }

        resultArea.setText("");
        resultArea.setCaretPosition(0);
    }

    private JPanel createKategoriPanel(String title) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder(title));
        return panel;
    }
}