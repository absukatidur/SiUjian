package gui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import model.StatusAttempt;
import model.StatusQuiz;

/** Kumpulan helper tema Emerald & Navy Card-Based untuk GUI Swing murni. */
public final class UiUtil {

    // Palet Utama (Emerald & Navy)
    public static final Color WARNA_NAVY = new Color(30, 58, 138);          // #1E3A8A
    public static final Color WARNA_NAVY_GELAP = new Color(23, 37, 84);     // #172554
    public static final Color WARNA_EMERALD = new Color(16, 185, 129);      // #10B981
    public static final Color WARNA_EMERALD_GELAP = new Color(5, 150, 105); // #059669
    public static final Color WARNA_MINT_BG = new Color(236, 253, 245);     // #ECFDF5
    public static final Color WARNA_MINT_BORDER = new Color(167, 243, 208); // #A7F3D0

    // Palet Netral & Permukaan
    public static final Color WARNA_BG = new Color(244, 247, 249);          // #F4F7F9
    public static final Color WARNA_CARD = Color.WHITE;
    public static final Color WARNA_BORDER = new Color(226, 232, 240);      // #E2E8F0
    public static final Color WARNA_TEKS = new Color(15, 23, 42);           // #0F172A
    public static final Color WARNA_MUTED = new Color(100, 116, 139);       // #64748B
    public static final Color WARNA_ZEBRA = new Color(248, 250, 252);       // #F8FAFC

    // Palet Status (tetap menjaga konstanta lama agar kompatibel)
    public static final Color WARNA_UTAMA = WARNA_EMERALD_GELAP;
    public static final Color WARNA_SUKSES = WARNA_EMERALD;
    public static final Color WARNA_PERINGATAN = new Color(217, 119, 6);    // #D97706
    public static final Color WARNA_BAHAYA = new Color(220, 38, 38);        // #DC2626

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

