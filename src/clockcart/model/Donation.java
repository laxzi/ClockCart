package clockcart.model;

import java.time.LocalDateTime;

public class Donation {
    private String donationId;
    private String foodName;
    private int quantity; // Number of meals
    private String category; // "Veg" or "Non-Veg"
    private String area;
    private LocalDateTime expiryDateTime;
    private String donorUsername;
    private String receiverUsername; // Empty ("") if not yet claimed
    private String status; // "Available", "Claimed", "Collected", "Expired"

    public Donation(String donationId, String foodName, int quantity, String category,
                    String area, LocalDateTime expiryDateTime, String donorUsername,
                    String receiverUsername, String status) {
        this.donationId = donationId;
        this.foodName = foodName;
        this.quantity = quantity;
        this.category = category;
        this.area = area;
        this.expiryDateTime = expiryDateTime;
        this.donorUsername = donorUsername;
        this.receiverUsername = receiverUsername;
        this.status = status;
    }

    // Getters and Setters (Encapsulation)
    public String getDonationId() {
        return donationId;
    }

    public void setDonationId(String donationId) {
        this.donationId = donationId;
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public LocalDateTime getExpiryDateTime() {
        return expiryDateTime;
    }

    public void setExpiryDateTime(LocalDateTime expiryDateTime) {
        this.expiryDateTime = expiryDateTime;
    }

    public String getDonorUsername() {
        return donorUsername;
    }

    public void setDonorUsername(String donorUsername) {
        this.donorUsername = donorUsername;
    }

    public String getReceiverUsername() {
        return receiverUsername;
    }

    public void setReceiverUsername(String receiverUsername) {
        this.receiverUsername = receiverUsername;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}