package gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerDateModel;
import javax.swing.table.DefaultTableModel;
import model.StatusAttempt;
import model.StatusQuiz;

public final class UiUtil {
     public static final Color WARNA_UTAMA = new Color(37, 99, 235);
    public static final Color WARNA_BAHAYA = new Color(220, 38, 38);
    public static final Color WARNA_SUKSES = new Color(22, 163, 74);
    public static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private UiUtil() {
    }

    public static String format(LocalDateTime waktu) {
        return waktu == null ? "-" : waktu.format(FORMAT_WAKTU);
    }

    public static String formatNilai(Double nilai) {
        return nilai == null ? "-" : String.format("%.2f", nilai);
    }

    public static String formatDurasi(long detik) {
        long jam = detik / 3600;
        long menit = (detik % 3600) / 60;
        long sisa = detik % 60;
        return jam > 0 ? String.format("%d:%02d:%02d", jam, menit, sisa) : String.format("%02d:%02d", menit, sisa);
    }

    public static String label(StatusQuiz status) {
        return switch (status) {
            case DRAFT -> "Draft";
            case PUBLISHED -> "Dipublikasikan";
            case CLOSED -> "Ditutup";
        };
    }

    public static String label(StatusAttempt status) {
        return switch (status) {
            case IN_PROGRESS -> "Sedang dikerjakan";
            case SUBMITTED -> "Dikumpulkan";
            case TIMEOUT -> "Waktu habis";
        };
    }

    public static String ringkas(String teks, int maks) {
        if (teks == null) {
            return "";
        }
        String satuBaris = teks.replaceAll("\\s+", " ").trim();
        return satuBaris.length() <= maks ? satuBaris : satuBaris.substring(0, maks - 3) + "...";
    }

    public static JSpinner dateSpinner(LocalDateTime awal) {
        Date date = Date.from(awal.atZone(ZoneId.systemDefault()).toInstant());
        JSpinner spinner = new JSpinner(new SpinnerDateModel(date, null, null, java.util.Calendar.MINUTE));
        spinner.setEditor(new JSpinner.DateEditor(spinner, "dd-MM-yyyy HH:mm"));
        return spinner;
    }

    public static LocalDateTime nilaiSpinner(JSpinner spinner) {
        Date date = (Date) spinner.getValue();
        return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault()).withSecond(0).withNano(0);
    }

    /** Model tabel yang tidak bisa diedit langsung. */
    public static DefaultTableModel tableModel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static JTable table(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setRowHeight(26);
        t.setAutoCreateRowSorter(false);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setFont(t.getTableHeader().getFont().deriveFont(Font.BOLD));
        return t;
    }

    /** Form sederhana label : input dalam dua kolom. */
    public static JPanel form(Object... labelDanKomponen) {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.NORTHWEST;
        for (int i = 0; i < labelDanKomponen.length; i += 2) {
            c.gridy = i / 2;
            c.gridx = 0;
            c.weightx = 0;
            c.fill = GridBagConstraints.NONE;
            p.add(new JLabel(String.valueOf(labelDanKomponen[i])), c);
            c.gridx = 1;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            p.add((Component) labelDanKomponen[i + 1], c);
        }
        return p;
    }

    public static JComponent padding(JComponent comp, int px) {
        comp.setBorder(BorderFactory.createEmptyBorder(px, px, px, px));
        return comp;
    }

    public static void info(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Gagal", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean konfirmasi(Component parent, String pesan) {
        return JOptionPane.showConfirmDialog(parent, pesan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Menampilkan dialog form OK/Batal. @return true jika OK */
    public static boolean dialogForm(Component parent, String judul, JComponent isi) {
        return JOptionPane.showConfirmDialog(parent, isi, judul,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }
}


