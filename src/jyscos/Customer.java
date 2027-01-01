package jyscos;

/**
 * This class stores the details of one Jyscos customer.
 * The fields are private, and they can only be changed through setters that check the new value.
 *
 * Student number: 21327332
 */
public class Customer {

    private int id;
    private String name;
    private String email;
    private String phone;

    /**
     * This creates a new customer.
     *
     * @param id    unique id for the customer
     * @param name  customer name (must not be empty)
     * @param email email address (must look like a valid email)
     * @param phone phone number (7 to 15 digits)
     * @throws IllegalArgumentException if any value is invalid
     */
    public Customer(int id, String name, String email, String phone) {
        this.id = id;
        setName(name);
        setEmail(email);
        setPhone(phone);
    }

    /** @return the customer's unique id */
    public int getId() {
        return id;
    }

    /** @return the customer's name */
    public String getName() {
        return name;
    }

    /** @return the customer's email address */
    public String getEmail() {
        return email;
    }

    /** @return the customer's phone number */
    public String getPhone() {
        return phone;
    }

    /**
     * This sets the name.
     *
     * @param name the new name (must not be null or blank)
     * @throws IllegalArgumentException if the name is empty
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        this.name = name.trim();
    }

    /**
     * This sets the email address.
     *
     * @param email the new email address
     * @throws IllegalArgumentException if it does not look like an email
     */
    public void setEmail(String email) {
        if (!InputHelper.isValidEmail(email)) {
            throw new IllegalArgumentException("That is not a valid email address.");
        }
        this.email = email;
    }

    /**
     * This sets the phone number.
     *
     * @param phone the new phone number
     * @throws IllegalArgumentException if it is not 7 to 15 digits
     */
    public void setPhone(String phone) {
        if (!InputHelper.isValidPhone(phone)) {
            throw new IllegalArgumentException("That is not a valid phone number.");
        }
        this.phone = phone;
    }

    /** @return a one-line description of the customer that is easy to read */
    @Override
    public String toString() {
        return "ID: " + id + " | " + name + " | Email: " + email + " | Phone: " + phone;
    }
}
