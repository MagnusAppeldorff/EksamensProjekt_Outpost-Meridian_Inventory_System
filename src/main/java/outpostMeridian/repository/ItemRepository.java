package outpostMeridian.repository;

import outpostMeridian.config.DatabaseConnection;
import outpostMeridian.model.items.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ItemRepository {
    private DatabaseConnection dbConnection;

    public ItemRepository(DatabaseConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    public List<Item> getAllItems() {
        List<Item> items = new ArrayList<>();
        String sql = "SELECT * FROM items";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                items.add(mapRowToItem(rs));
            }
        } catch (SQLException e) {
            System.out.println("Fejl ved hentning af items: " + e.getMessage());
        }
        return items;
    }

    public Item getItemById(int id) {
        String sql = "SELECT * FROM items WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToItem(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Fejl ved hentning af item med ID " + id + ": " + e.getMessage());
        }
        return null;
    }

    private Item mapRowToItem(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String name = rs.getString("name");
        Category category = Category.valueOf(rs.getString("category").toUpperCase());
        String subCategory = rs.getString("sub_category");
        HandType handType = HandType.valueOf(rs.getString("hand_type").toUpperCase());
        double weight = rs.getDouble("weight_kg");
        int maxStack = rs.getInt("max_stack");
        int value = rs.getInt("value");
        String primaryStat = rs.getString("primary_stat");
        String description = rs.getString("description");

        if (category == Category.WEAPON || category == Category.TOOL || category == Category.ARMOR || handType != HandType.NONE) {
            return new Equipment(id, name, category, subCategory, weight, maxStack, value, primaryStat, description, handType);
        } else if (category == Category.CONSUMABLE) {
            return new Consumable(id, name, category, subCategory, weight, maxStack, value, primaryStat, description);
        } else {
            return new GeneralItems(id, name, category, subCategory, weight, maxStack, value, primaryStat, description);
        }
    }
}
