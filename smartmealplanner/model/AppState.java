// It is a class that stores the data status of the entire application and 
// is used to share inventory, recipes, and statistical information between different interfaces.
package smartmealplanner.model;

import java.io.Serializable;
import java.util.*;

// Serializable allows saving AppState to file
public class AppState implements Serializable {
    private static final long serialVersionUID = 1L;

    private LinkedHashMap<String, Ingredient> inventory = new LinkedHashMap<>();
    private ArrayList<Recipe> recipes = new ArrayList<>();
    private int totalCaloriesMade = 0;

    public LinkedHashMap<String, Ingredient> getInventory() { return inventory; }
    public ArrayList<Recipe> getRecipes() { return recipes; }
    public int getTotalCaloriesMade() { return totalCaloriesMade; }
    public void addCalories(int c) { totalCaloriesMade += c; }
    public void clear() { inventory.clear(); recipes.clear(); totalCaloriesMade = 0; }
}
