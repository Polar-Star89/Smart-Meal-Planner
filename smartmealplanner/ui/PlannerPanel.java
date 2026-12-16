package smartmealplanner.ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import smartmealplanner.model.*;
import smartmealplanner.logic.*;

public class PlannerPanel extends JPanel {
    private MatchingEngine engine;
    private InventoryManager invManager;
    private RecipeManager recipeManager;
    private DefaultListModel<String> makeableModel;
    private JList<String> makeableList;
    private JTextArea detailArea;
    private AppState state;
    private InventoryPanel inventoryPanel;

    public PlannerPanel(AppState s, InventoryPanel inventoryPanel) {
        this.state = s;
        this.inventoryPanel = inventoryPanel;
        this.engine = new MatchingEngine(s);
        this.invManager = new InventoryManager(s);
        this.recipeManager = new RecipeManager(s);
        setLayout(new BorderLayout());

        // Left side: list of makeable recipes
        makeableModel = new DefaultListModel<>();
        makeableList = new JList<>(makeableModel);
        makeableList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // When user selects a recipe, show its details
        makeableList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showDetail();
        });

        JPanel left = new JPanel(new BorderLayout());
        left.setBorder(new TitledBorder("Makeable Recipes"));
        left.add(new JScrollPane(makeableList), BorderLayout.CENTER);

        // Buttons for actions
        JPanel btns = new JPanel();
        JButton refresh = new JButton("Find Matches");
        JButton cook = new JButton("Cook");

        refresh.addActionListener(e -> refresh());
        cook.addActionListener(e -> cookSelected());

        btns.add(refresh);
        btns.add(cook);
        left.add(btns, BorderLayout.SOUTH);

        // Right side: recipe details
        detailArea = new JTextArea();
        detailArea.setEditable(false);
        detailArea.setBorder(new TitledBorder("Details"));

        // Split panel
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, new JScrollPane(detailArea));
        split.setDividerLocation(350);
        add(split, BorderLayout.CENTER);

        refresh();
    }
    
    public void refresh() {
        makeableModel.clear();
        for (Recipe r : engine.findMakeable()) {
            makeableModel.addElement(r.getName());
        }
    }

    // Shows the details of the selected recipe
    private void showDetail() {
        String sel = makeableList.getSelectedValue();
        if (sel == null) {
            detailArea.setText("");
            return;
        }

        Recipe r = recipeManager.findByName(sel);
        if (r == null) return;

        StringBuilder sb = new StringBuilder();
        sb.append("Recipe: ").append(r.getName()).append("\n");
        sb.append("Calories: ").append(r.getCalories()).append("\n\nRequirements:\n");

        // List all ingredients needed for this recipe
        for (var e : r.getRequirements().entrySet()) {
            String[] parts = e.getKey().split("\\|");
            sb.append(" - ").append(parts[0]).append(" ").append(e.getValue())
              .append(" ").append(parts.length > 1 ? parts[1] : "").append("\n");
        }

        // Show any missing or insufficient ingredients
        var miss = engine.missingFor(r);
        if (!miss.isEmpty()) {
            sb.append("\nMissing:\n");
            for (String m : miss)
                sb.append(" * ").append(m).append("\n");
        }

        detailArea.setText(sb.toString());
    }

    // Cook the selected recipe
    private void cookSelected() {
        String sel = makeableList.getSelectedValue();
        if (sel == null) return;

        Recipe r = recipeManager.findByName(sel);
        if (r == null || !engine.canMake(r)) {
            JOptionPane.showMessageDialog(this, "Not enough ingredients");
            return;
        }

        // Ask for confirmation before cooking
        if (JOptionPane.showConfirmDialog(
                this,
                "Cook '" + r.getName() + "'?",
                "Confirm",
                JOptionPane.YES_NO_OPTION
        ) == JOptionPane.YES_OPTION) {
            invManager.consumeFor(r);
            r.incrementMadeCount();
            state.addCalories(r.getCalories());
            refresh();
            showDetail();
            // Update inventory display after cooking
            inventoryPanel.refresh();
        }
    }
}