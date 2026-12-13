# ClockCart – Food Rescue Network

ClockCart is a standalone Core Java desktop application that connects food donors (restaurants, hostels, caterers) with receivers (NGOs, volunteers). Donors post surplus meals with an expiry deadline, and receivers search, match by area, claim, and confirm pickup before the food spoils.

The application runs completely offline using Java Swing for the interface and plain-text file handling for local persistence.

---

## Features

### Role-Based Access
- **User Authentication:** Registration and login with duplicate-username checks and role assignment (`Donor` or `Receiver`).
- **Donor Workflow:**
  - Add new food donations with quantity, category, area, and expiry date/time.
  - Edit or delete own donations (editing is locked once a donation is `Claimed`).
  - View personal donation history and live statuses.
- **Receiver Workflow:**
  - View available donations and personal claimed/collected items.
  - Search donations by food name or by food name and area.
  - Prioritize listings using **Match Area** (sorts same-area donations to the top).
  - Claim available donations (prevents double-claiming) and confirm collection.

### Dashboard & Automation
- **Live Dashboard:** Displays summary counts for Total, Available, Claimed, Collected, and Expired donations.
- **Background Expiry Monitor:** A daemon thread checks every 10 seconds and automatically marks unclaimed `Available` donations past their expiry time as `Expired`, without altering `Claimed` or `Collected` records.
- **Local Persistence:** Automatically saves and loads user and donation data from `data/users.txt` and `data/donations.txt`.

---

## Tech Stack

- **Language:** Core Java (JDK 8+)
- **GUI:** Java Swing (`JFrame`, `JPanel`, `JTable`, `CardLayout`, `JOptionPane`)
- **Data Structures:** `ArrayList`
- **Storage:** Java File I/O (`BufferedReader`, `BufferedWriter`) with pipe-delimited (`|`) `.txt` files
- **Date & Time:** `java.time.LocalDateTime` and `DateTimeFormatter`
- **Concurrency:** `Runnable`, daemon `Thread`, and `synchronized` service methods

---

## Project Structure

```text
ClockCart/
├── build/                                  # Compiled .class files
├── data/
│   ├── users.txt                           # Stored user accounts (username|password|role)
│   └── donations.txt                       # Stored donation records
└── src/
    └── clockcart/
        ├── Main.java                       # Application entry point & thread startup
        ├── background/
        │   └── ExpiryMonitor.java          # Background thread for automatic expiry checks
        ├── exception/
        │   └── InvalidDonationException.java # Custom checked exception for validation
        ├── gui/
        │   ├── LoginFrame.java             # Login and registration window
        │   ├── MainFrame.java              # Main window with top nav and CardLayout
        │   ├── DashboardPanel.java         # Donation statistics overview
        │   └── DonationPanel.java          # Role-based donation table and action controls
        ├── model/
        │   ├── User.java                   # Base user class
        │   ├── Donor.java                  # Subclass overriding getRole() -> "Donor"
        │   ├── Receiver.java               # Subclass overriding getRole() -> "Receiver"
        │   └── Donation.java               # Donation entity model
        ├── service/
        │   ├── UserService.java            # Registration and login logic
        │   └── DonationService.java        # CRUD, search, area matching, claim/collect, expiry
        └── storage/
            └── FileManager.java            # File creation, reading, and writing