package smartmealplanner.logic;
import smartmealplanner.model.*;
import java.util.*;

public class MatchingEngine {
    private AppState state;
    public MatchingEngine(AppState s) { this.state = s; }

    public List<Recipe> findMakeable() {
        ArrayList<Recipe> res = new ArrayList<>();
        for (Recipe r : state.getRecipes())
            if (canMake(r)) res.add(r);
        return res;
    }
    // Can Make recipe?
    public boolean canMake(Recipe r) {
        for (var e : r.getRequirements().entrySet()) {
            Ingredient have = state.getInventory().get(e.getKey());
            if (have == null || have.getQuantity() < e.getValue()) return false;
        }
        return true;
    }
    // Missing items
    public List<String> missingFor(Recipe r) {
        ArrayList<String> miss = new ArrayList<>();
        for (var e : r.getRequirements().entrySet()) {
            Ingredient have = state.getInventory().get(e.getKey());
            double need = e.getValue();
            if (have == null) miss.add(e.getKey() + ": needs " + need);
            else if (have.getQuantity() < need)
                miss.add(e.getKey() + ": short by " + (need - have.getQuantity()));
        }
        return miss;
        
    }
}
