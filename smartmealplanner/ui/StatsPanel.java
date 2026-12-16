package smartmealplanner.ui;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.BorderLayout;
import java.util.List;
import java.util.ArrayList;
import smartmealplanner.model.*;

public class StatsPanel extends JPanel {
    private DefaultTableModel model;
    private JLabel totalLabel;
    private AppState state;

    public StatsPanel(AppState s) {
        this.state = s;
        setLayout(new BorderLayout());

        // Top section: total calories + refresh button
        JPanel top = new JPanel();
        top.add(new JLabel("Total Calories Cooked:"));
        totalLabel = new JLabel("0");
        top.add(totalLabel);

        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> refresh());
        top.add(refresh);

        add(top, BorderLayout.NORTH);

        // Center section
        model = new DefaultTableModel(new Object[]{"Recipe", "Times Made", "Calories"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        refresh();
    }

    // Refreshes the statistics table
    public void refresh() {
        totalLabel.setText(String.valueOf(state.getTotalCaloriesMade()));
        model.setRowCount(0);

        List<Recipe> list = new ArrayList<>(state.getRecipes());
        list.sort((a, b) -> Integer.compare(b.getMadeCount(), a.getMadeCount()));

        for (Recipe r : list) {
            if (r.getMadeCount() > 0)
                model.addRow(new Object[]{
                    r.getName(),
                    r.getMadeCount(),
                    r.getCalories()
                });
        }
    }
}
