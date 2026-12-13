package outpostMeridian.service;

import outpostMeridian.model.items.Category;
import outpostMeridian.model.items.Equipment;
import outpostMeridian.model.Inventory;
import outpostMeridian.model.InventorySlot;
import outpostMeridian.model.items.HandType;
import outpostMeridian.model.items.Item;
import outpostMeridian.repository.InventoryRepository;
import outpostMeridian.repository.ItemRepository;

import java.util.ArrayList;
import java.util.List;

public class InventoryService {
    private ItemRepository itemRepository;
    private InventoryRepository inventoryRepository;
    private List<Item> availableItems;

    public InventoryService(ItemRepository itemRepository, InventoryRepository inventoryRepository) {
        this.itemRepository = itemRepository;
        this.inventoryRepository = inventoryRepository;
        this.availableItems = itemRepository.getAllItems();
    }

    public List<Item> getAvailableItems() {
        return availableItems;
    }

    private Item findItemById(int itemId) {
        for (Item item : availableItems) {
            if (item.getId() == itemId) {
                return item;
            }
        }
        return null;
    }

    public boolean addItem(Inventory inventory, int itemId, int amount) {
        Item item = findItemById(itemId);
        if (item == null || amount <= 0) {
            return false;
        }

        double addedWeight = item.getWeight() * amount;
        if (getCurrentWeight(inventory) + addedWeight > inventory.getMAX_WEIGHT()) {
            return false;
        }

        int remaining = amount;

        if (item.isStackable()) {
            for (InventorySlot slot : inventory.getSlots()) {
                if (slot.isUnlocked() && !slot.isEmpty() && slot.getItem().getId() == item.getId()) {
                    int spaceLeft = item.getMaxStack() - slot.getQuantity();
                    if (spaceLeft > 0) {
                        int toAdd = Math.min(remaining, spaceLeft);
                        slot.setQuantity(slot.getQuantity() + toAdd);
                        remaining -= toAdd;
                        if (remaining == 0) {
                            return true;
                        }
                    }
                }
            }
        }

        for (InventorySlot slot : inventory.getSlots()) {
            if (slot.isUnlocked() && slot.isEmpty()) {
                int toAdd = Math.min(remaining, item.getMaxStack());
                slot.setItem(item);
                slot.setQuantity(toAdd);
                remaining -= toAdd;
                if (remaining == 0) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean removeItem(Inventory inventory, int slotIndex, int amount) {
        if (slotIndex < 0 || slotIndex >= inventory.getSlots().size() || amount <= 0) {
            return false;
        }

        InventorySlot slot = inventory.getSlots().get(slotIndex);
        if (slot.isEmpty() || slot.getQuantity() < amount) {
            return false;
        }

        int newQuantity = slot.getQuantity() - amount;
        if (newQuantity == 0) {
            Item removeItem = slot.getItem();
            slot.clear();

            if (inventory.getMainHand() != null && inventory.getMainHand().equals(removeItem)) {
                inventory.setMainHand(null);
            }
            if (inventory.getOffHand() != null && inventory.getOffHand().equals(removeItem)) {
                inventory.setOffHand(null);
            }

        } else {
            slot.setQuantity(newQuantity);
        }
        return true;
    }

    public boolean sellItem(Inventory inventory, int slotIndex, int amount) {
        if (slotIndex < 0 || slotIndex >= inventory.getSlots().size() || amount <= 0) {
            return false;
        }

        InventorySlot slot = inventory.getSlots().get(slotIndex);
        if (slot.isEmpty() || slot.getQuantity() < amount) {
            return false;
        }

        int totalValue = slot.getItem().getValue() * amount;
        boolean removed = removeItem(inventory, slotIndex, amount);

        if (removed) {
            inventory.addCredits(totalValue);
            return true;
        }
        return false;
    }

    public double getCurrentWeight(Inventory inventory) {
        double totalWeight = 0.0;
        for (InventorySlot slot : inventory.getSlots()) {
            if (!slot.isEmpty()) {
                totalWeight += slot.getItem().getWeight() * slot.getQuantity();
            }
        }
        return (double) Math.round(totalWeight * 100) / 100;
    }

    public int getUnlockedSlotsCount(Inventory inventory) {
        int count = 0;
        for (InventorySlot slot : inventory.getSlots()) {
            if (slot.isUnlocked()) {
                count++;
            }
        }
        return count;
    }

    public boolean upgradeInventory(Inventory inventory, int extraSlots, int pricePerSlot) {
        int currentUnlocked = getUnlockedSlotsCount(inventory);

        if (extraSlots <= 0 || currentUnlocked + extraSlots > inventory.getMAX_SLOTS()) {
            return false;
        }

        int totalCost = extraSlots * pricePerSlot;
        if (!inventory.spendCredits(totalCost)) {
            return false;
        }

        int unlockedSoFar = 0;
        for (InventorySlot slot : inventory.getSlots()) {
            if (!slot.isUnlocked()) {
                slot.setUnlocked(true);
                unlockedSoFar++;
                if (unlockedSoFar == extraSlots) {
                    break;
                }
            }
        }
        return true;
    }

    public List<InventorySlot> searchByName(Inventory inventory, String query) {
        List<InventorySlot> results = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) {
            return results;
        }

        String lowerQuery = query.toLowerCase();
        for (InventorySlot slot : inventory.getSlots()) {
            if (slot.isUnlocked() && !slot.isEmpty()) {
                if (slot.getItem().getName().toLowerCase().contains(lowerQuery)) {
                    results.add(slot);
                }
            }
        }
        return results;
    }

    public List<InventorySlot> searchByCategory(Inventory inventory, Category category) {
        List<InventorySlot> results = new ArrayList<>();
        if (category == null) {
            return results;
        }

        for (InventorySlot slot : inventory.getSlots()) {
            if (slot.isUnlocked() && !slot.isEmpty()) {
                if (slot.getItem().getCategory() == category) {
                    results.add(slot);
                }
            }
        }
        return results;
    }

    public void sortByName(Inventory inventory) {
        List<InventorySlot> slots = inventory.getSlots();

        for (int i = 0; i < slots.size() - 1; i++) {
            for (int j = 0; j < slots.size() - 1 - i; j++) {
                InventorySlot current = slots.get(j);
                InventorySlot next = slots.get(j + 1);

                if (!current.isUnlocked() && next.isUnlocked()) {
                    slots.set(j, next);
                    slots.set(j + 1, current);
                    continue;
                }
                if (!current.isUnlocked() || !next.isUnlocked()) {
                    continue;
                }

                if (current.isEmpty() && !next.isEmpty()) {
                    slots.set(j, next);
                    slots.set(j + 1, current);
                    continue;
                }
                if (current.isEmpty() || next.isEmpty()) {
                    continue;
                }

                if (current.getItem().getName().compareToIgnoreCase(next.getItem().getDisplayedDetails()) > 0) {
                    slots.set(j, next);
                    slots.set(j + 1, current);
                }
            }
        }
        reindexSlots(inventory);
    }

    public void sortByWeight(Inventory inventory) {
        List<InventorySlot> slots = inventory.getSlots();

        for (int i = 0; i < slots.size() - 1; i++) {
            for (int j = 0; j < slots.size() - 1 - i; j++) {
                InventorySlot current = slots.get(j);
                InventorySlot next = slots.get(j + 1);

                if (!current.isUnlocked() && next.isUnlocked()) {
                    slots.set(j, next);
                    slots.set(j + 1, current);
                    continue;
                }
                if (!current.isUnlocked() || !next.isUnlocked()) {
                    continue;
                }

                if (current.isEmpty() && !next.isEmpty()) {
                    slots.set(j, next);
                    slots.set(j + 1, current);
                    continue;
                }
                if (current.isEmpty() || next.isEmpty()) {
                    continue;
                }

                double currentWeight = current.getItem().getWeight() * current.getQuantity();
                double nextWeight = next.getItem().getWeight() * next.getQuantity();

                if (currentWeight > nextWeight) {
                    slots.set(j, next);
                    slots.set(j + 1, current);
                }
            }
        }
        reindexSlots(inventory);
    }

    public void sortByCategory(Inventory inventory) {
        List<InventorySlot> slots = inventory.getSlots();

        for (int i = 0; i < slots.size() - 1; i++) {
            for (int j = 0; j < slots.size() - 1 - i; j++) {
                InventorySlot current = slots.get(j);
                InventorySlot next = slots.get(j + 1);

                if (!current.isUnlocked() && next.isUnlocked()) {
                    slots.set(j, next);
                    slots.set(j + 1, current);
                    continue;
                }
                if (!current.isUnlocked() || !next.isUnlocked()) {
                    continue;
                }

                if (current.isEmpty() && !next.isEmpty()) {
                    slots.set(j, next);
                    slots.set(j + 1, current);
                    continue;
                }
                if (current.isEmpty() || next.isEmpty()) {
                    continue;
                }

                if (current.getItem().getCategory().compareTo(next.getItem().getCategory()) > 0) {
                    slots.set(j, next);
                    slots.set(j + 1, current);
                }
            }
        }
        reindexSlots(inventory);
    }

    private void reindexSlots(Inventory inventory) {
        for (int i = 0; i < inventory.getSlots().size(); i++) {
            inventory.getSlots().get(i).setSlotIndex(i);
        }
    }

    public boolean equipHandItem(Inventory inventory, int slotIndex) {
        if (slotIndex < 0 || slotIndex >= inventory.getSlots().size()) {
            return false;
        }

        InventorySlot slot = inventory.getSlots().get(slotIndex);
        if (slot.isEmpty() || !(slot.getItem() instanceof Equipment)) {
            return false;
        }

        Equipment equipment = (Equipment) slot.getItem();
        if (equipment.getHandType() == HandType.NONE) {
            return false;
        }

        switch (equipment.getHandType()) {
            case TWO_HANDED:
                inventory.setMainHand(equipment);
                inventory.setOffHand(equipment);
                return true;
            case MAIN_HAND:
                if (inventory.getOffHand() !=null && inventory.getOffHand().getHandType() == HandType.TWO_HANDED) {
                    inventory.setOffHand(null);
                }
                inventory.setMainHand(equipment);
                return true;
            case OFF_HAND:
                if (inventory.getMainHand() != null && inventory.getMainHand().getHandType() == HandType.TWO_HANDED) {
                    inventory.setMainHand(null);
                }
                inventory.setOffHand(equipment);
                return true;
            default:
                return false;
        }
    }

    public void unequipHands(Inventory inventory) {
        inventory.setMainHand(null);
        inventory.setOffHand(null);
    }

    public void saveInventory(Inventory inventory) {
        inventoryRepository.saveInventory(inventory);
    }

    public void loadInventory(Inventory inventory) {
        inventoryRepository.loadInventory(inventory);
    }
}
