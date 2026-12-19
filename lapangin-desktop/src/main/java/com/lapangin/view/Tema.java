package com.lapangin.view;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.lapangin.model.FormatIndonesia;
import com.lapangin.model.JadwalHarian;
import com.lapangin.model.StatusBooking;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

/**
 * Colors, fonts and component styles of PRD 12 in one place. Call {@link #pasang()} once before any window exists.
 */
public final class Tema {

    public static final Color PRIMARY = new Color(0x0284C7);
    public static final Color ON_PRIMARY = Color.BLACK;
    public static final Color SECONDARY = new Color(0x0EA5E9);
    public static final Color ACCENT = new Color(0x059669);
    public static final Color ON_ACCENT = Color.BLACK;
    public static final Color BACKGROUND = new Color(0xF0F9FF);
    public static final Color FOREGROUND = new Color(0x0F172A);
    public static final Color CARD = Color.WHITE;
    public static final Color MUTED = new Color(0xEFF7FB);
    public static final Color MUTED_FOREGROUND = new Color(0x475569);
    public static final Color BORDER = new Color(0xE0F0F8);
    public static final Color DESTRUCTIVE = new Color(0xDC2626);
    public static final Color ON_DESTRUCTIVE = Color.WHITE;

    /** Darker primary for links and pressed buttons; reaches 4.5:1 contrast on the window background. */
    public static final Color PRIMARY_GELAP = new Color(0x0369A1);

    /** Darker destructive red for small error text; reaches 4.5:1 contrast on the window background. */
    public static final Color ERROR_TEKS = new Color(0xB91C1C);

    /** Light primary tint for selected rows of a table that has lost focus. */
    public static final Color SELECTION_INACTIVE = new Color(0xBAE6FD);

    /** Light amber for slots with the evening rate; dark text on it reaches 4.5:1. */
    public static final Color TARIF_MALAM = new Color(0xFEF3C7);

    public static final int JARAK = 16;
    public static final int FONT_ISI = 14;

    private static final String FONT_ISI_NAMA = "Segoe UI";
    private static final Font FONT_JUDUL = muatFont("/fonts/BebasNeue-Regular.ttf");

    private Tema() {
    }

    /** Installs FlatLaf with the PRD palette, 14 pt text and rounded, clearly focused components. */
    public static void pasang() {
        FlatLaf.setGlobalExtraDefaults(Map.of(
                "@accentColor", hex(PRIMARY),
                "@background", hex(BACKGROUND),
                "@foreground", hex(FOREGROUND),
                "@selectionBackground", hex(SECONDARY),
                "@selectionForeground", hex(ON_PRIMARY),
                "@selectionInactiveBackground", hex(SELECTION_INACTIVE),
                "@selectionInactiveForeground", hex(ON_PRIMARY)));
        FlatLightLaf.setup();

        UIManager.put("defaultFont", new Font(FONT_ISI_NAMA, Font.PLAIN, FONT_ISI));
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("Component.focusWidth", 2);
        UIManager.put("Component.focusColor", SECONDARY);
        UIManager.put("Button.minimumWidth", 96);
        UIManager.put("Button.default.background", PRIMARY);
        UIManager.put("Button.default.foreground", ON_PRIMARY);
        UIManager.put("Button.default.hoverBackground", SECONDARY);
        UIManager.put("Button.default.pressedBackground", PRIMARY_GELAP);
        UIManager.put("Button.default.borderColor", PRIMARY);
        UIManager.put("ToggleButton.selectedBackground", PRIMARY);
        UIManager.put("ToggleButton.selectedForeground", ON_PRIMARY);

        UIManager.put("TabbedPane.underlineColor", SECONDARY);
        UIManager.put("TabbedPane.selectedForeground", FOREGROUND);
        UIManager.put("TabbedPane.hoverColor", MUTED);
        UIManager.put("TabbedPane.tabHeight", 40);
        UIManager.put("TabbedPane.tabInsets", new Insets(4, 20, 4, 20));
        UIManager.put("TabbedPane.tabSelectionHeight", 3);

        UIManager.put("Table.rowHeight", 34);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("Table.alternateRowColor", MUTED);
        UIManager.put("Table.cellMargins", new Insets(2, 12, 2, 12));
        UIManager.put("TableHeader.background", MUTED);
        UIManager.put("TableHeader.foreground", FOREGROUND);
        UIManager.put("TableHeader.separatorColor", BORDER);
        UIManager.put("TableHeader.bottomSeparatorColor", BORDER);
        UIManager.put("TableHeader.height", 38);
        UIManager.put("TableHeader.cellMargins", new Insets(4, 12, 4, 12));
        UIManager.put("TableHeader.font", new FontUIResource(new Font(FONT_ISI_NAMA, Font.BOLD, FONT_ISI)));
    }

