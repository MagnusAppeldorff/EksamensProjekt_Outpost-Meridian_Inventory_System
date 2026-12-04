package outpostMeridian.model;

import outpostMeridian.model.items.Item;

public class InventorySlot {
    private int slotIndex;
    private Item item;
    private int quantity;
    private boolean isUnlocked;

    public InventorySlot(int slotIndex, Item item, int quantity, boolean isUnlocked) {
        this.slotIndex = slotIndex;
        this.item = item;
        this.quantity = quantity;
        this.isUnlocked = isUnlocked;
    }

    public boolean isEmpty() {
        return item == null || quantity <= 0;
    }

    public boolean isUnlocked() {
        return isUnlocked;
    }

    public void setUnlocked(boolean unlocked) {
        isUnlocked = unlocked;
    }

    public void clear() {
        this.item = null;
        this.quantity = 0;
    }

    public int getSlotIndex() {
        return slotIndex;
    }

    public void setSlotIndex(int slotIndex) {
        this.slotIndex = slotIndex;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
