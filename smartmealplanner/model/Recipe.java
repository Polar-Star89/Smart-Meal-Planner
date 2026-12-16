// The Recipe class represents all the information about a dish
package smartmealplanner.model;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

// Serializable: allows saving Recipe objects with AppState
public class Recipe implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private LinkedHashMap<String, Double> requirements = new LinkedHashMap<>();
    private int calories;
    private int madeCount = 0;

    public Recipe(String name, int calories) {
        this.name = name.trim();
        this.calories = calories;
    }

    public String getName() { return name; }
    public int getCalories() { return calories; }
    public void setCalories(int c) { this.calories = c; }
    public int getMadeCount() { return madeCount; }
    public void incrementMadeCount() { this.madeCount++; }
    public Map<String, Double> getRequirements() { return requirements; }

    public void addRequirement(String ingredientName, String unit, double qty) {
        Ingredient dummy = new Ingredient(ingredientName, 0, unit);
        requirements.put(dummy.key(), qty);
    }

    public String toString() { return name + " (" + calories + " kcal)"; }
}