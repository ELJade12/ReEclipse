package jyscos;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 * Task 13: this is the main window of the Jyscos Stock Control System. It has a File
 * menu (Save and Exit), a Help menu and one tab each for products, customers and
 * orders. The data is saved automatically when the window is closed.
 *
 * Student number: 21327332
 */
@SuppressWarnings("serial")
public class MainWindow extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;
    private static final String SAVE = "save";
    private static final String EXIT = "exit";
    private static final String ABOUT = "about";

    private ProductManager productManager;
    private CustomerManager customerManager;
    private OrderManager orderManager;
    private FileManager fileManager;

    private ProductPanel productPanel;
    private CustomerPanel customerPanel;
    private OrderPanel orderPanel;
    private JTabbedPane tabs;

    /**
     * This builds and shows the window.
     *
     * @param productManager  where the products are kept
     * @param customerManager where the customers are kept
     * @param orderManager    where the orders are kept
     * @param fileManager     used to save the data
     */
    public MainWindow(ProductManager productManager, CustomerManager customerManager,
            OrderManager orderManager, FileManager fileManager) {
        super("Jyscos Stock Control");
        this.productManager = productManager;
        this.customerManager = customerManager;
        this.orderManager = orderManager;
        this.fileManager = fileManager;

        setJMenuBar(makeMenuBar());

        productPanel = new ProductPanel(productManager);
        customerPanel = new CustomerPanel(customerManager);
        orderPanel = new OrderPanel(orderManager, productManager, customerManager);

        tabs = new JTabbedPane();
        tabs.addTab("Products", productPanel);
        tabs.addTab("Customers", customerPanel);
        tabs.addTab("Orders", orderPanel);
        // Orders change the stock, so the tables get redrawn every time a tab is opened.
        tabs.addChangeListener(new ChangeListener() {
            public void stateChanged(ChangeEvent e) {
                refreshAll();
            }
        });
        add(tabs);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitProgram();
            }
        });

        setSize(900, 550);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    /** @return the menu bar with the File and Help menus */
    private JMenuBar makeMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        fileMenu.add(makeItem("Save data", SAVE));
        fileMenu.add(makeItem("Save and exit", EXIT));
        menuBar.add(fileMenu);

        JMenu helpMenu = new JMenu("Help");
        helpMenu.add(makeItem("About", ABOUT));
        menuBar.add(helpMenu);
        return menuBar;
    }

    /**
     * This makes a menu item that tells this window when it is clicked.
     *
     * @param text the words on the menu item
     * @param command the command name used to tell the items apart
     * @return the new menu item
     */
    private JMenuItem makeItem(String text, String command) {
        JMenuItem item = new JMenuItem(text);
        item.setActionCommand(command);
        item.addActionListener(this);
        return item;
    }

    /** This redraws all three tables from the current data. */
    private void refreshAll() {
        productPanel.refresh();
        customerPanel.refresh();
        orderPanel.refresh();
    }

    /**
     * This saves everything to the data files.
     *
     * @return true if the save worked
     */
    private boolean saveData() {
        try {
            fileManager.saveAll(productManager, customerManager, orderManager);
            return true;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not save the data: " + e.getMessage(),
                    "Save failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    /** This saves and then closes the window. If saving fails the user can choose to stay. */
    private void exitProgram() {
        boolean saved = saveData();
        if (!saved) {
            int answer = JOptionPane.showConfirmDialog(this,
                    "The data could not be saved. Exit anyway?", "Exit", JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }
        dispose();
        System.exit(0);
    }

    /** This handles the Save, Save and exit and About menu items. */
    @Override
    public void actionPerformed(ActionEvent ae) {
        String command = ae.getActionCommand();
        if (command.equals(SAVE)) {
            if (saveData()) {
                JOptionPane.showMessageDialog(this, "All data saved to the '"
                        + fileManager.getFolder() + "' folder.", "Saved", JOptionPane.INFORMATION_MESSAGE);
            }
        } else if (command.equals(EXIT)) {
            exitProgram();
        } else if (command.equals(ABOUT)) {
            JOptionPane.showMessageDialog(this,
                    "Jyscos Stock Control System\nStudent number: 21327332", "About",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
