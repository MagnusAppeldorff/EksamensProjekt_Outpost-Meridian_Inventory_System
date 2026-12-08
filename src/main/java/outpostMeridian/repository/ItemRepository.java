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

        try (Connection connection = dbConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            while (resultSet.next()) {
                Item item = mapRowToItem(resultSet);
                items.add(item);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Kunne ikke hente items fra databasen", e);
        }
        return items;
    }

    public Item getItemById(int id) {
        String sql = "SELECT * FROM items WHERE id = ?";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRowToItem(resultSet);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Kunne ikke hente item med ID " + id, e);
        }
        return null;
    }

    private Item mapRowToItem(ResultSet resultSet) throws SQLException {
        int id = resultSet.getInt("id");
        String name = resultSet.getString("name");
        Category category = Category.valueOf(resultSet.getString("category").toUpperCase());
        String subCategory = resultSet.getString("sub_category");
        HandType handType = HandType.valueOf(resultSet.getString("hand_type").toUpperCase());
        double weight = resultSet.getDouble("weight_kg");
        int maxStack = resultSet.getInt("max_stack");
        int value = resultSet.getInt("value");
        String primaryStat = resultSet.getString("primary_stat");
        String description = resultSet.getString("description");

        if (category == Category.WEAPON || category == Category.TOOL || category == Category.ARMOR || handType != HandType.NONE) {
            return new Equipment(id, name, category, subCategory, weight, maxStack, value, primaryStat, description, handType);
        } else if (category == Category.CONSUMABLE) {
            return new Consumable(id, name, category, subCategory, weight, maxStack, value, primaryStat, description);
        } else {
            return new GeneralItems(id, name, category, subCategory, weight, maxStack, value, primaryStat, description);
        }
    }
}
