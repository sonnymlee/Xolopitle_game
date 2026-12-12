package uvm.juego;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class VentanaJuego extends JFrame {
    private boolean pantallaCompleta = false;
    private Rectangle limitesPrevios;

    public VentanaJuego() {
        super(ConfigJuego.TITULO);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        PantallaJuego panel = new PantallaJuego(this);
        setContentPane(panel);
        pack();
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                GestorAudio.get().cerrar();
            }
        });

        setVisible(true);
        panel.requestFocusInWindow();
    }

    public void alternarPantallaCompleta() {
        GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        if (!pantallaCompleta) {
            limitesPrevios = getBounds();
            dispose();
            setUndecorated(true);
            if (gd.isFullScreenSupported()) {
                gd.setFullScreenWindow(this);
            } else {
                setExtendedState(JFrame.MAXIMIZED_BOTH);
                setVisible(true);
            }
            pantallaCompleta = true;
        } else {
            if (gd.getFullScreenWindow() == this) {
                gd.setFullScreenWindow(null);
            }
            dispose();
            setUndecorated(false);
            setVisible(true);
            if (limitesPrevios != null) {
                setBounds(limitesPrevios);
            } else {
                pack();
                setLocationRelativeTo(null);
            }
            pantallaCompleta = false;
        }
        getContentPane().requestFocusInWindow();
    }
}
