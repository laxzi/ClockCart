package clockcart.gui;

import clockcart.model.User;
import clockcart.service.DonationService;
import clockcart.service.UserService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private DashboardPanel dashboardPanel;
    private DonationPanel donationPanel;

    public MainFrame(User currentUser, UserService userService, DonationService donationService) {
        setTitle("ClockCart - Food Rescue Network");
        setSize(950, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Top Navigation Bar
        JPanel navBar = new JPanel(new BorderLayout());
        navBar.setBackground(new Color(46, 107, 62));
        navBar.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel userInfo = new JLabel("ClockCart  |  " + currentUser.getUsername() + " (" + currentUser.getRole() + ")");
        userInfo.setForeground(Color.WHITE);
        userInfo.setFont(new Font("SansSerif", Font.BOLD, 16));
        navBar.add(userInfo, BorderLayout.WEST);

        JPanel navButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        navButtons.setBackground(new Color(46, 107, 62));

        JButton dashboardBtn = createNavButton("Dashboard");
        JButton donationsBtn = createNavButton("Manage Donations");
        JButton logoutBtn = createNavButton("Logout");

        navButtons.add(dashboardBtn);
        navButtons.add(donationsBtn);
        navButtons.add(logoutBtn);
        navBar.add(navButtons, BorderLayout.EAST);

        add(navBar, BorderLayout.NORTH);

        // Center Content Area (switches between Dashboard and Manage Donations)
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        dashboardPanel = new DashboardPanel(donationService);
        donationPanel = new DonationPanel(donationService, currentUser);

        contentPanel.add(dashboardPanel, "DASHBOARD");
        contentPanel.add(donationPanel, "DONATIONS");
        add(contentPanel, BorderLayout.CENTER);

        // Navigation Button Actions
        dashboardBtn.addActionListener(e -> {
            dashboardPanel.refreshStats();
            cardLayout.show(contentPanel, "DASHBOARD");
        });

        donationsBtn.addActionListener(e -> {
            donationPanel.refreshTable();
            cardLayout.show(contentPanel, "DONATIONS");
        });

        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame(userService, donationService).setVisible(true);
        });
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(224, 240, 227));
        btn.setForeground(new Color(45, 45, 45));
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        return btn;
    }

    // Allows background thread (Stage 6) to refresh the UI safely
    public void refreshAllViews() {
        dashboardPanel.refreshStats();
        donationPanel.refreshTable();
    }
}