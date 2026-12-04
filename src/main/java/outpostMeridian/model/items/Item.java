package outpostMeridian.model.items;

public abstract class Item {
    protected int id;
    protected String name;
    protected Category category;
    protected String subCategory;
    protected double weight;
    protected int maxStack;
    protected int value;
    protected String primaryStat;
    protected String description;

    public Item(int id, String name, Category category, String subCategory, double weight, int maxStack, int value, String primaryStat, String description) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.subCategory = subCategory;
        this.weight = weight;
        this.maxStack = maxStack;
        this.value = value;
        this.primaryStat = primaryStat;
        this.description = description;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Category getCategory() {
        return category;
    }

    public String getSubCategory() {
        return subCategory;
    }

    public double getWeight() {
        return weight;
    }

    public int getMaxStack() {
        return maxStack;
    }

    public int getValue() {
        return value;
    }

    public String getPrimaryStat() {
        return primaryStat;
    }

    public String getDescription() {
        return description;
    }

    public boolean isStackable() {
        return maxStack > 1;
    }

    public abstract String getDisplayedDetails();
}
