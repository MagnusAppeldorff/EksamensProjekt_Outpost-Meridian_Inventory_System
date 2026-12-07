package outpostMeridian.cli;

import outpostMeridian.facade.GameFacade;
import outpostMeridian.model.InventorySlot;
import outpostMeridian.model.items.Category;
import outpostMeridian.model.items.Item;

import java.util.List;
import java.util.Scanner;

public class GameCli {
    private GameFacade facade;
    private Scanner scanner;

    public GameCli(GameFacade facade) {
        this.facade = facade;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        boolean running = true;
        System.out.println("=== VELKOMMEN TIL OUTPOST MERIDIAN INVENTORY ===");

        while (running) {
            printMainMenu();
            int choice = readInt("\nVælg en handling: ");

            switch (choice) {
                case 1 -> showAllDatabaseItems();
                case 2 -> showInventory();
                case 3 -> addItemMenu();
                case 4 -> removeItemMenu();
                case 5 -> sellItemMenu();
                case 6 -> searchAndSortMenu();
                case 7 -> equipMenu();
                case 8 -> upgradeSlotsMenu();
                case 9 -> {
                    facade.saveProgress();
                    System.out.println("Fremskridt gemt i databasen!");
                }
                case 0 -> {
                    facade.saveProgress();
                    System.out.println("Gemmer og afslutter Outpost Meridian...");
                    running = false;
                }
                default -> System.out.println("Ugyldigt valg. Prøv igen.");
            }
        }
    }

    private void printMainMenu() {
        System.out.println("\n--------------------------------------------------");
        System.out.println(facade.getInventoryStatus());
        System.out.println("--------------------------------------------------");
        System.out.println("1. Se alle genstande i spillet (Database)");
        System.out.println("2. Vis mit inventory");
        System.out.println("3. Tilføj genstand til inventory");
        System.out.println("4. Fjern genstand fra inventory");
        System.out.println("5. Sælg genstand for credits");
        System.out.println("6. Søg eller sorter i inventory");
        System.out.println("7. Udstyr / afmonter håndudstyr");
        System.out.println("8. Opgrader inventory-pladser (100 credits pr. plads)");
        System.out.println("9. Gem fremskridt manuelt");
        System.out.println("0. Gem og afslut");
    }

    private void showAllDatabaseItems() {
        System.out.println("\n--- TILGÆNGELIGE GENSTANDE ---");
        for (Category category : Category.values()) {
            System.out.println("\n--- " + category + " ---");

            for (Item item : facade.getAllDatabaseItems()) {
                if (item.getCategory() == category) {
                    System.out.println(
                            "ID: " + item.getId()
                                    + " | " + item.getDisplayedDetails()
                                    + " | Værdi: " + item.getValue() + " Credits"
                    );
                }
            }
        }
    }

    private void showInventory() {
        System.out.println("\n--- DIT INVENTORY ---");
        System.out.println(facade.getInventoryStatus());

        for (InventorySlot slot : facade.getInventorySlots()) {
            if (!slot.isUnlocked()) {
                continue;
            }
            System.out.print("Slot " + (slot.getSlotIndex() + 1) + ": ");

            if (slot.isEmpty()) {
                System.out.println("[Tom]");
            } else {
                Item item = slot.getItem();
                double totalWeight = item.getWeight() * slot.getQuantity();
                int totalValue = item.getValue() * slot.getQuantity();
                System.out.printf("%s [%s] | Antal: %d | Vægt: %.2f kg | Værdi: %d Credits%n",
                        item.getName(), item.getCategory(), slot.getQuantity(), totalWeight, totalValue);
            }
        }
    }

    private void addItemMenu() {
        showAllDatabaseItems();
        int itemId = readInt("\nIndtast ID på genstanden du vil tilføje: ");
        int amount = readInt("Indtast antal: ");

        if (facade.addItem(itemId, amount)) {
            System.out.println("Genstand(e) tilføjet til dit inventory!");
        } else {
            System.out.println("Fejl: Kunne ikke tilføje (tjek vægtgrænsen på 60 kg, ledige pladser eller gyldigt ID).");
        }
    }

