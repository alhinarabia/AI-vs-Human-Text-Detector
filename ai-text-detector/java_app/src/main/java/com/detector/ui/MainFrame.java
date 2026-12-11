package com.detector.ui;

import com.detector.db.HistoryDao;
import com.detector.db.HistoryRecord;
import com.detector.service.Prediction;
import com.detector.service.PredictionClient;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.nio.file.Files;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class MainFrame extends JFrame {
    private final PredictionClient client = new PredictionClient();
    private final HistoryDao dao = new HistoryDao();

    private final JTextArea input = new JTextArea(9, 60);
    private final JLabel resultLabel = new JLabel("Paste text and click Analyze", SwingConstants.CENTER);
    private final JProgressBar bar = new JProgressBar(0, 100);
    private final JButton analyzeBtn = new JButton("Analyze");
    private final JLabel status = new JLabel(" ");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Time", "Result", "AI %", "Text"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(tableModel);

    public MainFrame() {
        super("AI vs Human Text Detector");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane()).setBorder(new EmptyBorder(12, 12, 12, 12));

        // ---- top: input ----
        input.setLineWrap(true);
        input.setWrapStyleWord(true);
        input.setFont(new Font("SansSerif", Font.PLAIN, 14));
        JPanel top = new JPanel(new BorderLayout(5, 5));
        top.setBorder(BorderFactory.createTitledBorder("Enter text"));
        top.add(new JScrollPane(input), BorderLayout.CENTER);

        JButton loadBtn = new JButton("Load .txt file");
        JButton clearBtn = new JButton("Clear");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(loadBtn); buttons.add(clearBtn); buttons.add(analyzeBtn);
        top.add(buttons, BorderLayout.SOUTH);

        // ---- middle: result ----
        resultLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        bar.setStringPainted(true);
        JPanel mid = new JPanel(new GridLayout(2, 1, 5, 5));
        mid.setBorder(BorderFactory.createTitledBorder("Result"));
        mid.add(resultLabel); mid.add(bar);

        JPanel north = new JPanel(new BorderLayout(5, 10));
        north.add(top, BorderLayout.CENTER);
        north.add(mid, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        // ---- bottom: history ----
        table.setRowHeight(22);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(1).setMaxWidth(150);
        table.getColumnModel().getColumn(2).setMaxWidth(70);
        table.getColumnModel().getColumn(3).setMaxWidth(70);
        JButton delBtn = new JButton("Delete selected");
        JButton clearHistBtn = new JButton("Clear history");
        JPanel hb = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        hb.add(delBtn); hb.add(clearHistBtn);
        JPanel hist = new JPanel(new BorderLayout(5, 5));
        hist.setBorder(BorderFactory.createTitledBorder("History (saved in database)"));
        hist.add(new JScrollPane(table), BorderLayout.CENTER);
        hist.add(hb, BorderLayout.SOUTH);
        add(hist, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        // ---- actions ----
        analyzeBtn.addActionListener(e -> analyze());
        clearBtn.addActionListener(e -> { input.setText(""); resultLabel.setText("Paste text and click Analyze"); bar.setValue(0); });
        loadBtn.addActionListener(e -> loadFile());
        delBtn.addActionListener(e -> deleteSelected());
        clearHistBtn.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Delete ALL history?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                dao.clear(); refreshHistory();
            }
        });
        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && r >= 0) input.setText((String) tableModel.getValueAt(r, 4));
        });

        refreshHistory();
        checkServer();
        pack();
        setMinimumSize(new Dimension(800, 650));
        setLocationRelativeTo(null);
    }

    private void checkServer() {
        new SwingWorker<Boolean, Void>() {
            @Override protected Boolean doInBackground() { return client.isAlive(); }
            @Override protected void done() {
                try { status.setText(get() ? "Model server: connected" : "Model server NOT running - start python_model/server.py"); }
                catch (Exception ex) { status.setText("Model server check failed"); }
            }
        }.execute();
    }

    private void analyze() {
        String text = input.getText().trim();
        if (text.isEmpty()) { JOptionPane.showMessageDialog(this, "Please enter some text."); return; }
        analyzeBtn.setEnabled(false);
        resultLabel.setText("Analyzing...");
        new SwingWorker<Prediction, Void>() {
            @Override protected Prediction doInBackground() throws Exception { return client.predict(text); }
            @Override protected void done() {
                analyzeBtn.setEnabled(true);
                try {
                    Prediction p = get();
                    boolean ai = p.label().equals("AI");
                    resultLabel.setText(ai ? "AI-generated" : "Human-written");
                    resultLabel.setForeground(ai ? new Color(200, 40, 40) : new Color(30, 140, 60));
                    bar.setValue((int) Math.round(p.probAi() * 100));
                    bar.setString("AI probability: " + Math.round(p.probAi() * 100) + "%");
                    dao.insert(text, p.label(), p.probAi());
                    refreshHistory();
                    status.setText("Model server: connected");
                } catch (ExecutionException ex) {
                    resultLabel.setText("Error");
                    JOptionPane.showMessageDialog(MainFrame.this,
                            "Could not get a prediction.\nIs the Python server running?\n\n" + ex.getCause().getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                } catch (InterruptedException ignored) { }
            }
        }.execute();
    }

    private void loadFile() {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try { input.setText(Files.readString(fc.getSelectedFile().toPath())); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, "Cannot read file: " + ex.getMessage()); }
        }
    }

    private void deleteSelected() {
        int r = table.getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(this, "Select a row first."); return; }
        dao.delete((Integer) tableModel.getValueAt(r, 0));
        refreshHistory();
    }

    private void refreshHistory() {
        tableModel.setRowCount(0);
        List<HistoryRecord> all = dao.findAll();
        for (HistoryRecord h : all)
            tableModel.addRow(new Object[]{h.id(), h.createdAt(), h.label(),
                    Math.round(h.probAi() * 100) + "%", h.text()});
    }
}
