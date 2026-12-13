package clockcart.gui;

import clockcart.service.DonationService;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;

public class DashboardPanel extends JPanel {
    private DonationService donationService;

    private JLabel totalValue;
    private JLabel availableValue;
    private JLabel claimedValue;
    private JLabel collectedValue;
    private JLabel expiredValue;

    public DashboardPanel(DonationService donationService) {
        this.donationService = donationService;
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(248, 249, 245));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel heading = new JLabel("Donation Dashboard");
        heading.setFont(new Font("SansSerif", Font.BOLD, 22));
        heading.setForeground(new Color(45, 45, 45));
        add(heading, BorderLayout.NORTH);

        JPanel cardsPanel = new JPanel(new GridLayout(2, 3, 20, 20));
        cardsPanel.setBackground(new Color(248, 249, 245));

        totalValue = createStatCard(cardsPanel, "Total Donations", new Color(46, 107, 62));
        availableValue = createStatCard(cardsPanel, "Available Donations", new Color(46, 125, 50));
        claimedValue = createStatCard(cardsPanel, "Claimed Donations", new Color(180, 120, 20));
        collectedValue = createStatCard(cardsPanel, "Collected Donations", new Color(30, 100, 140));
        expiredValue = createStatCard(cardsPanel, "Expired Donations", new Color(170, 55, 55));

        add(cardsPanel, BorderLayout.CENTER);
        refreshStats();
    }

    private JLabel createStatCard(JPanel parent, String title, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(5, 10));
        card.setBackground(new Color(224, 240, 227));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accentColor, 2),
                BorderFactory.createEmptyBorder(20, 15, 20, 15)
        ));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        titleLabel.setForeground(new Color(45, 45, 45));

        JLabel valueLabel = new JLabel("0", SwingConstants.CENTER);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 34));
        valueLabel.setForeground(accentColor);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        parent.add(card);

        return valueLabel;
    }

    public void refreshStats() {
        totalValue.setText(String.valueOf(donationService.getTotalCount()));
        availableValue.setText(String.valueOf(donationService.getCountByStatus("Available")));
        claimedValue.setText(String.valueOf(donationService.getCountByStatus("Claimed")));
        collectedValue.setText(String.valueOf(donationService.getCountByStatus("Collected")));
        expiredValue.setText(String.valueOf(donationService.getCountByStatus("Expired")));
    }
}