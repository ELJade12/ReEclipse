package jyscos;

import java.awt.Component;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * The form for logging in, or (the first time the program runs) for creating
 * the first account. The create version has an extra "confirm password" box.
 *
 * Student number: 21327332
 */
@SuppressWarnings("serial")
public class LoginForm extends JPanel {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmField;

    /**
     * Creates the form.
     *
     * @param createMode true to ask for the password twice (creating an account)
     */
    public LoginForm(boolean createMode) {
        setLayout(new GridLayout(createMode ? 3 : 2, 2, 8, 8));
        setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        usernameField = new JTextField(15);
        passwordField = new JPasswordField(15);
        add(new JLabel("Username:"));
        add(usernameField);
        add(new JLabel("Password:"));
        add(passwordField);
        if (createMode) {
            confirmField = new JPasswordField(15);
            add(new JLabel("Confirm password:"));
            add(confirmField);
        }
    }

    /** @return the username typed in */
    public String getUsername() {
        return usernameField.getText().trim();
    }

    /** @return the password typed in */
    public String getPassword() {
        return new String(passwordField.getPassword());
    }

    /** @return the confirmation password, or an empty text if this is a login form */
    public String getConfirmPassword() {
        if (confirmField == null) {
            return "";
        }
        return new String(confirmField.getPassword());
    }

    /**
     * Shows the form in a pop-up.
     *
     * @param parent     the component the pop-up appears over (null for the screen centre)
     * @param createMode true to create an account, false to log in
     * @return the form with what the user typed, or null if they cancelled
     */
    public static LoginForm ask(Component parent, boolean createMode) {
        LoginForm form = new LoginForm(createMode);
        String title = createMode ? "Create your account" : "Jyscos login";
        int result = JOptionPane.showConfirmDialog(parent, form, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return null;
        }
        return form;
    }
}
