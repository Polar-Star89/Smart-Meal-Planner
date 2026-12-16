package smartmealplanner.ui;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import smartmealplanner.model.*;
import smartmealplanner.logic.Storage;

public class MainFrame extends JFrame {
    private AppState state;
    private final File saveFile = new File("smartmealplanner_data.ser");

    public MainFrame(AppState s) {
        super("Smart Meal Planner");
        this.state = s;

        // Try to load data
        try {
            if (saveFile.exists()) {
                state = Storage.load(saveFile);
                System.out.println("Data loaded from file.");
            } else {
                System.out.println("No save file found, generating sample data...");
                seedSamples();
                // save first running file
                Storage.save(state, saveFile);
                System.out.println("Sample data saved to file.");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to load saved data, using defaults.");
            seedSamples();
        }

        // Window setup
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 680);
        setLocationRelativeTo(null);

        // Background
        ImageIcon bgIcon = new ImageIcon("smartmealplanner/ui/background.jpg");
        JLabel bgLabel = new JLabel(bgIcon);
        bgLabel.setLayout(new BorderLayout());
        setContentPane(bgLabel);

        // Panels
        InventoryPanel inventoryPanel = new InventoryPanel(state);
        RecipePanel recipePanel = new RecipePanel(state);
        PlannerPanel plannerPanel = new PlannerPanel(state, inventoryPanel);
        StatsPanel statsPanel = new StatsPanel(state);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Inventory", inventoryPanel);
        tabs.add("Recipes", recipePanel);
        tabs.add("Planner", plannerPanel);
        tabs.add("Statistics", statsPanel);
        bgLabel.add(tabs, BorderLayout.CENTER);

        // Menu Bar
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");

        JMenuItem saveItem = new JMenuItem("Save");
        JMenuItem loadItem = new JMenuItem("Load");
        JMenuItem exitItem = new JMenuItem("Exit");

        // add Color
        saveItem.setBackground(new Color(46, 204, 113));
        loadItem.setBackground(new Color(52, 152, 219));
        exitItem.setBackground(new Color(192, 57, 43));


        // Manual Save
        saveItem.addActionListener(e -> {
            try {
                Storage.save(state, saveFile);
                JOptionPane.showMessageDialog(this, "Data saved successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to save data!");
                ex.printStackTrace();
            }
        });

        // Manual Load
        loadItem.addActionListener(e -> {
            try {
                // Copy into the existing AppState so every panel sees the loaded data
                AppState loaded = Storage.load(saveFile);
                state.clear();
                state.getInventory().putAll(loaded.getInventory());
                state.getRecipes().addAll(loaded.getRecipes());
                state.addCalories(loaded.getTotalCaloriesMade());
                JOptionPane.showMessageDialog(this, "Data loaded successfully!");
                inventoryPanel.refresh();
                recipePanel.refresh();
                plannerPanel.refresh();
                statsPanel.refresh();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to load data!");
                ex.printStackTrace();
            }
        });

        // Exit Auto-save
        exitItem.addActionListener(e -> {
            try {
                Storage.save(state, saveFile);
                System.out.println("Data auto-saved on exit.");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            System.exit(0);
        });

        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);

        // Auto-save when window closes
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent e) {
                try {
                    Storage.save(state, saveFile);
                    System.out.println("Data auto-saved successfully.");
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        // Refresh all panels
        inventoryPanel.refresh();
        recipePanel.refresh();
        plannerPanel.refresh();
        statsPanel.refresh();
    }

    // Default sample data
    private void seedSamples() {
        state.getInventory().put("egg|pcs", new Ingredient("Egg", 6, "pcs"));
        state.getInventory().put("tomato|pcs", new Ingredient("Tomato", 4, "pcs"));
        state.getInventory().put("salt|g", new Ingredient("Salt", 100, "g"));
        state.getInventory().put("oil|ml", new Ingredient("Oil", 50, "ml"));
        state.getInventory().put("pasta|g", new Ingredient("Pasta", 250, "g"));

        Recipe r1 = new Recipe("Tomato Egg Stir-fry", 320);
        r1.addRequirement("Egg", "pcs", 2);
        r1.addRequirement("Tomato", "pcs", 2);
        r1.addRequirement("Salt", "g", 2);
        r1.addRequirement("Oil", "ml", 5);
        state.getRecipes().add(r1);

        Recipe r2 = new Recipe("Simple Pasta", 480);
        r2.addRequirement("Pasta", "g", 200);
        r2.addRequirement("Salt", "g", 3);
        r2.addRequirement("Oil", "ml", 10);
        state.getRecipes().add(r2);

        Recipe r3 = new Recipe("Fried Egg", 180);
        r3.addRequirement("Egg", "pcs", 3);
        r3.addRequirement("Oil", "ml", 20);
        r3.addRequirement("Salt", "g", 1);
        state.getRecipes().add(r3);
    }
}
