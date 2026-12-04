package outpostMeridian;

import outpostMeridian.config.DatabaseConnection;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;

public class Main {
    public static void main(String[] args) {
        //For at teste databasen har forbindelse
        //printAllItemsFromDatabase();

    }

    public static void printAllItemsFromDatabase() {
        String sql = "SELECT * FROM items";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            System.out.println("--- INDHOLD I ITEMS TABELLEN ---");

            while (rs.next()) {
                for (int i = 1; i <= columnCount; i++) {
                    String columnName = metaData.getColumnName(i);
                    String value = rs.getString(i);
                    System.out.print(columnName + ": " + value + " | ");
                }
                System.out.println();
            }

        } catch (Exception e) {
            System.out.println("Fejl ved udtræk fra databasen:");
            e.printStackTrace();
        }
    }
}

