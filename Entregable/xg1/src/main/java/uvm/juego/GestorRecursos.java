package uvm.juego;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class GestorRecursos {
    private static final Map<String, BufferedImage> cacheImagenes = new HashMap<>();

    public static BufferedImage cargarImagen(String rutaRelativa) {
        if (cacheImagenes.containsKey(rutaRelativa)) {
            return cacheImagenes.get(rutaRelativa);
        }
        String ruta = rutaRelativa.startsWith("/") ? rutaRelativa : "/assets/" + rutaRelativa;
        try (InputStream is = GestorRecursos.class.getResourceAsStream(ruta)) {
            if (is == null) {
                System.err.println("Recurso no encontrado: " + ruta);
                return null;
            }
            BufferedImage img = ImageIO.read(is);
            cacheImagenes.put(rutaRelativa, img);
            return img;
        } catch (IOException e) {
            System.err.println("Error al cargar imagen " + ruta + ": " + e.getMessage());
            return null;
        }
    }

    public static BufferedImage[] cortarSpritesheet(BufferedImage sheet, int cols, int rows) {
        if (sheet == null) return new BufferedImage[0];
        int fw = sheet.getWidth() / cols;
        int fh = sheet.getHeight() / rows;
        BufferedImage[] frames = new BufferedImage[cols * rows];
        int idx = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                frames[idx++] = sheet.getSubimage(c * fw, r * fh, fw, fh);
            }
        }
        return frames;
    }
}
