package com.lapangin;

import com.lapangin.view.LoginFrame;
import com.lapangin.view.Tema;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        Tema.pasang();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}