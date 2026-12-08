package outpostMeridian.facade;

import outpostMeridian.model.Inventory;
import outpostMeridian.model.InventorySlot;
import outpostMeridian.model.items.Category;
import outpostMeridian.model.items.Item;
import outpostMeridian.service.InventoryService;

import java.util.List;

public class GameFacade {
    private Inventory inventory;
    private InventoryService inventoryService;

    public GameFacade(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
        this.inventory = new Inventory();
        this.inventoryService.loadInventory(this.inventory);
    }

    public List<InventorySlot> getInventorySlots() {
        return inventory.getSlots();
    }

    public List<Item> getAllDatabaseItems() {
        return inventoryService.getAvailableItems();
    }

    public boolean addItem(int itemId, int amount) {
        return inventoryService.addItem(inventory, itemId, amount);
    }

    public boolean removeItem(int slotIndex, int amount) {
        return inventoryService.removeItem(inventory, slotIndex, amount);
    }

    public boolean sellItem(int slotIndex, int amount) {
        return inventoryService.sellItem(inventory, slotIndex, amount);
    }

    public List<InventorySlot> searchItemsByName(String keyword) {
        return inventoryService.searchByName(inventory, keyword);
    }

    public List<InventorySlot> searchItemsByCategory(Category category) {
        return inventoryService.searchByCategory(inventory, category);
    }

    public void sortInventory(String criteria) {
        switch (criteria.toLowerCase()) {
            case "navn":
                inventoryService.sortByName(inventory);
                break;
            case "vægt":
                inventoryService.sortByWeight(inventory);
                break;
            case "kategori":
                inventoryService.sortByCategory(inventory);
                break;
        }
    }

    public boolean upgradeSlots(int extraSlots) {
        return inventoryService.upgradeInventory(inventory, extraSlots, 100);
    }

    public boolean equipItem(int slotIndex) {
        return inventoryService.equipHandItem(inventory, slotIndex);
    }

    public void unequipHands() {
        inventoryService.unequipHands(inventory);
    }

    public void saveProgress() {
        inventoryService.saveInventory(inventory);
    }

    public String getInventoryStatus() {
        double currentWeight = inventoryService.getCurrentWeight(inventory);
        int unlockedSlots = inventoryService.getUnlockedSlotsCount(inventory);

        String mainHandName = "Tom";
        if (inventory.getMainHand() != null) {
            mainHandName = inventory.getMainHand().getName();
        }

        String offHandName = "Tom";
        if (inventory.getOffHand() != null) {
            offHandName = inventory.getOffHand().getName();
        }

        return "Credits: " + inventory.getCredits()
                + " | Vægt: " + currentWeight + " / " + inventory.getMAX_WEIGHT() + " kg"
                + " | Oplåste pladser: " + unlockedSlots + " / " + inventory.getMAX_SLOTS()
                + " | Main Hand: " + mainHandName
                + " | Off-Hand: " + offHandName;
    }
}