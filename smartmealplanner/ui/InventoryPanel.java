package smartmealplanner.ui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import smartmealplanner.model.*;
import smartmealplanner.logic.*;


public class InventoryPanel extends JPanel {
    private InventoryManager invManager;
    private DefaultTableModel invModel;
    private JTable invTable;
    private JTextField nameField, qtyField, unitField;

    public InventoryPanel(AppState state) {
        this.invManager = new InventoryManager(state);
        setLayout(new BorderLayout());

        // Create table model
        invModel = new DefaultTableModel(new Object[]{"Name", "Quantity", "Unit"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        // Table setup
        invTable = new JTable(invModel);
        invTable.setFillsViewportHeight(true);
        invTable.setRowHeight(22);
        invTable.getTableHeader().setReorderingAllowed(false);
        add(new JScrollPane(invTable), BorderLayout.CENTER);

        // Input form for adding/removing ingredients
        JPanel form = new JPanel();
        form.setBorder(new TitledBorder("Add / Remove Ingredient"));
        nameField = new JTextField(10);
        qtyField = new JTextField(6);
        unitField = new JTextField(6);

        // Add labels and text fields
        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(new JLabel("Qty:"));
        form.add(qtyField);
        form.add(new JLabel("Unit:"));
        form.add(unitField);

        // Buttons for Add and Delete
        JButton addBtn = new JButton("Add / Increase");
        addBtn.addActionListener(e -> addIngredient());

        JButton delBtn = new JButton("Delete");
        delBtn.addActionListener(e -> deleteIngredient());

        form.add(addBtn);
        form.add(delBtn);
        add(form, BorderLayout.SOUTH);

        refresh();
    }

    private void addIngredient() {
        try {
            String name = nameField.getText().trim();
            String unit = unitField.getText().trim();

            // Input validation
            if (name.isEmpty() || unit.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields");
                return;
            }

            // Parse quantity and add to inventory
            double q = Double.parseDouble(qtyField.getText().trim());
            invManager.add(name, unit, q);
            refresh();

            // Clear input fields after adding
            nameField.setText("");
            qtyField.setText("");
            unitField.setText("");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantity must be a number");
        }
    }

    private void deleteIngredient() {
        int row = invTable.getSelectedRow();
        if (row < 0) return;
        String name = (String) invModel.getValueAt(row, 0);
        String unit = (String) invModel.getValueAt(row, 2);
        invManager.remove(name, unit);
        refresh();
    }

    public void refresh() {
        invModel.setRowCount(0); // clear table
        for (Ingredient i : invManager.list())
            invModel.addRow(new Object[]{i.getName(), i.getQuantity(), i.getUnit()});
    }
}
