package clockcart.gui;

import clockcart.exception.InvalidDonationException;
import clockcart.model.Donation;
import clockcart.model.User;
import clockcart.service.DonationService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

public class DonationPanel extends JPanel {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private DonationService donationService;
    private User currentUser;
    private DefaultTableModel tableModel;
    private JTable donationTable;

    // Receiver search/filter controls
    private JTextField searchFoodField;
    private JTextField filterAreaField;

    public DonationPanel(DonationService donationService, User currentUser) {
        this.donationService = donationService;
        this.currentUser = currentUser;

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(248, 249, 245));
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // Top controls (Search bar for Receiver, simple title for Donor)
        add(createTopPanel(), BorderLayout.NORTH);

        // Center Table
        String[] columns = {
                "ID", "Food Name", "Meals", "Category", "Area",
                "Expiry Time", "Donor", "Receiver", "Status"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Prevent direct typing in table cells
            }
        };

        donationTable = new JTable(tableModel);
        donationTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        donationTable.setRowHeight(26);
        donationTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));

        JScrollPane scrollPane = new JScrollPane(donationTable);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom Action Buttons (role-specific)
        add(createButtonPanel(), BorderLayout.SOUTH);

        refreshTable();
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout(10, 5));
        topPanel.setBackground(new Color(248, 249, 245));

        JLabel title = new JLabel(
                currentUser.getRole().equalsIgnoreCase("Donor")
                        ? "My Food Donations"
                        : "Available & Claimed Donations"
        );
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(new Color(45, 45, 45));
        topPanel.add(title, BorderLayout.WEST);

        // Show search/filter bar only for Receivers
        if (currentUser.getRole().equalsIgnoreCase("Receiver")) {
            JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            searchPanel.setBackground(new Color(248, 249, 245));

            searchFoodField = new JTextField(12);
            filterAreaField = new JTextField(10);

            JButton searchBtn = createStyledButton("Search");
            JButton resetBtn = createStyledButton("Reset");

            searchBtn.addActionListener(e -> handleSearch());
            resetBtn.addActionListener(e -> {
                searchFoodField.setText("");
                filterAreaField.setText("");
                refreshTable();
            });

            searchPanel.add(new JLabel("Food:"));
            searchPanel.add(searchFoodField);
            searchPanel.add(new JLabel("Area:"));
            searchPanel.add(filterAreaField);
            searchPanel.add(searchBtn);
            searchPanel.add(resetBtn);

            topPanel.add(searchPanel, BorderLayout.EAST);
        }

        return topPanel;
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buttonPanel.setBackground(new Color(248, 249, 245));

        if (currentUser.getRole().equalsIgnoreCase("Donor")) {
            JButton addBtn = createStyledButton("Add Donation");
            JButton editBtn = createStyledButton("Edit Selected");
            JButton deleteBtn = createStyledButton("Delete Selected");

            addBtn.addActionListener(e -> handleAddDonation());
            editBtn.addActionListener(e -> handleEditDonation());
            deleteBtn.addActionListener(e -> handleDeleteDonation());

            buttonPanel.add(addBtn);
            buttonPanel.add(editBtn);
            buttonPanel.add(deleteBtn);
        } else {
            JButton claimBtn = createStyledButton("Claim Selected");
            JButton collectBtn = createStyledButton("Confirm Collection");
            JButton refreshBtn = createStyledButton("Refresh");

            claimBtn.addActionListener(e -> handleClaimDonation());
            collectBtn.addActionListener(e -> handleConfirmCollection());
            refreshBtn.addActionListener(e -> refreshTable());

            buttonPanel.add(claimBtn);
            buttonPanel.add(collectBtn);
            buttonPanel.add(refreshBtn);
        }

        return buttonPanel;
    }

    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(46, 107, 62));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        return btn;
    }

    // Load rows into the JTable based on role
    public void refreshTable() {
        ArrayList<Donation> list;
        if (currentUser.getRole().equalsIgnoreCase("Donor")) {
            list = donationService.getDonationsByDonor(currentUser.getUsername());
        } else {
            // Receivers see all Available donations + their own Claimed/Collected donations
            list = new ArrayList<>();
            for (Donation d : donationService.getAllDonations()) {
                if (d.getStatus().equalsIgnoreCase("Available")
                        || d.getReceiverUsername().equalsIgnoreCase(currentUser.getUsername())) {
                    list.add(d);
                }
            }
        }
        populateTable(list);
    }

    private void populateTable(ArrayList<Donation> list) {
        tableModel.setRowCount(0);
        for (Donation d : list) {
            tableModel.addRow(new Object[]{
                    d.getDonationId(),
                    d.getFoodName(),
                    d.getQuantity(),
                    d.getCategory(),
                    d.getArea(),
                    d.getExpiryDateTime().format(FORMATTER),
                    d.getDonorUsername(),
                    d.getReceiverUsername().isEmpty() ? "-" : d.getReceiverUsername(),
                    d.getStatus()
            });
        }
    }

    // --- DONOR ACTIONS ---
    private void handleAddDonation() {
        JTextField foodField = new JTextField();
        JTextField qtyField = new JTextField();
        JComboBox<String> categoryBox = new JComboBox<>(new String[]{"Veg", "Non-Veg"});
        JTextField areaField = new JTextField();
        JTextField expiryField = new JTextField(LocalDateTime.now().plusHours(4).format(FORMATTER));

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.add(new JLabel("Food Name:"));
        form.add(foodField);
        form.add(new JLabel("Quantity (meals):"));
        form.add(qtyField);
        form.add(new JLabel("Category:"));
        form.add(categoryBox);
        form.add(new JLabel("Area:"));
        form.add(areaField);
        form.add(new JLabel("Expiry (yyyy-MM-dd HH:mm):"));
        form.add(expiryField);

        int option = JOptionPane.showConfirmDialog(this, form, "Add Food Donation", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                int quantity = Integer.parseInt(qtyField.getText().trim());
                LocalDateTime expiry = LocalDateTime.parse(expiryField.getText().trim(), FORMATTER);
                donationService.addDonation(
                        foodField.getText(),
                        quantity,
                        (String) categoryBox.getSelectedItem(),
                        areaField.getText(),
                        expiry,
                        currentUser.getUsername()
                );
                refreshTable();
                JOptionPane.showMessageDialog(this, "Donation added successfully!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Quantity must be a valid number.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Use date format: yyyy-MM-dd HH:mm", "Date Error", JOptionPane.ERROR_MESSAGE);
            } catch (InvalidDonationException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleEditDonation() {
        int row = donationTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a donation to edit.");
            return;
        }

        String id = (String) tableModel.getValueAt(row, 0);
        Donation existing = donationService.findById(id);
        if (existing == null) return;

        JTextField foodField = new JTextField(existing.getFoodName());
        JTextField qtyField = new JTextField(String.valueOf(existing.getQuantity()));
        JComboBox<String> categoryBox = new JComboBox<>(new String[]{"Veg", "Non-Veg"});
        categoryBox.setSelectedItem(existing.getCategory());
        JTextField areaField = new JTextField(existing.getArea());
        JTextField expiryField = new JTextField(existing.getExpiryDateTime().format(FORMATTER));

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.add(new JLabel("Food Name:"));
        form.add(foodField);
        form.add(new JLabel("Quantity (meals):"));
        form.add(qtyField);
        form.add(new JLabel("Category:"));
        form.add(categoryBox);
        form.add(new JLabel("Area:"));
        form.add(areaField);
        form.add(new JLabel("Expiry (yyyy-MM-dd HH:mm):"));
        form.add(expiryField);

        int option = JOptionPane.showConfirmDialog(this, form, "Edit Donation " + id, JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                int quantity = Integer.parseInt(qtyField.getText().trim());
                LocalDateTime expiry = LocalDateTime.parse(expiryField.getText().trim(), FORMATTER);
                donationService.editDonation(
                        id,
                        currentUser.getUsername(),
                        foodField.getText(),
                        quantity,
                        (String) categoryBox.getSelectedItem(),
                        areaField.getText(),
                        expiry
                );
                refreshTable();
                JOptionPane.showMessageDialog(this, "Donation updated!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Quantity must be a valid number.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Use date format: yyyy-MM-dd HH:mm", "Date Error", JOptionPane.ERROR_MESSAGE);
            } catch (InvalidDonationException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleDeleteDonation() {
        int row = donationTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a donation to delete.");
            return;
        }

        String id = (String) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete donation " + id + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                donationService.deleteDonation(id, currentUser.getUsername());
                refreshTable();
                JOptionPane.showMessageDialog(this, "Donation deleted.");
            } catch (InvalidDonationException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // --- RECEIVER ACTIONS ---
    private void handleSearch() {
        String food = searchFoodField.getText().trim();
        String area = filterAreaField.getText().trim();

        ArrayList<Donation> results;
        if (area.isEmpty()) {
            // Calls overloaded method 1
            results = donationService.searchDonations(food);
        } else {
            // Calls overloaded method 2
            results = donationService.searchDonations(food, area);
        }
        populateTable(results);
    }

    private void handleClaimDonation() {
        int row = donationTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an Available donation to claim.");
            return;
        }

        String id = (String) tableModel.getValueAt(row, 0);
        try {
            donationService.claimDonation(id, currentUser.getUsername());
            refreshTable();
            JOptionPane.showMessageDialog(this, "Donation claimed! Click 'Confirm Collection' once picked up.");
        } catch (InvalidDonationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleConfirmCollection() {
        int row = donationTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select one of your Claimed donations.");
            return;
        }

        String id = (String) tableModel.getValueAt(row, 0);
        try {
            donationService.confirmCollection(id, currentUser.getUsername());
            refreshTable();
            JOptionPane.showMessageDialog(this, "Collection confirmed! Thank you for rescuing food.");
        } catch (InvalidDonationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}