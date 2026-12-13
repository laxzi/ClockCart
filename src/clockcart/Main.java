package clockcart;

import clockcart.background.ExpiryMonitor;
import clockcart.gui.LoginFrame;
import clockcart.service.DonationService;
import clockcart.service.UserService;
import clockcart.storage.FileManager;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        FileManager fileManager = new FileManager();
        UserService userService = new UserService(fileManager);
        DonationService donationService = new DonationService(fileManager);

        // Start background expiry monitor thread
        ExpiryMonitor expiryMonitor = new ExpiryMonitor(donationService);
        Thread monitorThread = new Thread(expiryMonitor);
        monitorThread.setDaemon(true);
        monitorThread.start();

        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame(userService, donationService);
            loginFrame.setVisible(true);
        });
    }
}