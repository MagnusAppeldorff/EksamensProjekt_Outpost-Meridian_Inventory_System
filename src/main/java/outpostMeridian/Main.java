package outpostMeridian;

import outpostMeridian.cli.GameCli;
import outpostMeridian.config.DatabaseConnection;
import outpostMeridian.facade.GameFacade;
import outpostMeridian.repository.InventoryRepository;
import outpostMeridian.repository.ItemRepository;
import outpostMeridian.service.InventoryService;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;

public class Main {
    public static void main(String[] args) {
        DatabaseConnection dbConnection = new DatabaseConnection();
        ItemRepository itemRepository = new ItemRepository(dbConnection);
        InventoryRepository inventoryRepository = new InventoryRepository(dbConnection, itemRepository);
        InventoryService inventoryService = new InventoryService(itemRepository, inventoryRepository);
        GameFacade gameFacade = new GameFacade(inventoryService);
        GameCli gameCli = new GameCli(gameFacade);

        gameCli.start();
        //printAllItemsFromDatabase();
    }
}