    /** Page and logo title in Bebas Neue (PRD 12.2); Segoe UI bold when the font file is not available. */
    public static Font fontJudul(float ukuran) {
        if (FONT_JUDUL != null) {
            return FONT_JUDUL.deriveFont(ukuran);
        }
        return new Font(FONT_ISI_NAMA, Font.BOLD, Math.round(ukuran));
    }

    public static JLabel logo(float ukuran) {
        JLabel label = new JLabel("LAPANGIN");
        label.setFont(fontJudul(ukuran));
        label.setForeground(PRIMARY);
        return label;
    }

    public static void utama(JButton tombol) {
        gayaTombol(tombol, PRIMARY, ON_PRIMARY, SECONDARY, PRIMARY_GELAP);
    }

    /** Destructive action such as cancel, reject or deactivate. */
    public static void bahaya(JButton tombol) {
        gayaTombol(tombol, DESTRUCTIVE, ON_DESTRUCTIVE, new Color(0xB91C1C), new Color(0x991B1B));
    }

    public static void gayaTabel(JTable tabel) {
        gayaTabel(tabel, SwingConstants.LEFT);
    }

    /** Table with a safe renderer: user supplied names starting with {@code <html>} are shown as plain text. */
    public static void gayaTabel(JTable tabel, int perataanHeader) {
        tabel.setFillsViewportHeight(true);

        tabel.setDefaultRenderer(Object.class, new RendererAman(SwingConstants.LEFT));
        tabel.setDefaultRenderer(Number.class, new RendererAman(SwingConstants.LEFT));

        JTableHeader header = tabel.getTableHeader();
        header.setReorderingAllowed(false);

        TableCellRenderer asli = header.getDefaultRenderer();

        if (asli instanceof JLabel label) {
            label.putClientProperty("html.disable", Boolean.TRUE);
        }

        header.setDefaultRenderer((t, nilai, dipilih, fokus, baris, kolom) -> {
            Component komponen = asli.getTableCellRendererComponent(t, nilai, dipilih, fokus, baris, kolom);

            if (komponen instanceof JLabel label) {
                TableCellRenderer isi = t.getColumnModel().getColumn(kolom).getCellRenderer();
                label.setHorizontalAlignment(
                        isi instanceof DefaultTableCellRenderer sel ? sel.getHorizontalAlignment() : perataanHeader);
            }

            return komponen;
        });
    }

    /** Preferred column widths in pixels; the table scales them to its real width. */
    public static void aturLebar(JTable tabel, int... lebar) {
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
    }

    /** Shows {@link StatusBooking} values as a labelled pill: LUNAS green, cancelled red, waiting states neutral. */
    public static void tampilkanStatus(JTable tabel, int kolom) {
        tabel.getColumnModel().getColumn(kolom).setCellRenderer(new RendererStatus());
    }

