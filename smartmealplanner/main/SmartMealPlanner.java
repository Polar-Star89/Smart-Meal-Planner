package smartmealplanner.main;
import javax.swing.SwingUtilities;
import smartmealplanner.model.AppState;
import smartmealplanner.ui.MainFrame;

public class SmartMealPlanner {
    public static void main(String[] args) {
        
        SwingUtilities.invokeLater(() -> new MainFrame(new AppState()).setVisible(true));
    }
}