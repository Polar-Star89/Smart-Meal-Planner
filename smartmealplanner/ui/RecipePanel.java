package smartmealplanner.ui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import smartmealplanner.model.*;
import smartmealplanner.logic.*;

public class RecipePanel extends JPanel {
    private RecipeManager recipeManager;
    private DefaultListModel<String> recipeListModel;
    private JList<String> recipeList;
    private JTextField nameField, calField;
    private DefaultTableModel reqModel;
    private JTable reqTable;
    private JTextField reqNameField, reqQtyField, reqUnitField;
    
    public RecipePanel(AppState s) {
        this.recipeManager = new RecipeManager(s);
        setLayout(new BorderLayout());

        // Left side: recipe list
        recipeListModel = new DefaultListModel<>();
        recipeList = new JList<>(recipeListModel);
        recipeList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        recipeList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelectedRecipe();
        });

        JPanel left = new JPanel(new BorderLayout());
        left.setBorder(new TitledBorder("Recipes"));
        left.add(new JScrollPane(recipeList), BorderLayout.CENTER);

        // Buttons under recipe list
        JPanel leftBtns = new JPanel();
        JButton addBtn = new JButton("New");
        JButton delBtn = new JButton("Delete");
        addBtn.addActionListener(e -> clearEditor());
        delBtn.addActionListener(e -> deleteRecipe());
        leftBtns.add(addBtn);
        leftBtns.add(delBtn);
        left.add(leftBtns, BorderLayout.SOUTH);

        // Right side: recipe editor
        JPanel right = new JPanel(new BorderLayout());
        right.setBorder(new TitledBorder("Recipe Editor"));

        // Top form for name and calories
        JPanel top = new JPanel();
        top.add(new JLabel("Name:"));
        nameField = new JTextField(12);
        top.add(nameField);
        top.add(new JLabel("Calories:"));
        calField = new JTextField(6);
        top.add(calField);
        JButton saveBtn = new JButton("Save");
        saveBtn.addActionListener(e -> saveRecipe());
        top.add(saveBtn);
        right.add(top, BorderLayout.NORTH);

        // Center table for ingredient requirements
        reqModel = new DefaultTableModel(new Object[]{"Ingredient", "Quantity", "Unit"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        reqTable = new JTable(reqModel);
        right.add(new JScrollPane(reqTable), BorderLayout.CENTER);

        // Bottom add/delete requirements
        JPanel bottom = new JPanel();
        bottom.setBorder(new TitledBorder("Add Requirement"));
        reqNameField = new JTextField(10);
        reqQtyField = new JTextField(6);
        reqUnitField = new JTextField(6);

        JButton addReqBtn = new JButton("Add");
        JButton delReqBtn = new JButton("Delete Selected");
        addReqBtn.addActionListener(e -> addRequirement());
        delReqBtn.addActionListener(e -> deleteRequirement());

        bottom.add(new JLabel("Name:"));
        bottom.add(reqNameField);
        bottom.add(new JLabel("Qty:"));
        bottom.add(reqQtyField);
        bottom.add(new JLabel("Unit:"));
        bottom.add(reqUnitField);
        bottom.add(addReqBtn);
        bottom.add(delReqBtn);
        right.add(bottom, BorderLayout.SOUTH);

        // Combine both sides
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setDividerLocation(250);
        add(split, BorderLayout.CENTER);

        refresh();
    }

    // Clears the editor form for a new recipe
    private void clearEditor() {
        nameField.setText("");
        calField.setText("");
        reqModel.setRowCount(0);
        recipeList.clearSelection();
    }

    // Deletes the selected recipe from the list
    private void deleteRecipe() {
        String sel = recipeList.getSelectedValue();
        if (sel != null) {
            recipeManager.remove(sel);
            refresh();
            clearEditor();
        }
    }

    // Saves or updates a recipe
    private void saveRecipe() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) return;

        int cal;
        try {
            cal = Integer.parseInt(calField.getText().trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Calories must be an integer");
            return;
        }

        Recipe r = recipeManager.findByName(name);
        if (r == null) {
            r = new Recipe(name, cal);
            recipeManager.add(r);
        } else {
            r.setCalories(cal);
            r.getRequirements().clear();
        }

        // Collect ingredient requirements from table
        for (int i = 0; i < reqModel.getRowCount(); i++) {
            String n = (String) reqModel.getValueAt(i, 0);
            String u = (String) reqModel.getValueAt(i, 2);
            double q = Double.parseDouble(String.valueOf(reqModel.getValueAt(i, 1)));
            r.addRequirement(n, u, q);
        }

        refresh();
        recipeList.setSelectedValue(name, true);
    }

    // Adds a new ingredient requirement
    private void addRequirement() {
        try {
            String name = reqNameField.getText().trim();
            double qty = Double.parseDouble(reqQtyField.getText().trim());
            String unit = reqUnitField.getText().trim();
            if (name.isEmpty() || qty <= 0) return;
            reqModel.addRow(new Object[]{name, qty, unit});
            reqNameField.setText("");
            reqQtyField.setText("");
            reqUnitField.setText("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid quantity");
        }
    }

    // Deletes the selected requirement row
    private void deleteRequirement() {
        int row = reqTable.getSelectedRow();
        if (row >= 0) reqModel.removeRow(row);
    }

    // Loads the selected recipe
    private void loadSelectedRecipe() {
        String sel = recipeList.getSelectedValue();
        if (sel == null) return;
        Recipe r = recipeManager.findByName(sel);
        if (r == null) return;

        nameField.setText(r.getName());
        calField.setText(String.valueOf(r.getCalories()));
        reqModel.setRowCount(0);

        for (var e : r.getRequirements().entrySet()) {
            String[] parts = e.getKey().split("\\|");
            reqModel.addRow(new Object[]{
                parts[0],
                e.getValue(),
                parts.length > 1 ? parts[1] : ""
            });
        }
    }

    public void refresh() {
        recipeListModel.clear();
        for (Recipe r : recipeManager.list())
            recipeListModel.addElement(r.getName());
    }
}
