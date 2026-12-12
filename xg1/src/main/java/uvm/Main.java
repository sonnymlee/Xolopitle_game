package uvm;

import uvm.juego.VentanaJuego;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Evita reescalado fraccional de DPI en Windows para respetar píxeles 1:1 exactos
        System.setProperty("sun.java2d.uiScale", "1.0");
        SwingUtilities.invokeLater(VentanaJuego::new);
    }
}
