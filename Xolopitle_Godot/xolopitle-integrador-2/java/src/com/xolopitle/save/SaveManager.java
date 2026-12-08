package com.xolopitle.save;

import com.xolopitle.core.AssetManager;
import com.xolopitle.core.GlobalEnums;
import com.xolopitle.core.SimpleJson;
import com.xolopitle.inventory.InvItem;
import com.xolopitle.inventory.InvSlot;
import com.xolopitle.inventory.Inventory;
import com.xolopitle.inventory.ItemRegistry;
import com.xolopitle.world.Player;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Port of scenes/guardado.gd and save/load methods in scenes/partida.gd.
 */
public final class SaveManager {
    private SaveManager() {}

    public static Path getSaveFilePath() {
        return AssetManager.get().getJavaRoot().resolve("saves").resolve("partida.json");
    }

    /**
     * Port of Guardado.guardar() (G key) and Partida.guardar_partida() (F5 key).
     */
    public static String save(Inventory inv, Player player, GlobalEnums.Estado estado, boolean includeGameState) {
        List<Object> listaInv = new ArrayList<>();
        for (InvSlot slot : inv.getSlots()) {
            if (slot.getItem() == null) {
                listaInv.add(null);
            } else {
                System.out.println("Guardando item: " + slot.getItem().getResourcePath());
                Map<String, Object> entry = new LinkedHashMap<>();
                entry.put("ruta", slot.getItem().getResourcePath());
                entry.put("cantidad", slot.getAmount());
                listaInv.add(entry);
            }
        }

        Map<String, Object> datos = new LinkedHashMap<>();
        if (includeGameState && estado != null) {
            datos.put("estado", estado.ordinal());
        }
        datos.put("inventario", listaInv);
        if (includeGameState && player != null) {
            datos.put("jugador_x", player.getX());
            datos.put("jugador_y", player.getY());
        }

        Path path = getSaveFilePath();
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, SimpleJson.stringify(datos), StandardCharsets.UTF_8);
            System.out.println("Partida guardada en: " + path);
            return "Partida guardada";
        } catch (IOException e) {
            System.err.println("No se pudo abrir el archivo para guardar: " + e.getMessage());
            return "Error al guardar partida";
        }
    }

    /**
     * Port of Guardado.cargar() (C key) and Partida.cargar_partida() (F9 key).
     */
    @SuppressWarnings("unchecked")
    public static GlobalEnums.Estado load(Inventory inv, Player player, GlobalEnums.Estado currentEstado, boolean includeGameState) {
        Path path = getSaveFilePath();
        if (!Files.exists(path)) {
            System.out.println("No hay partida guardada");
            return currentEstado;
        }
        try {
            String raw = Files.readString(path, StandardCharsets.UTF_8);
            Map<String, Object> datos = SimpleJson.parseObject(raw);

            GlobalEnums.Estado loadedEstado = currentEstado;
            if (includeGameState && datos.containsKey("estado")) {
                int ord = ((Number) datos.get("estado")).intValue();
                GlobalEnums.Estado[] values = GlobalEnums.Estado.values();
                if (ord >= 0 && ord < values.length) {
                    loadedEstado = values[ord];
                }
            }

            if (includeGameState && player != null && datos.containsKey("jugador_x") && datos.containsKey("jugador_y")) {
                double x = ((Number) datos.get("jugador_x")).doubleValue();
                double y = ((Number) datos.get("jugador_y")).doubleValue();
                player.setPosition(x, y);
            }

            Object invObj = datos.get("inventario");
            if (invObj instanceof List<?> listaInv) {
                List<InvSlot> slots = inv.getSlots();
                for (int i = 0; i < slots.size(); i++) {
                    InvSlot slot = slots.get(i);
                    if (i < listaInv.size() && listaInv.get(i) instanceof Map<?, ?> entry) {
                        String ruta = String.valueOf(entry.get("ruta"));
                        int cantidad = ((Number) entry.get("cantidad")).intValue();
                        InvItem item = ItemRegistry.get(ruta);
                        slot.setItem(item);
                        slot.setAmount(item != null ? cantidad : 0);
                    } else {
                        slot.clear();
                    }
                }
            }
            inv.emitUpdate();
            System.out.println("Partida cargada");
            return loadedEstado;
        } catch (Exception e) {
            System.err.println("Archivo de guardado invalido: " + e.getMessage());
            return currentEstado;
        }
    }
}
