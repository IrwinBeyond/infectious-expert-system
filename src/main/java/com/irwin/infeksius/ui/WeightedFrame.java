package com.irwin.infeksius.ui;

import com.irwin.infeksius.model.Fakta;
import com.irwin.infeksius.model.FaktaType;
import com.irwin.infeksius.repository.FaktaRepository;
import com.irwin.infeksius.repository.WeightedRuleRepository;
import com.irwin.infeksius.service.WeightedInferenceService;
import com.irwin.infeksius.repository.RuleRepository;
import com.irwin.infeksius.service.ForwardChainingService;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class WeightedFrame extends JFrame {

    private FaktaRepository faktaRepo;
    private WeightedRuleRepository ruleRepo;
    private WeightedInferenceService service;
    private RuleRepository ruleRepoForward;
    private ForwardChainingService forwardService;


    private Map<Integer, JCheckBox> checkboxMap;
    private JTextArea resultArea;
    private JTextField thresholdField;

    public WeightedFrame() {
        faktaRepo = new FaktaRepository();
        ruleRepo = new WeightedRuleRepository();
        service = new WeightedInferenceService(faktaRepo, ruleRepo);
        ruleRepoForward = new RuleRepository();
        forwardService = new ForwardChainingService(faktaRepo, ruleRepoForward);

        checkboxMap = new LinkedHashMap<>();

        setTitle("Weighted Diagnosis");
        setSize(650, 650);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        initUI();
    }

    private void initUI() {

        // ===== Panel Gejala (group by kategori) =====
        JPanel panelGejala = new JPanel();
        panelGejala.setLayout(new BoxLayout(panelGejala, BoxLayout.Y_AXIS));

        Map<String, JPanel> kategoriPanelMap = new LinkedHashMap<>();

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

        for (JPanel p : kategoriPanelMap.values()) {
            panelGejala.add(p);
            panelGejala.add(Box.createVerticalStrut(10));
        }

        JScrollPane gejalaScroll = new JScrollPane(panelGejala);

        // ===== Panel Output =====
        resultArea = new JTextArea();
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setEditable(false);

        JScrollPane resultScroll = new JScrollPane(resultArea);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                gejalaScroll,
                resultScroll
        );
        splitPane.setDividerLocation(350);
        splitPane.setResizeWeight(0.7);

        // ===== Panel Kontrol (threshold + tombol) =====
        JPanel panelControl = new JPanel(new FlowLayout(FlowLayout.CENTER));

        JLabel lblThreshold = new JLabel("Threshold (%): ");
        thresholdField = new JTextField("50", 5); // default 50%

        JButton btnDiagnosa = new JButton("Diagnosa");
        JButton btnReset = new JButton("Reset");

        btnDiagnosa.addActionListener(e -> prosesDiagnosa());
        btnReset.addActionListener(e -> resetForm());

        panelControl.add(lblThreshold);
        panelControl.add(thresholdField);
        panelControl.add(btnDiagnosa);
        panelControl.add(btnReset);

        add(splitPane, BorderLayout.CENTER);
        add(panelControl, BorderLayout.SOUTH);
    }

    private void prosesDiagnosa() {

        // ===== VALIDASI INPUT GEJALA =====
        int jumlah = 0;
        for (JCheckBox cb : checkboxMap.values()) {
            if (cb.isSelected()) jumlah++;
        }

        if (jumlah < 1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih minimal 1 gejala.",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // ===== VALIDASI THRESHOLD =====
        double threshold;
        try {
            threshold = Double.parseDouble(thresholdField.getText());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Threshold harus berupa angka.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        if (threshold < 0 || threshold > 100) {
            JOptionPane.showMessageDialog(
                    this,
                    "Threshold harus antara 0 - 100.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        // ===== RESET FAKTA =====
        for (Fakta f : faktaRepo.getAll().values()) {
            f.setTrue(false);
        }

        // ===== SET INPUT =====
        for (Map.Entry<Integer, JCheckBox> entry : checkboxMap.entrySet()) {
            if (entry.getValue().isSelected()) {
                faktaRepo.get(entry.getKey()).setTrue(true);
            }
        }

        // ===== INFERENSI =====
        Map<Integer, Double> hasil = service.infer();

        StringBuilder sb = new StringBuilder();
        sb.append("=== HASIL DIAGNOSA (WEIGHTED) ===\n\n");

        boolean ada = false;

        for (Map.Entry<Integer, Double> entry : hasil.entrySet()) {

            int penyakitId = entry.getKey();
            double persen = entry.getValue();

            Fakta penyakit = faktaRepo.get(penyakitId);

            if (persen >= threshold) {
                sb.append("✔ ");
                ada = true;
            } else {
                sb.append("- ");
            }

            sb.append(penyakit.getNama())
              .append(" → ")
              .append(String.format("%.2f", persen))
              .append("%\n");
        }

        if (!ada) {
            sb.append("\nTidak ada penyakit yang memenuhi threshold.\n");
        }

        sb.append("\n=== KATEGORI ===\n");

        // reset semua fakta dulu
        for (Fakta f : faktaRepo.getAll().values()) {
            if (f.getType() != FaktaType.INPUT) {
                f.setTrue(false);
            }
        }

        // aktifkan penyakit yang lolos threshold
        for (Map.Entry<Integer, Double> entry : hasil.entrySet()) {
            if (entry.getValue() >= threshold) {
                Fakta penyakit = faktaRepo.get(entry.getKey());
                if (penyakit != null) {
                    penyakit.setTrue(true);
                }
            }
        }

        // jalankan forward chaining untuk kategori
        forwardService.infer();

        // ambil hasil kategori
        boolean adaKategori = false;

        for (Fakta f : faktaRepo.getAll().values()) {
            if (f.getType() == FaktaType.OUTPUT && f.isTrue()) {
                sb.append("✔ ").append(f.getNama()).append("\n");
                adaKategori = true;
            }
        }

        if (!adaKategori) {
            sb.append("Tidak dapat menentukan kategori.\n");
        }

        // ===== GEJALA TERPILIH =====
        sb.append("\n=== GEJALA YANG DIPILIH ===\n");

        for (Map.Entry<Integer, JCheckBox> entry : checkboxMap.entrySet()) {
            if (entry.getValue().isSelected()) {
                Fakta f = faktaRepo.get(entry.getKey());
                sb.append(f.getId()).append(". ").append(f.getNama()).append("\n");
            }
        }

        resultArea.setText(sb.toString());
        resultArea.setCaretPosition(0);
    }

    private void resetForm() {

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin mereset?",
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
        thresholdField.setText("50");
    }

    private JPanel createKategoriPanel(String title) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder(title));
        return panel;
    }
}