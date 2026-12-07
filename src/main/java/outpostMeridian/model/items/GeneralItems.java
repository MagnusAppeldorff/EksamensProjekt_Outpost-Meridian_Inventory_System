package outpostMeridian.model.items;

public class GeneralItems extends Item {

    public GeneralItems(int id, String name, Category category, String subCategory, double weight, int maxStack, int value, String primaryStat, String description) {
        super(id, name, category, subCategory, weight, maxStack, value, primaryStat, description);
    }

    @Override
    public String getDisplayedDetails() {
        return name + " [" + category + "] | Maks stak: " + maxStack + " | Vægt: " + weight + " kg | " + description;
    }
}
