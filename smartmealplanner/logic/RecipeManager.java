package smartmealplanner.logic;
import smartmealplanner.model.*;
import java.util.*;

public class RecipeManager {
    private AppState state;

    public RecipeManager(AppState s) {
        this.state = s;
    }

    public void add(Recipe r) {
        state.getRecipes().add(r);
    }

    public boolean remove(String recipeName) {
        List<Recipe> recipes = state.getRecipes();
        for (int i = 0; i < recipes.size(); i++) {
            Recipe r = recipes.get(i);
            if (r.getName().equalsIgnoreCase(recipeName)) {
                recipes.remove(i);
                return true;
            }
        }
        return false;
    }

    public List<Recipe> list() {
        return state.getRecipes();
    }

    public Recipe findByName(String name) {
        for (Recipe r : state.getRecipes()) {
            if (r.getName().equalsIgnoreCase(name))
                return r;
        }
        return null;
    }
}
