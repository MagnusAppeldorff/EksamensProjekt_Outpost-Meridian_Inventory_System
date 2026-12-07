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
        // Indlæser automatisk gemte data fra databasen ved opstart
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
        // Sætter prisen til 50 credits pr. ekstra slot
        return inventoryService.upgradeInventory(inventory, extraSlots, 50);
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
        String mainHandName = (inventory.getMainHand() != null) ? inventory.getMainHand().getName() : "Tom";
        String offHandName = (inventory.getOffHand() != null) ? inventory.getOffHand().getName() : "Tom";

        return String.format(
                "Credits: %d | Vægt: %.2f / %.2f kg | Oplåste pladser: %d / %d | Main Hand: %s | Off-Hand: %s",
                inventory.getCredits(), currentWeight, inventory.getMAX_WEIGHT(),
                unlockedSlots, inventory.getMAX_SLOTS(), mainHandName, offHandName
        );
    }
}