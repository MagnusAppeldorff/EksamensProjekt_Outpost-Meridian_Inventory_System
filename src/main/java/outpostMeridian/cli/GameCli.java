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
            System.out.print("\nVælg en handling: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    showAllDatabaseItems();
                    break;
                case 2:
                    showInventory();
                    break;
                case 3:
                    addItemMenu();
                    break;
                case 4:
                    removeItemMenu();
                    break;
                case 5:
                    sellItemMenu();
                    break;
                case 6:
                    searchAndSortMenu();
                    break;
                case 7:
                    equipMenu();
                    break;
                case 8:
                    upgradeSlotsMenu();
                    break;
                case 9:
                    facade.saveProgress();
                    System.out.println("Fremskridt gemt i databasen!");
                    break;
                case 0:
                    facade.saveProgress();
                    System.out.println("Gemmer og afslutter Outpost Meridian...");
                    running = false;
                    break;
                default:
                    System.out.println("Ugyldigt valg. Prøv igen.");
                    break;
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
                System.out.println(
                        item.getWeight()
                        + " [" + item.getCategory() + "]"
                        + " | Antal: " + slot.getQuantity()
                        + " | Vægt: " + totalWeight + " kg"
                        + " | Værdi: " + totalValue + " Credits"
                );
            }
        }
    }

    private void addItemMenu() {
        showAllDatabaseItems();
        System.out.print("\nIndtast ID på genstanden du vil tilføje: ");
        int itemId = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Indtast antal: ");
        int amount = scanner.nextInt();
        scanner.nextLine();

        if (facade.addItem(itemId, amount)) {
            System.out.println("Genstand(e) tilføjet til dit inventory!");
        } else {
            System.out.println("Fejl: Kunne ikke tilføje (tjek vægtgrænsen på 60 kg, ledige pladser eller gyldigt ID).");
        }
    }

    private void removeItemMenu() {
        showInventory();
        System.out.print("\nIndtast slot-nummer du vil fjerne fra: ");
        int slotIndex = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Indtast antal du vil fjerne: ");
        int amount = scanner.nextInt();
        scanner.nextLine();

        if (facade.removeItem(slotIndex - 1, amount)) {
            System.out.println("Genstand(e) fjernet.");
        } else {
            System.out.println("Fejl: Ugyldigt slot eller for højt antal.");
        }
    }

    private void sellItemMenu() {
        showInventory();
        System.out.print("\nIndtast slot-nummer du vil sælge fra: ");
        int slotIndex = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Indtast antal du vil sælge: ");
        int amount = scanner.nextInt();
        scanner.nextLine();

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
        System.out.print("Vælg: ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        switch (choice) {
            case 1:
                System.out.print("Indtast søgeord: ");
                String query = scanner.nextLine();
                List<InventorySlot> results = facade.searchItemsByName(query);
                printSearchResults(results);
                break;
            case 2:
                System.out.print("Indtast kategori (WEAPON, TOOL, ARMOR, CONSUMABLE, TECHNOLOGY, MISCELLANEOUS): ");
                try {
                    Category cat = Category.valueOf(scanner.nextLine().trim().toUpperCase());
                    printSearchResults(facade.searchItemsByCategory(cat));
                } catch (IllegalArgumentException e) {
                    System.out.println("Ugyldig kategori.");
                }
                break;
            case 3:
                facade.sortInventory("navn");
                System.out.println("Inventory sorteret efter navn.");
                showInventory();
                break;
            case 4:
                facade.sortInventory("vægt");
                System.out.println("Inventory sorteret efter vægt.");
                showInventory();
                break;
            case 5:
                facade.sortInventory("kategori");
                System.out.println("Inventory sorteret efter kategori.");
                showInventory();
                break;
            default:
                System.out.println("Ugyldigt valg.");
                break;
        }
    }

    private void printSearchResults(List<InventorySlot> results) {
        if (results.isEmpty()) {
            System.out.println("Ingen matchende genstande fundet.");
        } else {
            for (InventorySlot slot : results) {
                System.out.println(
                        "Slot [" + (slot.getSlotIndex() + 1) + "] ("
                        + slot.getQuantity() + "x) "
                        + slot.getItem().getDisplayedDetails()
                );
            }
        }
    }

    private void equipMenu() {
        System.out.println("\n1. Udstyr genstand fra slot");
        System.out.println("2. Afmonter alt håndudstyr");
        System.out.print("Vælg: ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        if (choice == 1) {
            showInventory();
            System.out.print("Indtast slot-nummer på udstyr: ");
            int slotIndex = scanner.nextInt();
            scanner.nextLine();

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
        System.out.print("Hvor mange ekstra pladser vil du købe (100 credits pr. stk.)? ");
        int extraSlots = scanner.nextInt();
        scanner.nextLine();

        if (facade.upgradeSlots(extraSlots)) {
            System.out.println(extraSlots + " nye pladser er låst op!");
        } else {
            System.out.println("Fejl: Ikke nok credits eller grænsen på 160 pladser er nået.");
        }
    }
}