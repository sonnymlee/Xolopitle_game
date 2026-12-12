package uvm.juego;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.List;

public class MapaNivel {
    private static final int TILE = ConfigJuego.TILE_SIZE;

    private int minTx = Integer.MAX_VALUE;
    private int maxTx = Integer.MIN_VALUE;
    private int minTy = Integer.MAX_VALUE;
    private int maxTy = Integer.MIN_VALUE;

    private int anchoTiles;
    private int altoTiles;
    private boolean[][] solido;
    private boolean[][] suelo;
    private final List<int[]> tilesCaminablesCiudad = new ArrayList<>();

    private BufferedImage imagenMapa;

    public MapaNivel() {
        cargarMapa();
    }

    private void cargarMapa() {
        BufferedImage tileset = GestorRecursos.cargarImagen("tiles/hyptosis_tile-art-batch-1.png");
        List<int[]> registros = new ArrayList<>();

        try (InputStream is = MapaNivel.class.getResourceAsStream("/assets/map/mapa_principal.txt")) {
            if (is == null) {
                throw new RuntimeException("No se encontró /assets/map/mapa_principal.txt");
            }
            BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.isEmpty() || linea.startsWith("#")) continue;
                String[] p = linea.split(",");
                int layer = Integer.parseInt(p[0]);
                int tx = Integer.parseInt(p[1]);
                int ty = Integer.parseInt(p[2]);
                int ax = Integer.parseInt(p[3]);
                int ay = Integer.parseInt(p[4]);
                int s = Integer.parseInt(p[5]);
                registros.add(new int[]{layer, tx, ty, ax, ay, s});
                if (tx < minTx) minTx = tx;
                if (tx > maxTx) maxTx = tx;
                if (ty < minTy) minTy = ty;
                if (ty > maxTy) maxTy = ty;
            }
        } catch (Exception e) {
            throw new RuntimeException("Error cargando mapa: " + e.getMessage(), e);
        }

        anchoTiles = (maxTx - minTx) + 1;
        altoTiles = (maxTy - minTy) + 1;
        solido = new boolean[anchoTiles][altoTiles];
        suelo = new boolean[anchoTiles][altoTiles];

        imagenMapa = new BufferedImage(anchoTiles * TILE, altoTiles * TILE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = imagenMapa.createGraphics();
        g.setColor(new Color(14, 18, 26));
        g.fillRect(0, 0, imagenMapa.getWidth(), imagenMapa.getHeight());

        // Capa 0 primero (suelo), luego Capa 1 (edificios/bordes)
        for (int pass = 0; pass <= 1; pass++) {
            for (int[] r : registros) {
                if (r[0] != pass) continue;
                int tx = r[1];
                int ty = r[2];
                int ax = r[3];
                int ay = r[4];
                int isSolid = r[5];

                int gx = tx - minTx;
                int gy = ty - minTy;
                if (pass == 0) suelo[gx][gy] = true;
                if (isSolid == 1) solido[gx][gy] = true;

                if (tileset != null) {
                    int sx = ax * TILE;
                    int sy = ay * TILE;
                    if (sx + TILE <= tileset.getWidth() && sy + TILE <= tileset.getHeight()) {
                        g.drawImage(tileset,
                                gx * TILE, gy * TILE, (gx + 1) * TILE, (gy + 1) * TILE,
                                sx, sy, sx + TILE, sy + TILE,
                                null);
                    }
                }
            }
        }
        g.dispose();

        // Guardar tiles caminables dentro del área navegable principal de la ciudad (x: 300..1455, y: -740..-32)
        for (int gx = 0; gx < anchoTiles; gx++) {
            for (int gy = 0; gy < altoTiles; gy++) {
                if (suelo[gx][gy] && !solido[gx][gy]) {
                    int wx = (gx + minTx) * TILE + TILE / 2;
                    int wy = (gy + minTy) * TILE + TILE / 2;
                    if (wx >= 304 && wx <= 1452 && wy >= -740 && wy <= -32) {
                        tilesCaminablesCiudad.add(new int[]{gx, gy});
                    }
                }
            }
        }
    }

    public void dibujar(Graphics2D g) {
        if (imagenMapa != null) {
            g.drawImage(imagenMapa, minTx * TILE, minTy * TILE, null);
        }
    }

    public boolean esTileSolido(int tx, int ty) {
        int gx = tx - minTx;
        int gy = ty - minTy;
        if (gx < 0 || gy < 0 || gx >= anchoTiles || gy >= altoTiles) {
            return true;
        }
        return solido[gx][gy];
    }

    public boolean colisionaCirculo(double cx, double cy, double radio) {
        int minX = (int) Math.floor((cx - radio) / TILE);
        int maxX = (int) Math.floor((cx + radio) / TILE);
        int minY = (int) Math.floor((cy - radio) / TILE);
        int maxY = (int) Math.floor((cy + radio) / TILE);
        for (int tx = minX; tx <= maxX; tx++) {
            for (int ty = minY; ty <= maxY; ty++) {
                if (esTileSolido(tx, ty)) {
                    double rectMinX = tx * TILE;
                    double rectMaxX = rectMinX + TILE;
                    double rectMinY = ty * TILE;
                    double rectMaxY = rectMinY + TILE;
                    double closestX = Math.max(rectMinX, Math.min(cx, rectMaxX));
                    double closestY = Math.max(rectMinY, Math.min(cy, rectMaxY));
                    double dx = cx - closestX;
                    double dy = cy - closestY;
                    if (dx * dx + dy * dy < radio * radio) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public double[] obtenerPuntoCaminableCercano(double wx, double wy) {
        double mejorDistSq = Double.MAX_VALUE;
        double mejorX = ConfigJuego.OBJETIVO_INICIO_X;
        double mejorY = ConfigJuego.OBJETIVO_INICIO_Y;
        for (int[] t : tilesCaminablesCiudad) {
            double cx = (t[0] + minTx) * TILE + TILE * 0.5;
            double cy = (t[1] + minTy) * TILE + TILE * 0.5;
            double dx = cx - wx;
            double dy = cy - wy;
            double dSq = dx * dx + dy * dy;
            if (dSq < mejorDistSq) {
                mejorDistSq = dSq;
                mejorX = cx;
                mejorY = cy;
            }
        }
        return new double[]{mejorX, mejorY};
    }

    /**
     * A* ligero sobre la cuadrícula de tiles para que los enemigos rodeen edificios sin atorarse.
     */
    public double[] calcularSiguientePaso(double origenX, double origenY, double destinoX, double destinoY) {
        int sx = (int) Math.floor(origenX / TILE) - minTx;
        int sy = (int) Math.floor(origenY / TILE) - minTy;
        int gx = (int) Math.floor(destinoX / TILE) - minTx;
        int gy = (int) Math.floor(destinoY / TILE) - minTy;

        if (!enRango(sx, sy) || !enRango(gx, gy) || (sx == gx && sy == gy)) {
            return new double[]{destinoX, destinoY};
        }

        int total = anchoTiles * altoTiles;
        int[] gScore = new int[total];
        Arrays.fill(gScore, Integer.MAX_VALUE);
        int[] cameFrom = new int[total];
        Arrays.fill(cameFrom, -1);
        boolean[] cerrado = new boolean[total];

        int startIdx = sy * anchoTiles + sx;
        int goalIdx = gy * anchoTiles + gx;
        gScore[startIdx] = 0;

        PriorityQueue<int[]> abierta = new PriorityQueue<>(Comparator.comparingInt(a -> a[1]));
        abierta.add(new int[]{startIdx, heuristica(sx, sy, gx, gy)});

        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
        int pasosMax = 450;
        int explorados = 0;
        boolean encontrado = false;

        while (!abierta.isEmpty() && explorados++ < pasosMax) {
            int cur = abierta.poll()[0];
            if (cur == goalIdx) {
                encontrado = true;
                break;
            }
            if (cerrado[cur]) continue;
            cerrado[cur] = true;

            int cx = cur % anchoTiles;
            int cy = cur / anchoTiles;

            for (int[] d : dirs) {
                int nx = cx + d[0];
                int ny = cy + d[1];
                if (!enRango(nx, ny) || solido[nx][ny]) continue;
                // Evitar cortar esquinas en diagonal
                if (d[0] != 0 && d[1] != 0) {
                    if (solido[cx + d[0]][cy] || solido[cx][cy + d[1]]) continue;
                }
                int nIdx = ny * anchoTiles + nx;
                if (cerrado[nIdx]) continue;
                int costo = (d[0] != 0 && d[1] != 0) ? 14 : 10;
                int tent = gScore[cur] + costo;
                if (tent < gScore[nIdx]) {
                    cameFrom[nIdx] = cur;
                    gScore[nIdx] = tent;
                    abierta.add(new int[]{nIdx, tent + heuristica(nx, ny, gx, gy)});
                }
            }
        }

        if (!encontrado) {
            return new double[]{destinoX, destinoY};
        }

        int paso = goalIdx;
        while (cameFrom[paso] != -1 && cameFrom[paso] != startIdx) {
            paso = cameFrom[paso];
        }
        int px = paso % anchoTiles;
        int py = paso / anchoTiles;
        return new double[]{(px + minTx) * TILE + TILE * 0.5, (py + minTy) * TILE + TILE * 0.5};
    }

    private boolean enRango(int gx, int gy) {
        return gx >= 0 && gy >= 0 && gx < anchoTiles && gy < altoTiles;
    }

    private int heuristica(int x1, int y1, int x2, int y2) {
        return (Math.abs(x1 - x2) + Math.abs(y1 - y2)) * 10;
    }
}
