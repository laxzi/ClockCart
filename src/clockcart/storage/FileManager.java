package clockcart.storage;

import clockcart.model.Donation;
import clockcart.model.Donor;
import clockcart.model.Receiver;
import clockcart.model.User;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class FileManager {
    private static final String DATA_DIR = "data";
    private static final String USERS_FILE = "data/users.txt";
    private static final String DONATIONS_FILE = "data/donations.txt";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public FileManager() {
        ensureFilesExist();
    }
    // Automatically creates the data/ folder and text files if they do not exist
    private void ensureFilesExist() {
        try {
            File dir = new File(DATA_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            File usersFile = new File(USERS_FILE);
            if (!usersFile.exists()) {
                usersFile.createNewFile();
            }

            File donationsFile = new File(DONATIONS_FILE);
            if (!donationsFile.exists()) {
                donationsFile.createNewFile();
            }
        } catch (IOException e) {
            System.out.println("Error creating data files: " + e.getMessage());
        }
    }

    // Save all users to data/users.txt
    public void saveUsers(ArrayList<User> users) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(USERS_FILE))) {
            for (User user : users) {
                String line = user.getUsername() + "|" + user.getPassword() + "|" + user.getRole();
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving users: " + e.getMessage());
        }
    }

    // Load all users from data/users.txt
    public ArrayList<User> loadUsers() {
        ArrayList<User> users = new ArrayList<>();
        File file = new File(USERS_FILE);

        if (!file.exists()) {
            return users;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                if (parts.length == 3) {
                    String username = parts[0];
                    String password = parts[1];
                    String role = parts[2];

                    if (role.equalsIgnoreCase("Donor")) {
                        users.add(new Donor(username, password));
                    } else if (role.equalsIgnoreCase("Receiver")) {
                        users.add(new Receiver(username, password));
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading users: " + e.getMessage());
        }

        return users;
    }

    // Save all donations to data/donations.txt
    public void saveDonations(ArrayList<Donation> donations) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DONATIONS_FILE))) {
            for (Donation d : donations) {
                String line = d.getDonationId() + "|"
                        + d.getFoodName() + "|"
                        + d.getQuantity() + "|"
                        + d.getCategory() + "|"
                        + d.getArea() + "|"
                        + d.getExpiryDateTime().format(FORMATTER) + "|"
                        + d.getDonorUsername() + "|"
                        + d.getReceiverUsername() + "|"
                        + d.getStatus();
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving donations: " + e.getMessage());
        }
    }

    // Load all donations from data/donations.txt
    public ArrayList<Donation> loadDonations() {
        ArrayList<Donation> donations = new ArrayList<>();
        File file = new File(DONATIONS_FILE);

        if (!file.exists()) {
            return donations;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                if (parts.length == 9) {
                    String id = parts[0];
                    String foodName = parts[1];
                    int quantity = Integer.parseInt(parts[2]);
                    String category = parts[3];
                    String area = parts[4];
                    LocalDateTime expiry = LocalDateTime.parse(parts[5], FORMATTER);
                    String donorUsername = parts[6];
                    String receiverUsername = parts[7];
                    String status = parts[8];

                    donations.add(new Donation(id, foodName, quantity, category, area,
                            expiry, donorUsername, receiverUsername, status));
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading donations: " + e.getMessage());
        }

        return donations;
    }
}