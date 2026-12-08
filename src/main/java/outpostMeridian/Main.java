package outpostMeridian;

import outpostMeridian.cli.GameCli;
import outpostMeridian.config.DatabaseConnection;
import outpostMeridian.facade.GameFacade;
import outpostMeridian.repository.InventoryRepository;
import outpostMeridian.repository.ItemRepository;
import outpostMeridian.service.InventoryService;

public class Main {
    public static void main(String[] args) {
        DatabaseConnection dbConnection = new DatabaseConnection();

        ItemRepository itemRepository = new ItemRepository(dbConnection);

        InventoryRepository inventoryRepository = new InventoryRepository(dbConnection, itemRepository);

        InventoryService inventoryService = new InventoryService(itemRepository, inventoryRepository);

        GameFacade gameFacade = new GameFacade(inventoryService);

        GameCli gameCli = new GameCli(gameFacade);

        gameCli.start();
    }
}

