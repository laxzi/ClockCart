package clockcart.model;

public class Receiver extends User {

    public Receiver(String username, String password) {
        // Calls the constructor of the parent class (User)
        super(username, password);
    }

    // Method Overriding: Provides Receiver-specific role
    @Override
    public String getRole() {
        return "Receiver";
    }
}