    /** Date combo box for today and the next {@code jumlahHari} days, shown as "Kamis, 05 Nov 2026". */
    public static JComboBox<LocalDate> pilihanTanggal(int jumlahHari) {
        JComboBox<LocalDate> pilihan = new JComboBox<>();
        LocalDate hariIni = LocalDate.now(JadwalHarian.ZONA_WAKTU);

        for (int i = 0; i <= jumlahHari; i++) {
            pilihan.addItem(hariIni.plusDays(i));
        }

        pilihan.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> daftar, Object nilai, int indeks,
                    boolean dipilih, boolean fokus) {
                String teks = nilai instanceof LocalDate tanggal ? FormatIndonesia.tanggal(tanggal) : "";

                return super.getListCellRendererComponent(daftar, teks, indeks, dipilih, fokus);
            }
        });

        return pilihan;
    }

    /** Right-aligns a column that shows money so the digits line up; its header follows. */
    public static void rataKanan(JTable tabel, int kolom) {
        tabel.getColumnModel().getColumn(kolom).setCellRenderer(new RendererAman(SwingConstants.RIGHT));
    }

    public static JScrollPane gulir(JTable tabel) {
        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(BorderFactory.createLineBorder(BORDER));
        gulir.getViewport().setBackground(CARD);
        return gulir;
    }

    public static String hex(Color warna) {
        return String.format("#%06X", warna.getRGB() & 0xFFFFFF);
    }

    private static void gayaTombol(JButton tombol, Color latar, Color teks, Color hover, Color ditekan) {
        tombol.setFont(tombol.getFont().deriveFont(Font.BOLD));
        tombol.putClientProperty("FlatLaf.style", "background: " + hex(latar) + "; foreground: " + hex(teks)
                + "; hoverBackground: " + hex(hover) + "; pressedBackground: " + hex(ditekan)
                + "; borderColor: " + hex(latar) + "; hoverBorderColor: " + hex(hover)
                + "; disabledBackground: #E2E8F0; disabledText: #64748B");
    }

    private static Font muatFont(String sumber) {
        try (InputStream masuk = Tema.class.getResourceAsStream(sumber)) {
            return masuk == null ? null : Font.createFont(Font.TRUETYPE_FONT, masuk);
        } catch (java.awt.FontFormatException | IOException e) {
            return null;
        }
    }

    private static class RendererAman extends DefaultTableCellRenderer {

        RendererAman(int perataan) {
            setHorizontalAlignment(perataan);
            putClientProperty("html.disable", Boolean.TRUE);
        }
    }

    private static final class RendererStatus extends RendererAman {

        private static final int PADDING_PIL = 14;

        private Color latarSel = CARD;
        private Color latarPil;

        RendererStatus() {
            super(SwingConstants.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean dipilih, boolean fokus,
                int baris, int kolom) {
            super.getTableCellRendererComponent(tabel, nilai, dipilih, fokus, baris, kolom);

            latarSel = getBackground();
            latarPil = null;

            if (nilai instanceof StatusBooking status) {
                setText(status.getLabel());
                setFont(getFont().deriveFont(Font.BOLD));
                latarPil = switch (status) {
                    case LUNAS -> ACCENT;
                    case DIBATALKAN -> DESTRUCTIVE;
                    case MENUNGGU_KONFIRMASI -> SECONDARY;
                    case MENUNGGU_BAYAR -> MUTED_FOREGROUND;
                };
                setForeground(switch (status) {
                    case LUNAS -> ON_ACCENT;
                    case DIBATALKAN, MENUNGGU_BAYAR -> ON_DESTRUCTIVE;
                    case MENUNGGU_KONFIRMASI -> ON_PRIMARY;
                });
            }

            setOpaque(false);

            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            g.setColor(latarSel);
            g.fillRect(0, 0, getWidth(), getHeight() - 1);
            g.setColor(BORDER);
            g.fillRect(0, getHeight() - 1, getWidth(), 1);

            if (latarPil != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                FontMetrics ukuran = getFontMetrics(getFont());
                int lebar = ukuran.stringWidth(getText()) + 2 * PADDING_PIL;
                int tinggi = ukuran.getHeight() + 6;

                g2.setColor(latarPil);
                g2.fillRoundRect((getWidth() - lebar) / 2, (getHeight() - tinggi) / 2, lebar, tinggi, tinggi, tinggi);
                g2.dispose();
            }

            super.paintComponent(g);
        }
    }
}