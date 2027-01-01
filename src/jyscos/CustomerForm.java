package jyscos;

import java.awt.Component;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * This is the form used to add a new customer or edit an existing one.
 *
 * Student number: 21327332
 */
@SuppressWarnings("serial")
public class CustomerForm extends JPanel {

    private static final long serialVersionUID = 1L;

    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;

    /**
     * This creates the form.
     *
     * @param existing the customer to edit, or null to add a new one
     */
    public CustomerForm(Customer existing) {
        setLayout(new GridLayout(3, 2, 8, 8));
        setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        nameField = new JTextField(20);
        emailField = new JTextField(20);
        phoneField = new JTextField(20);
        if (existing != null) {
            nameField.setText(existing.getName());
            emailField.setText(existing.getEmail());
            phoneField.setText(existing.getPhone());
        }

        add(new JLabel("Name:"));
        add(nameField);
        add(new JLabel("Email:"));
        add(emailField);
        add(new JLabel("Phone (digits only):"));
        add(phoneField);
    }

    /**
     * This builds a customer from what is typed in the form.
     *
     * @param id the id the customer should have
     * @return the new customer
     * @throws IllegalArgumentException with a readable message if anything is not valid
     */
    public Customer build(int id) {
        return new Customer(id, nameField.getText(), emailField.getText().trim(),
                phoneField.getText().trim());
    }

    /**
     * This shows the form in a pop-up and keeps asking until the details are valid or
     * the user cancels.
     *
     * @param parent   the component the pop-up appears over
     * @param existing the customer being edited, or null to add a new one
     * @param id       the id for the customer
     * @return the customer described by the form, or null if the user cancelled
     */
    public static Customer ask(Component parent, Customer existing, int id) {
        CustomerForm form = new CustomerForm(existing);
        String title = (existing == null) ? "Add a customer" : "Edit customer " + id;
        while (true) {
            int result = JOptionPane.showConfirmDialog(parent, form, title,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return null;
            }
            try {
                return form.build(id);
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(parent, e.getMessage(), "Please check the form",
                        JOptionPane.WARNING_MESSAGE);
            }
        }
    }
}