    private void removeItemMenu() {
        showInventory();
        int slotIndex = readInt("\nIndtast slot-nummer du vil fjerne fra: ");
        int amount = readInt("Indtast antal du vil fjerne: ");

        if (facade.removeItem(slotIndex - 1, amount)) {
            System.out.println("Genstand(e) fjernet.");
        } else {
            System.out.println("Fejl: Ugyldigt slot eller for højt antal.");
        }
    }

    private void sellItemMenu() {
        showInventory();
        int slotIndex = readInt("\nIndtast slot-nummer du vil sælge fra: ");
        int amount = readInt("Indtast antal du vil sælge: ");

        if (facade.sellItem(slotIndex - 1, amount)) {
            System.out.println("Genstand(e) solgt! Credits er tilføjet.");
        } else {
            System.out.println("Fejl: Kunne ikke sælge fra det valgte slot.");
        }
    }

    private void searchAndSortMenu() {
        System.out.println("\n--- SØG & SORTER ---");
        System.out.println("1. Søg efter navn");
        System.out.println("2. Søg efter kategori");
        System.out.println("3. Sorter efter navn");
        System.out.println("4. Sorter efter vægt");
        System.out.println("5. Sorter efter kategori");
        int choice = readInt("Vælg: ");

        switch (choice) {
            case 1 -> {
                System.out.print("Indtast søgeord: ");
                String query = scanner.nextLine();
                List<InventorySlot> results = facade.searchItemsByName(query);
                printSearchResults(results);
            }
            case 2 -> {
                System.out.print("Indtast kategori (WEAPON, TOOL, ARMOR, CONSUMABLE, TECHNOLOGY, MISCELLANEOUS): ");
                try {
                    Category cat = Category.valueOf(scanner.nextLine().trim().toUpperCase());
                    printSearchResults(facade.searchItemsByCategory(cat));
                } catch (IllegalArgumentException e) {
                    System.out.println("Ugyldig kategori.");
                }
            }
            case 3 -> {
                facade.sortInventory("navn");
                System.out.println("Inventory sorteret efter navn.");
                showInventory();
            }
            case 4 -> {
                facade.sortInventory("vægt");
                System.out.println("Inventory sorteret efter vægt.");
                showInventory();
            }
            case 5 -> {
                facade.sortInventory("kategori");
                System.out.println("Inventory sorteret efter kategori.");
                showInventory();
            }
            default -> System.out.println("Ugyldigt valg.");
        }
    }

    private void printSearchResults(List<InventorySlot> results) {
        if (results.isEmpty()) {
            System.out.println("Ingen matchende genstande fundet.");
        } else {
            for (InventorySlot slot : results) {
                System.out.printf("Slot [%d] (%dx) %s%n",
                        (slot.getSlotIndex() + 1), slot.getQuantity(), slot.getItem().getDisplayedDetails());
            }
        }
    }

    private void equipMenu() {
        System.out.println("\n1. Udstyr genstand fra slot");
        System.out.println("2. Afmonter alt håndudstyr");
        int choice = readInt("Vælg: ");

        if (choice == 1) {
            showInventory();
            int slotIndex = readInt("Indtast slot-nummer på udstyr: ");
            if (facade.equipItem(slotIndex - 1)) {
                System.out.println("Udstyr monteret i hånden!");
            } else {
                System.out.println("Fejl: Genstanden kan ikke holdes i hånden.");
            }
        } else if (choice == 2) {
            facade.unequipHands();
            System.out.println("Begge hænder er nu tomme.");
        }
    }

    private void upgradeSlotsMenu() {
        int extraSlots = readInt("Hvor mange ekstra pladser vil du købe (100 credits pr. stk.)? ");
        if (facade.upgradeSlots(extraSlots)) {
            System.out.println(extraSlots + " nye pladser er låst op!");
        } else {
            System.out.println("Fejl: Ikke nok credits eller grænsen på 160 pladser er nået.");
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Indtast venligst et gyldigt heltal.");
            }
        }
    }
}