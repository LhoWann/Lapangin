package com.lapangin.view;

import com.lapangin.model.Admin;
import java.awt.BorderLayout;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;

public class DashboardAdminFrame extends JFrame {

    public DashboardAdminFrame(Admin admin) {
        super("Lapangin - Dashboard Admin");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JTabbedPane tab = new JTabbedPane();

        // F2 - Kelola Lapangan
        tab.addTab("Lapangan",
                new PanelSementara(
                        "Lapangan",
                        "Adhinda Dwi Rahmadilla"
                ));

        // F3 - Booking
        tab.addTab("Semua Booking",
                new SemuaBookingPanel());

        // F4 - Konfirmasi Pembayaran Transfer
        tab.addTab("Konfirmasi Transfer",
                new KonfirmasiTransferPanel());

        // F4 - Pembayaran Tunai
        tab.addTab("Kasir Tunai",
                new KasirTunaiPanel());

        add(new HeaderDashboard(this, admin),
                BorderLayout.NORTH);

        add(tab, BorderLayout.CENTER);

        setSize(960, 640);
        setLocationRelativeTo(null);
    }
}