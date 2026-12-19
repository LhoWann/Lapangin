package com.lapangin.view;

import com.lapangin.model.Penyewa;
import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;

public class DashboardPenyewaFrame extends JFrame {

    public DashboardPenyewaFrame(Penyewa penyewa) {
        super("Lapangin - Dashboard Penyewa");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Jadwal", new JadwalPanel(penyewa));
        tab.addTab("Riwayat", new RiwayatPanel(penyewa));

        add(new HeaderDashboard(this, penyewa), BorderLayout.NORTH);
        add(tab, BorderLayout.CENTER);
        setSize(1000, 720);
        setMinimumSize(new Dimension(900, 520));
        setLocationRelativeTo(null);
    }
}