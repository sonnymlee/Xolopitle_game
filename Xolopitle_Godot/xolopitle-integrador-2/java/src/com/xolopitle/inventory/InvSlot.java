package com.xolopitle.inventory;

/**
 * Port of inv_slot.gd (InvSlot).
 */
public class InvSlot {
    private InvItem item;
    private int amount;

    public InvSlot() {
        this(null, 0);
    }

    public InvSlot(InvItem item, int amount) {
        this.item = item;
        this.amount = amount;
    }

    public InvItem getItem() {
        return item;
    }

    public void setItem(InvItem item) {
        this.item = item;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public void clear() {
        this.item = null;
        this.amount = 0;
    }
}
