package com.xolopitle.inventory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Port of inventory/inventory.gd (Inv) and inventory/PlayerInv.tres.
 */
public class Inventory {
    public static final int DEFAULT_SLOT_COUNT = 12;

    private final List<InvSlot> slots;
    private final List<Runnable> updateListeners = new ArrayList<>();

    public Inventory(int slotCount) {
        this.slots = new ArrayList<>(slotCount);
        for (int i = 0; i < slotCount; i++) {
            this.slots.add(new InvSlot());
        }
    }

    /**
     * Creates the shared player inventory matching inventory/PlayerInv.tres.
     */
    public static Inventory createDefaultPlayerInventory() {
        Inventory inv = new Inventory(DEFAULT_SLOT_COUNT);
        inv.slots.get(0).setItem(ItemRegistry.get("res://inventory/Items/item10.tres"));
        inv.slots.get(0).setAmount(5);

        inv.slots.get(1).setItem(ItemRegistry.get("res://inventory/Items/item73.tres"));
        inv.slots.get(1).setAmount(4);

        inv.slots.get(2).setItem(ItemRegistry.get("res://inventory/Items/item147.tres"));
        inv.slots.get(2).setAmount(2);
        return inv;
    }

    public List<InvSlot> getSlots() {
        return Collections.unmodifiableList(slots);
    }

    public void insert(InvItem item) {
        if (item == null) {
            return;
        }
        for (InvSlot slot : slots) {
            if (item.equals(slot.getItem())) {
                slot.setAmount(slot.getAmount() + 1);
                emitUpdate();
                return;
            }
        }
        for (InvSlot slot : slots) {
            if (slot.getItem() == null) {
                slot.setItem(item);
                slot.setAmount(1);
                emitUpdate();
                return;
            }
        }
        emitUpdate();
    }

    public void addUpdateListener(Runnable listener) {
        if (listener != null) {
            updateListeners.add(listener);
        }
    }

    public void emitUpdate() {
        for (Runnable listener : updateListeners) {
            listener.run();
        }
    }
}
