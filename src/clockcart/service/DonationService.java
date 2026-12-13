package clockcart.service;

import clockcart.exception.InvalidDonationException;
import clockcart.model.Donation;
import clockcart.storage.FileManager;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class DonationService {
    private ArrayList<Donation> donations;
    private FileManager fileManager;

    public DonationService(FileManager fileManager) {
        this.fileManager = fileManager;
        this.donations = fileManager.loadDonations();
    }

    // Generate a unique ID like DON-101, DON-102, etc.
    private String generateDonationId() {
        int maxNum = 100;
        for (Donation d : donations) {
            String id = d.getDonationId();
            if (id.startsWith("DON-")) {
                try {
                    int num = Integer.parseInt(id.substring(4));
                    if (num > maxNum) {
                        maxNum = num;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return "DON-" + (maxNum + 1);
    }

    // Validate donation details before adding or editing
    private void validateDonation(String foodName, int quantity, String category,
                                  String area, LocalDateTime expiryDateTime) throws InvalidDonationException {
        if (foodName == null || foodName.trim().isEmpty()) {
            throw new InvalidDonationException("Food name cannot be empty.");
        }
        if (foodName.contains("|") || area.contains("|")) {
            throw new InvalidDonationException("Fields cannot contain the '|' character.");
        }
        if (quantity <= 0) {
            throw new InvalidDonationException("Quantity must be greater than 0 meals.");
        }
        if (category == null || (!category.equalsIgnoreCase("Veg") && !category.equalsIgnoreCase("Non-Veg"))) {
            throw new InvalidDonationException("Category must be Veg or Non-Veg.");
        }
        if (area == null || area.trim().isEmpty()) {
            throw new InvalidDonationException("Area cannot be empty.");
        }
        if (expiryDateTime == null || expiryDateTime.isBefore(LocalDateTime.now())) {
            throw new InvalidDonationException("Expiry date and time must be in the future.");
        }
    }

    // 1. ADD DONATION (Donor)
    public synchronized Donation addDonation(String foodName, int quantity, String category,
                                             String area, LocalDateTime expiryDateTime,
                                             String donorUsername) throws InvalidDonationException {
        validateDonation(foodName, quantity, category, area, expiryDateTime);

        String id = generateDonationId();
        Donation donation = new Donation(
                id,
                foodName.trim(),
                quantity,
                category,
                area.trim(),
                expiryDateTime,
                donorUsername,
                "",
                "Available"
        );

        donations.add(donation);
        fileManager.saveDonations(donations);
        return donation;
    }

    // 2. VIEW ALL DONATIONS
    public synchronized ArrayList<Donation> getAllDonations() {
        return new ArrayList<>(donations);
    }

    // 3. VIEW DONATIONS BY A SPECIFIC DONOR
    public synchronized ArrayList<Donation> getDonationsByDonor(String donorUsername) {
        ArrayList<Donation> result = new ArrayList<>();
        for (Donation d : donations) {
            if (d.getDonorUsername().equalsIgnoreCase(donorUsername)) {
                result.add(d);
            }
        }
        return result;
    }

    // 4. VIEW AVAILABLE DONATIONS (Receiver)
    public synchronized ArrayList<Donation> getAvailableDonations() {
        ArrayList<Donation> result = new ArrayList<>();
        for (Donation d : donations) {
            if (d.getStatus().equalsIgnoreCase("Available")) {
                result.add(d);
            }
        }
        return result;
    }

    // 5. EDIT DONATION (Donor - only their own Available donations)
    public synchronized void editDonation(String donationId, String donorUsername, String foodName,
                                          int quantity, String category, String area,
                                          LocalDateTime expiryDateTime) throws InvalidDonationException {
        validateDonation(foodName, quantity, category, area, expiryDateTime);

        Donation target = findById(donationId);
        if (target == null) {
            throw new InvalidDonationException("Donation not found.");
        }
        if (!target.getDonorUsername().equalsIgnoreCase(donorUsername)) {
            throw new InvalidDonationException("You can only edit your own donations.");
        }
        if (!target.getStatus().equalsIgnoreCase("Available")) {
            throw new InvalidDonationException("Only Available donations can be edited.");
        }

        target.setFoodName(foodName.trim());
        target.setQuantity(quantity);
        target.setCategory(category);
        target.setArea(area.trim());
        target.setExpiryDateTime(expiryDateTime);

        fileManager.saveDonations(donations);
    }

    // 6. DELETE DONATION (Donor - only their own donations)
    public synchronized void deleteDonation(String donationId, String donorUsername) throws InvalidDonationException {
        Donation target = findById(donationId);
        if (target == null) {
            throw new InvalidDonationException("Donation not found.");
        }
        if (!target.getDonorUsername().equalsIgnoreCase(donorUsername)) {
            throw new InvalidDonationException("You can only delete your own donations.");
        }

        donations.remove(target);
        fileManager.saveDonations(donations);
    }

    // 7. SEARCH - METHOD OVERLOADING (1): Search available donations by food name
    public synchronized ArrayList<Donation> searchDonations(String foodName) {
        ArrayList<Donation> result = new ArrayList<>();
        String query = (foodName == null) ? "" : foodName.trim().toLowerCase();

        for (Donation d : donations) {
            if (d.getStatus().equalsIgnoreCase("Available")
                    && d.getFoodName().toLowerCase().contains(query)) {
                result.add(d);
            }
        }
        return result;
    }

    // 8. SEARCH - METHOD OVERLOADING (2): Search available donations by food name AND area
    public synchronized ArrayList<Donation> searchDonations(String foodName, String area) {
        ArrayList<Donation> result = new ArrayList<>();
        String foodQuery = (foodName == null) ? "" : foodName.trim().toLowerCase();
        String areaQuery = (area == null) ? "" : area.trim().toLowerCase();

        for (Donation d : donations) {
            boolean isAvailable = d.getStatus().equalsIgnoreCase("Available");
            boolean matchesFood = foodQuery.isEmpty() || d.getFoodName().toLowerCase().contains(foodQuery);
            boolean matchesArea = areaQuery.isEmpty() || d.getArea().toLowerCase().contains(areaQuery);

            if (isAvailable && matchesFood && matchesArea) {
                result.add(d);
            }
        }
        return result;
    }

    // 9. CLAIM DONATION (Receiver)
    public synchronized void claimDonation(String donationId, String receiverUsername) throws InvalidDonationException {
        Donation target = findById(donationId);
        if (target == null) {
            throw new InvalidDonationException("Donation not found.");
        }
        if (!target.getStatus().equalsIgnoreCase("Available")) {
            throw new InvalidDonationException("This donation is no longer available to claim.");
        }

        target.setStatus("Claimed");
        target.setReceiverUsername(receiverUsername);
        fileManager.saveDonations(donations);
    }

    // 10. CONFIRM COLLECTION (Receiver)
    public synchronized void confirmCollection(String donationId, String receiverUsername) throws InvalidDonationException {
        Donation target = findById(donationId);
        if (target == null) {
            throw new InvalidDonationException("Donation not found.");
        }
        if (!target.getStatus().equalsIgnoreCase("Claimed")) {
            throw new InvalidDonationException("Only Claimed donations can be marked as Collected.");
        }
        if (!target.getReceiverUsername().equalsIgnoreCase(receiverUsername)) {
            throw new InvalidDonationException("You can only confirm collection for donations you claimed.");
        }

        target.setStatus("Collected");
        fileManager.saveDonations(donations);
    }

    // Helper: Find a donation by ID
    public synchronized Donation findById(String donationId) {
        for (Donation d : donations) {
            if (d.getDonationId().equalsIgnoreCase(donationId)) {
                return d;
            }
        }
        return null;
    }

    // Dashboard Statistics helpers
    public synchronized int getTotalCount() {
        return donations.size();
    }

    public synchronized int getCountByStatus(String status) {
        int count = 0;
        for (Donation d : donations) {
            if (d.getStatus().equalsIgnoreCase(status)) {
                count++;
            }
        }
        return count;
    }
    // EXPIRY CHECK (Called by background ExpiryMonitor thread)
    // Only expires "Available" donations; never expires "Claimed" or "Collected"
    public synchronized boolean markExpiredDonations() {
        boolean changed = false;
        LocalDateTime now = LocalDateTime.now();

        for (Donation d : donations) {
            if (d.getStatus().equalsIgnoreCase("Available") && d.getExpiryDateTime().isBefore(now)) {
                d.setStatus("Expired");
                changed = true;
            }
        }

        if (changed) {
            fileManager.saveDonations(donations);
        }
        return changed;
    }
}