    /** Membuat panel kartu putih dengan garis tepi bersih dan padding dalam. */
    public static JPanel card(int padVertical, int padHorizontal) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(WARNA_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                new RoundedLineBorder(WARNA_BORDER, 1, 14),
                BorderFactory.createEmptyBorder(padVertical, padHorizontal, padVertical, padHorizontal)));
        return p;
    }

    /** Kartu metrik ringkasan untuk bagian atas Dashboard. */
    public static JPanel statCard(String judul, JLabel lblNilai, String subjudul, Color aksen) {
        JPanel kartu = new JPanel(new BorderLayout(12, 0));
        kartu.setBackground(WARNA_CARD);
        kartu.setBorder(BorderFactory.createCompoundBorder(
                new RoundedLineBorder(WARNA_BORDER, 1, 12),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        JPanel strip = new JPanel();
        strip.setPreferredSize(new Dimension(5, 44));
        strip.setBackground(aksen);

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(lblJudul.getFont().deriveFont(Font.BOLD, 12f));
        lblJudul.setForeground(WARNA_MUTED);

        lblNilai.setFont(lblNilai.getFont().deriveFont(Font.BOLD, 22f));
        lblNilai.setForeground(WARNA_TEKS);

        JLabel lblSub = new JLabel(subjudul);
        lblSub.setFont(lblSub.getFont().deriveFont(11.5f));
        lblSub.setForeground(aksen);

        JPanel tengah = new JPanel(new BorderLayout(0, 2));
        tengah.setOpaque(false);
        tengah.add(lblJudul, BorderLayout.NORTH);
        tengah.add(lblNilai, BorderLayout.CENTER);
        tengah.add(lblSub, BorderLayout.SOUTH);

        kartu.add(strip, BorderLayout.WEST);
        kartu.add(tengah, BorderLayout.CENTER);
        return kartu;
    }

    /** Tombol flat modern dengan sudut membulat. */
    public static JButton primaryButton(String teks) {
        return styledButton(teks, WARNA_EMERALD_GELAP, Color.WHITE, WARNA_EMERALD_GELAP);
    }

    public static JButton navyButton(String teks) {
        return styledButton(teks, WARNA_NAVY, Color.WHITE, WARNA_NAVY);
    }

    public static JButton warningButton(String teks) {
        return styledButton(teks, WARNA_PERINGATAN, Color.WHITE, WARNA_PERINGATAN);
    }

    public static JButton dangerButton(String teks) {
        return styledButton(teks, WARNA_BAHAYA, Color.WHITE, WARNA_BAHAYA);
    }

    public static JButton secondaryButton(String teks) {
        return styledButton(teks, Color.WHITE, WARNA_TEKS, WARNA_BORDER);
    }

    public static JButton styledButton(String teks, Color bg, Color fg, Color borderCol) {
        JButton b = new JButton(teks) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = getBackground();
                if (!isEnabled()) {
                    fill = new Color(226, 232, 240);
                } else if (getModel().isPressed()) {
                    fill = fill.darker();
                } else if (getModel().isRollover()) {
                    fill = bg.equals(Color.WHITE) ? new Color(241, 245, 249) : bg.brighter();
                }
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(borderCol);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 12.5f));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return b;
    }

    /** Menata input teks agar rapi dan lega. */
    public static void styleInput(JComponent field) {
        field.setBackground(Color.WHITE);
        field.setForeground(WARNA_TEKS);
        field.setFont(field.getFont().deriveFont(13f));
        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundedLineBorder(WARNA_BORDER, 1, 10),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)));
    }

    public static JTextField textField(int cols) {
        JTextField tf = new JTextField(cols);
        styleInput(tf);
        return tf;
    }

    public static JPasswordField passwordField(int cols) {
        JPasswordField pf = new JPasswordField(cols);
        styleInput(pf);
        return pf;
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

    /** Tabel bergaya modern dengan zebra striping dan badge status otomatis. */
    public static JTable table(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setRowHeight(34);
        t.setAutoCreateRowSorter(false);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(WARNA_BORDER);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setFont(t.getFont().deriveFont(13f));
        t.setSelectionBackground(WARNA_MINT_BG);
        t.setSelectionForeground(WARNA_NAVY);

        JTableHeader header = t.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 36));
        header.setBackground(new Color(241, 245, 249));
        header.setForeground(WARNA_NAVY);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 12.5f));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, WARNA_BORDER));

        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                String teks = value == null ? "" : value.toString();

                if (isSelected) {
                    lbl.setBackground(WARNA_MINT_BG);
                    lbl.setForeground(WARNA_NAVY_GELAP);
                } else {
                    lbl.setBackground(row % 2 == 0 ? Color.WHITE : WARNA_ZEBRA);
                    lbl.setForeground(WARNA_TEKS);
                }

                // Pewarnaan khusus kolom status
                if ("Dipublikasikan".equals(teks) || "Dikumpulkan".equals(teks)) {
                    lbl.setForeground(WARNA_EMERALD_GELAP);
                    lbl.setFont(lbl.getFont().deriveFont(Font.BOLD));
                } else if ("Draft".equals(teks) || "Sedang dikerjakan".equals(teks)) {
                    lbl.setForeground(WARNA_PERINGATAN);
                    lbl.setFont(lbl.getFont().deriveFont(Font.BOLD));
                } else if ("Ditutup".equals(teks) || "Waktu habis".equals(teks)) {
                    lbl.setForeground(WARNA_BAHAYA);
                    lbl.setFont(lbl.getFont().deriveFont(Font.BOLD));
                } else {
                    lbl.setFont(lbl.getFont().deriveFont(Font.PLAIN));
                }
                return lbl;
            }
        });
        return t;
    }

    /** Form sederhana label : input dalam dua kolom. */
    public static JPanel form(Object... labelDanKomponen) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 4, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < labelDanKomponen.length; i += 2) {
            c.gridy = i / 2;
            c.gridx = 0;
            c.weightx = 0;
            c.fill = GridBagConstraints.NONE;
            JLabel lbl = new JLabel(String.valueOf(labelDanKomponen[i]));
            lbl.setFont(lbl.getFont().deriveFont(Font.BOLD, 12.5f));
            lbl.setForeground(WARNA_TEKS);
            p.add(lbl, c);
            c.gridx = 1;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            Component comp = (Component) labelDanKomponen[i + 1];
            if (comp instanceof JTextField || comp instanceof JPasswordField) {
                styleInput((JComponent) comp);
            }
            p.add(comp, c);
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

    /** Border garis halus dengan sudut membulat untuk kartu dan input Swing. */
    public static class RoundedLineBorder implements Border {
        private final Color color;
        private final int thickness;
        private final int radius;

        public RoundedLineBorder(Color color, int thickness, int radius) {
            this.color = color;
            this.thickness = thickness;
            this.radius = radius;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(thickness, thickness, thickness, thickness);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }
    }

    /** Badge kapsul berwarna untuk status/tag kecil. */
    public static JLabel badge(String teks, Color bg, Color fg) {
        JLabel lbl = new JLabel(teks, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lbl.setForeground(fg);
        lbl.setFont(lbl.getFont().deriveFont(Font.BOLD, 11.5f));
        lbl.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        return lbl;
    }
}