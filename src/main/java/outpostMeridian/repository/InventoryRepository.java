package outpostMeridian.repository;

import outpostMeridian.config.DatabaseConnection;
import outpostMeridian.model.Inventory;
import outpostMeridian.model.InventorySlot;
import outpostMeridian.model.items.Equipment;
import outpostMeridian.model.items.Item;

import java.sql.*;

public class InventoryRepository {
    private DatabaseConnection dbConnection;
    private ItemRepository itemRepository;

    public InventoryRepository(DatabaseConnection dbConnection, ItemRepository itemRepository) {
        this.dbConnection = dbConnection;
        this.itemRepository = itemRepository;
    }

    public void saveInventory(Inventory inventory) {
        String updateStatusSql = "UPDATE inventory_status SET credits = ?, unlocked_slots = ?, main_hand_item_id = ?, off_hand_item_id = ? WHERE id = 1";
        String clearSlotsSql = "DELETE FROM inventory_slots";
        String insertSlotSql = "INSERT INTO inventory_slots (slot_index, item_id, quantity) VALUES (?, ?, ?)";

        try (Connection connection = dbConnection.getConnection()) {
            int unlockedCount = 0;
            for (InventorySlot slot : inventory.getSlots()) {
                if (slot.isUnlocked()) {
                    unlockedCount++;
                }
            }

            try (PreparedStatement statusStatement = connection.prepareStatement(updateStatusSql)) {
                statusStatement.setInt(1, inventory.getCredits());
                statusStatement.setInt(2, unlockedCount);

                if (inventory.getMainHand() != null) {
                    statusStatement.setInt(3, inventory.getMainHand().getId());
                } else {
                    statusStatement.setNull(3, Types.INTEGER);
                }

                if (inventory.getOffHand() != null) {
                    statusStatement.setInt(4, inventory.getOffHand().getId());
                } else {
                    statusStatement.setNull(4, Types.INTEGER);
                }
                statusStatement.executeUpdate();
            }

            try (PreparedStatement clearStatement = connection.prepareStatement(clearSlotsSql)) {
                clearStatement.executeUpdate();
            }

            try (PreparedStatement insertStatement = connection.prepareStatement(insertSlotSql)) {
                for (InventorySlot slot : inventory.getSlots()) {
                    if (!slot.isEmpty()) {
                        insertStatement.setInt(1, slot.getSlotIndex());
                        insertStatement.setInt(2, slot.getItem().getId());
                        insertStatement.setInt(3, slot.getQuantity());
                        insertStatement.addBatch();
                    }
                }
                insertStatement.executeBatch();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Kunne ikke gemme inventory i databasen", e);
        }
    }

    public void loadInventory(Inventory inventory) {
        String statusSql = "SELECT * FROM inventory_status WHERE id = 1";
        String slotsSql = "SELECT * FROM inventory_slots";

        try (Connection connection = dbConnection.getConnection()) {
            try (Statement statusStatement = connection.createStatement();
                 ResultSet statusResultSet = statusStatement.executeQuery(statusSql)) {

                if (statusResultSet.next()) {
                    inventory.setCredits(statusResultSet.getInt("credits"));
                    int unlockedSlots = statusResultSet.getInt("unlocked_slots");

                    for (int i = 0; i < inventory.getSlots().size(); i++) {
                        inventory.getSlots().get(i).setUnlocked(i < unlockedSlots);
                    }

                    int mainHandId = statusResultSet.getInt("main_hand_item_id");
                    if (!statusResultSet.wasNull()) {
                        inventory.setMainHand((Equipment) itemRepository.getItemById(mainHandId));
                    }

                    int offHandId = statusResultSet.getInt("off_hand_item_id");
                    if (!statusResultSet.wasNull()) {
                        inventory.setOffHand((Equipment) itemRepository.getItemById(offHandId));
                    }
                }
            }

            try (Statement slotsStatement = connection.createStatement();
                 ResultSet slotResultSet = slotsStatement.executeQuery(slotsSql)) {

                while (slotResultSet.next()) {
                    int slotIndex = slotResultSet.getInt("slot_index");
                    int itemId = slotResultSet.getInt("item_id");
                    int quantity = slotResultSet.getInt("quantity");

                    Item item = itemRepository.getItemById(itemId);
                    if (item != null && slotIndex < inventory.getSlots().size()) {
                        InventorySlot slot = inventory.getSlots().get(slotIndex);
                        slot.setItem(item);
                        slot.setQuantity(quantity);
                    }
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Kunne ikke indlæse inventory fra databasen", e);
        }
    }
}
