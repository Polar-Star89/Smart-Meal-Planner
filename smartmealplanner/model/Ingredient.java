// Ingredient class used to represent individual ingredients: name, quantity, unit.
package smartmealplanner.model;
import java.io.Serializable;

// Serializable allows Ingredient objects to be stored with AppState
public class Ingredient implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private double quantity;
    private String unit;

    public Ingredient(String name, double quantity, String unit) {
        this.name = name.trim();
        this.quantity = quantity;
        this.unit = (unit == null ? "" : unit.trim());
    }

    public String getName() { return name; }
    public double getQuantity() { return quantity; }
    public String getUnit() { return unit; }
    public void setQuantity(double q) { this.quantity = q; }

    // Generate unique key for map
    public String key() { return (name.toLowerCase() + "|" + unit.toLowerCase()); }

    public String toString() { return name + " - " + quantity + " " + unit; }
}

