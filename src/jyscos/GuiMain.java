package jyscos;

import java.io.IOException;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Tasks 13 and 14: this is the entry point for the graphical version. Run this class to
 * log in and open the window. It reads and saves the same data files as the console version in
 * {@link Main}.
 *
 * Student number: 21327332
 */
public class GuiMain {

    /** This is the folder where the data files are kept (it is the same as the console version). */
    private static final String DATA_FOLDER = "data";

    /** This is how many times the user may get the password wrong before the program closes. */
    private static final int MAX_ATTEMPTS = 3;

    /**
     * This loads the saved data and opens the main window.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                startWindow();
            }
        });
    }

    /** This sets the look of the windows, then shows the main window. */
    private static void startWindow() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // If the system look can't be used then the normal Swing look is fine to use.
        }

        String username = logIn();
        if (username == null) {
            System.exit(0);
        }

        ProductManager productManager = new ProductManager();
        CustomerManager customerManager = new CustomerManager();
        OrderManager orderManager = new OrderManager();
        FileManager fileManager = new FileManager(DATA_FOLDER);

        try {
            int skipped = fileManager.loadAll(productManager, customerManager, orderManager);
            if (skipped > 0) {
                JOptionPane.showMessageDialog(null, skipped
                        + " line(s) in the data files could not be read and were skipped.",
                        "Warning", JOptionPane.WARNING_MESSAGE);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Could not read the saved data: " + e.getMessage(),
                    "Warning", JOptionPane.WARNING_MESSAGE);
        }

        MainWindow window = new MainWindow(productManager, customerManager, orderManager, fileManager);
        window.setTitle("Jyscos Stock Control - logged in as " + username);
    }

    /**
     * Task 14: this is the login step. The very first time there are no accounts, so
     * the user is asked to create one. After that they must log in, and they only get
     * a limited number of attempts.
     *
     * @return the username that logged in, or null if the user cancelled or ran
     *         out of attempts
     */
    private static String logIn() {
        UserManager users = new UserManager(DATA_FOLDER);
        try {
            users.load();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Could not read the user accounts: " + e.getMessage(),
                    "Login problem", JOptionPane.ERROR_MESSAGE);
            return null;
        }

        if (!users.hasUsers()) {
            return createFirstAccount(users);
        }

        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            LoginForm form = LoginForm.ask(null, false);
            if (form == null) {
                return null;
            }
            if (users.login(form.getUsername(), form.getPassword())) {
                return form.getUsername().toLowerCase();
            }
            int left = MAX_ATTEMPTS - attempt;
            String message = "Wrong username or password.";
            if (left > 0) {
                message += " You have " + left + " attempt(s) left.";
            } else {
                message += " Too many wrong attempts, so the program will close.";
            }
            JOptionPane.showMessageDialog(null, message, "Login failed", JOptionPane.WARNING_MESSAGE);
        }
        return null;
    }

    /** This asks for a username and password until a valid account is made or the user cancels. */
    private static String createFirstAccount(UserManager users) {
        JOptionPane.showMessageDialog(null,
                "Welcome! There are no accounts yet, so please create one.",
                "Jyscos", JOptionPane.INFORMATION_MESSAGE);
        while (true) {
            LoginForm form = LoginForm.ask(null, true);
            if (form == null) {
                return null;
            }
            if (!form.getPassword().equals(form.getConfirmPassword())) {
                JOptionPane.showMessageDialog(null, "The two passwords do not match.",
                        "Please check", JOptionPane.WARNING_MESSAGE);
                continue;
            }
            try {
                users.register(form.getUsername(), form.getPassword());
                users.save();
                return form.getUsername().toLowerCase();
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Please check",
                        JOptionPane.WARNING_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Could not save the account: " + e.getMessage(),
                        "Login problem", JOptionPane.ERROR_MESSAGE);
                return null;
            }
        }
    }
}
