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

        try (Connection conn = dbConnection.getConnection()) {
            // 1. Tæl hvor mange slots der er låst op
            int unlockedCount = 0;
            for (InventorySlot slot : inventory.getSlots()) {
                if (slot.isUnlocked()) {
                    unlockedCount++;
                }
            }

            // 2. Gem credits, unlocked_slots og håndudstyr i inventory_status
            try (PreparedStatement statusStmt = conn.prepareStatement(updateStatusSql)) {
                statusStmt.setInt(1, inventory.getCredits());
                statusStmt.setInt(2, unlockedCount);

                if (inventory.getMainHand() != null) {
                    statusStmt.setInt(3, inventory.getMainHand().getId());
                } else {
                    statusStmt.setNull(3, Types.INTEGER);
                }

                if (inventory.getOffHand() != null) {
                    statusStmt.setInt(4, inventory.getOffHand().getId());
                } else {
                    statusStmt.setNull(4, Types.INTEGER);
                }
                statusStmt.executeUpdate();
            }

            // 3. Ryd gamle slots og indsæt de nuværende items
            try (PreparedStatement clearStmt = conn.prepareStatement(clearSlotsSql)) {
                clearStmt.executeUpdate();
            }

            try (PreparedStatement insertStmt = conn.prepareStatement(insertSlotSql)) {
                for (InventorySlot slot : inventory.getSlots()) {
                    if (!slot.isEmpty()) {
                        insertStmt.setInt(1, slot.getSlotIndex());
                        insertStmt.setInt(2, slot.getItem().getId());
                        insertStmt.setInt(3, slot.getQuantity());
                        insertStmt.addBatch();
                    }
                }
                insertStmt.executeBatch();
            }
        } catch (SQLException e) {
            System.out.println("Fejl ved gem af inventory: " + e.getMessage());
        }
    }

    public void loadInventory(Inventory inventory) {
        String statusSql = "SELECT * FROM inventory_status WHERE id = 1";
        String slotsSql = "SELECT * FROM inventory_slots";

        try (Connection conn = dbConnection.getConnection()) {
            // 1. Indlæs credits, oplåste pladser og udstyrede våben
            try (PreparedStatement statusStmt = conn.prepareStatement(statusSql);
                 ResultSet rs = statusStmt.executeQuery()) {

                if (rs.next()) {
                    inventory.setCredits(rs.getInt("credits"));
                    int unlockedSlots = rs.getInt("unlocked_slots");

                    for (int i = 0; i < inventory.getSlots().size(); i++) {
                        inventory.getSlots().get(i).setUnlocked(i < unlockedSlots);
                    }

                    int mainHandId = rs.getInt("main_hand_item_id");
                    if (!rs.wasNull()) {
                        inventory.setMainHand((Equipment) itemRepository.getItemById(mainHandId));
                    }

                    int offHandId = rs.getInt("off_hand_item_id");
                    if (!rs.wasNull()) {
                        inventory.setOffHand((Equipment) itemRepository.getItemById(offHandId));
                    }
                }
            }

            // 2. Indlæs gemte items ned i slottene
            try (PreparedStatement slotsStmt = conn.prepareStatement(slotsSql);
                 ResultSet rs = slotsStmt.executeQuery()) {

                while (rs.next()) {
                    int slotIndex = rs.getInt("slot_index");
                    int itemId = rs.getInt("item_id");
                    int quantity = rs.getInt("quantity");

                    Item item = itemRepository.getItemById(itemId);
                    if (item != null && slotIndex < inventory.getSlots().size()) {
                        InventorySlot slot = inventory.getSlots().get(slotIndex);
                        slot.setItem(item);
                        slot.setQuantity(quantity);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Fejl ved indlæsning af inventory: " + e.getMessage());
        }
    }
}
