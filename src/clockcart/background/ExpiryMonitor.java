package clockcart.background;

import clockcart.service.DonationService;

public class ExpiryMonitor implements Runnable {
    private DonationService donationService;
    private volatile boolean running = true;

    public ExpiryMonitor(DonationService donationService) {
        this.donationService = donationService;
    }

    public void stopMonitoring() {
        running = false;
    }

    @Override
    public void run() {
        while (running) {
            try {
                boolean updated = donationService.markExpiredDonations();
                if (updated) {
                    System.out.println("[ExpiryMonitor] Expired unclaimed donation(s) updated.");
                }
                Thread.sleep(10000);
            } catch (InterruptedException e) {
                running = false;
                Thread.currentThread().interrupt();
            }
        }
    }
}