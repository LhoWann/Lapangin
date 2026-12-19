package com.lapangin.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.awt.Component;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * PRD 12 and 16: readable colors, body text of at least 12 pt, and no HTML rendering of names typed by users.
 */
class TemaTest {

    private static final String HTML = "<html><b>tebal</b></html>";

    @BeforeAll
    static void pasangTema() {
        Tema.pasang();
    }

    @Test
    void pasanganWarnaTeksMemenuhiKontras45() {
        Color[][] pasangan = {
            {Tema.ON_PRIMARY, Tema.PRIMARY},
            {Tema.ON_PRIMARY, Tema.SECONDARY},
            {Tema.ON_ACCENT, Tema.ACCENT},
            {Tema.ON_DESTRUCTIVE, Tema.DESTRUCTIVE},
            {Tema.ON_DESTRUCTIVE, Tema.MUTED_FOREGROUND},
            {Tema.FOREGROUND, Tema.BACKGROUND},
            {Tema.FOREGROUND, Tema.CARD},
            {Tema.FOREGROUND, Tema.MUTED},
            {Tema.FOREGROUND, Tema.TARIF_MALAM},
            {Tema.MUTED_FOREGROUND, Tema.MUTED},
            {Tema.MUTED_FOREGROUND, Tema.BACKGROUND},
            {Tema.ERROR_TEKS, Tema.BACKGROUND},
            {Tema.ERROR_TEKS, Tema.CARD},
            {Tema.PRIMARY_GELAP, Tema.BACKGROUND},
        };

        for (Color[] p : pasangan) {
            double kontras = kontras(p[0], p[1]);
            assertTrue(kontras >= 4.5, Tema.hex(p[0]) + " di atas " + Tema.hex(p[1]) + " hanya " + kontras);
        }
    }

    @Test
    void judulBesarBerwarnaPrimaryMemenuhiKontras3() {
        assertTrue(kontras(Tema.PRIMARY, Tema.CARD) >= 3.0);
        assertTrue(kontras(Tema.PRIMARY, Tema.BACKGROUND) >= 3.0);
    }

    @Test
    void fontIsiMinimal12DanDipakaiSemuaKomponen() {
        assertTrue(Tema.FONT_ISI >= 12);
        assertEquals(Tema.FONT_ISI, UIManager.getFont("Label.font").getSize());
        assertEquals(Tema.FONT_ISI, UIManager.getFont("Table.font").getSize());
        assertEquals(Tema.FONT_ISI, UIManager.getFont("Button.font").getSize());
    }

    @Test
    void fontJudulBebasNeueTersedia() {
        assertEquals("Bebas Neue", Tema.fontJudul(32f).getFamily());
        assertEquals(32, Tema.fontJudul(32f).getSize());
    }

    @Test
    void selTabelTidakMenampilkanHtmlDariNamaPenyewa() {
        JTable tabel = new JTable(new Object[][] {{HTML, 1}}, new Object[] {"Penyewa", "ID"});
        Tema.gayaTabel(tabel);

        Component sel = tabel.prepareRenderer(tabel.getCellRenderer(0, 0), 0, 0);

        assertEquals(HTML, ((JLabel) sel).getText());
        assertNull(((JComponent) sel).getClientProperty("html"));
    }

    @Test
    void selKolomUangTidakMenampilkanHtml() {
        JTable tabel = new JTable(new Object[][] {{HTML}}, new Object[] {"Total"});
        Tema.gayaTabel(tabel);
        Tema.rataKanan(tabel, 0);

        Component sel = tabel.prepareRenderer(tabel.getCellRenderer(0, 0), 0, 0);

        assertEquals(SwingConstants.RIGHT, ((JLabel) sel).getHorizontalAlignment());
        assertNull(((JComponent) sel).getClientProperty("html"));
    }

    @Test
    void judulKolomTidakMenampilkanHtml() {
        JTable tabel = new JTable(new Object[][] {{"a"}}, new Object[] {HTML});
        Tema.gayaTabel(tabel);

        Component judul = tabel.getTableHeader().getDefaultRenderer()
                .getTableCellRendererComponent(tabel, HTML, false, false, -1, 0);

        assertNotNull(judul);
        assertNull(((JComponent) judul).getClientProperty("html"));
    }

    @Test
    void judulKolomUangMengikutiPerataanKanan() {
        JTable tabel = new JTable(new Object[][] {{"a", "Rp1"}}, new Object[] {"Nama", "Total"});
        Tema.gayaTabel(tabel);
        Tema.rataKanan(tabel, 1);

        JLabel nama = (JLabel) tabel.getTableHeader().getDefaultRenderer()
                .getTableCellRendererComponent(tabel, "Nama", false, false, -1, 0);
        assertEquals(SwingConstants.LEFT, nama.getHorizontalAlignment());

        JLabel total = (JLabel) tabel.getTableHeader().getDefaultRenderer()
                .getTableCellRendererComponent(tabel, "Total", false, false, -1, 1);
        assertEquals(SwingConstants.RIGHT, total.getHorizontalAlignment());
    }

    private static double kontras(Color a, Color b) {
        double terang = Math.max(luminans(a), luminans(b));
        double gelap = Math.min(luminans(a), luminans(b));

        return (terang + 0.05) / (gelap + 0.05);
    }

    private static double luminans(Color warna) {
        return 0.2126 * linear(warna.getRed()) + 0.7152 * linear(warna.getGreen()) + 0.0722 * linear(warna.getBlue());
    }

    private static double linear(int kanal) {
        double c = kanal / 255.0;

        return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }
}