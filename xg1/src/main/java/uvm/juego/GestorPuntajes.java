package uvm.juego;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GestorPuntajes {
    public static class RegistroPuntaje {
        public final String nombre;
        public final int puntos;

        public RegistroPuntaje(String nombre, int puntos) {
            this.nombre = nombre;
            this.puntos = puntos;
        }
    }

    public static class DatosGuardado {
        public double jugadorX;
        public double jugadorY;
        public int puntaje;
        public int dinero;
        public int cripto;
    }

    private static final Path RUTA_PUNTAJES = Paths.get(System.getProperty("user.home"), ".xolopitle_puntajes.json");
    private static final Path RUTA_PARTIDA = Paths.get(System.getProperty("user.home"), ".xolopitle_partida.json");

    private final List<RegistroPuntaje> listaPuntajes = new ArrayList<>();

    public GestorPuntajes() {
        cargarPuntajes();
    }

    public List<RegistroPuntaje> getListaPuntajes() {
        return listaPuntajes;
    }

    public void guardarPuntaje(String nombre, int puntos) {
        cargarPuntajes();
        String limpio = (nombre == null || nombre.trim().isEmpty()) ? "AAA" : nombre.trim().toUpperCase();
        if (limpio.length() > 3) limpio = limpio.substring(0, 3);
        limpio = limpio.replace("\"", "").replace("\\", "");

        listaPuntajes.add(new RegistroPuntaje(limpio, puntos));
        listaPuntajes.sort(Comparator.comparingInt((RegistroPuntaje r) -> r.puntos).reversed());
        while (listaPuntajes.size() > 5) {
            listaPuntajes.remove(listaPuntajes.size() - 1);
        }

        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < listaPuntajes.size(); i++) {
            RegistroPuntaje r = listaPuntajes.get(i);
            if (i > 0) sb.append(",");
            sb.append("{\"nombre\":\"").append(r.nombre).append("\",\"puntos\":").append(r.puntos).append("}");
        }
        sb.append("]");

        try {
            Files.writeString(RUTA_PUNTAJES, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("No se pudo guardar puntajes: " + e.getMessage());
        }
    }

    public void cargarPuntajes() {
        listaPuntajes.clear();
        if (!Files.exists(RUTA_PUNTAJES)) return;
        try {
            String json = Files.readString(RUTA_PUNTAJES, StandardCharsets.UTF_8);
            Pattern p = Pattern.compile("\\{\"nombre\":\"([^\"]+)\",\"puntos\":(-?\\d+)\\}");
            Matcher m = p.matcher(json);
            while (m.find()) {
                listaPuntajes.add(new RegistroPuntaje(m.group(1), Integer.parseInt(m.group(2))));
            }
            listaPuntajes.sort(Comparator.comparingInt((RegistroPuntaje r) -> r.puntos).reversed());
        } catch (Exception e) {
            System.err.println("No se pudo leer puntajes: " + e.getMessage());
        }
    }

    public boolean guardarPartida(DatosGuardado datos) {
        String json = String.format(java.util.Locale.US,
                "{\"jugadorX\":%.2f,\"jugadorY\":%.2f,\"puntaje\":%d,\"dinero\":%d,\"cripto\":%d}",
                datos.jugadorX, datos.jugadorY, datos.puntaje, datos.dinero, datos.cripto);
        try {
            Files.writeString(RUTA_PARTIDA, json, StandardCharsets.UTF_8);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public DatosGuardado cargarPartida() {
        if (!Files.exists(RUTA_PARTIDA)) return null;
        try {
            String json = Files.readString(RUTA_PARTIDA, StandardCharsets.UTF_8);
            DatosGuardado d = new DatosGuardado();
            d.jugadorX = extraerDouble(json, "jugadorX", ConfigJuego.JUGADOR_INICIO_X);
            d.jugadorY = extraerDouble(json, "jugadorY", ConfigJuego.JUGADOR_INICIO_Y);
            d.puntaje = (int) extraerDouble(json, "puntaje", 0);
            d.dinero = (int) extraerDouble(json, "dinero", 100);
            d.cripto = (int) extraerDouble(json, "cripto", 100);
            return d;
        } catch (Exception e) {
            return null;
        }
    }

    private double extraerDouble(String json, String campo, double defecto) {
        Matcher m = Pattern.compile("\"" + campo + "\":(-?\\d+(?:\\.\\d+)?)").matcher(json);
        if (m.find()) {
            return Double.parseDouble(m.group(1));
        }
        return defecto;
    }
}
