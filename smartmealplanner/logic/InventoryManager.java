package smartmealplanner.logic;
import smartmealplanner.model.*;
import java.util.*;

public class InventoryManager {
    // AppState: data center
    private AppState state;
    public InventoryManager(AppState s) { this.state = s; }

    // Add Inventory
    public void add(String name, String unit, double qty) {
        Ingredient ing = new Ingredient(name, qty, unit);
        String k = ing.key();
        if (state.getInventory().containsKey(k)) {
            Ingredient exist = state.getInventory().get(k);
            exist.setQuantity(exist.getQuantity() + qty);
        } else {
            state.getInventory().put(k, ing);
        }
    }
    // Delete Inventory
    public boolean remove(String name, String unit) {
        Ingredient dummy = new Ingredient(name, 0, unit);
        return state.getInventory().remove(dummy.key()) != null;
    }

    // Liss all Ingredients
    public List<Ingredient> list() { return new ArrayList<>(state.getInventory().values()); }
    
    // Consume Inventory
    public boolean consumeFor(Recipe r) {
        for (var e : r.getRequirements().entrySet()) {
            Ingredient inv = state.getInventory().get(e.getKey());
            if (inv == null || inv.getQuantity() < e.getValue()) return false;
        }
        for (var e : r.getRequirements().entrySet()) {
            Ingredient inv = state.getInventory().get(e.getKey());
            double left = inv.getQuantity() - e.getValue();
            inv.setQuantity(Math.max(0, left));
            if (inv.getQuantity() <= 1e-9) state.getInventory().remove(e.getKey());
        }
        return true;
    }
}
