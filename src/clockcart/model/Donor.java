package clockcart.model;

public class Donor extends User {

    public Donor(String username, String password) {
        // Calls the constructor of the parent class (User)
        super(username, password);
    }

    // Method Overriding: Provides Donor-specific role
    @Override
    public String getRole() {
        return "Donor";
    }
}