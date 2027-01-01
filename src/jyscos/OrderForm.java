package jyscos;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

/**
 * This is the form used to make a new order or change an existing one. The user picks a
 * customer, then adds product lines one at a time. The form checks each line
 * against the stock that is available, but it does not change any stock itself.
 * That is done by {@link OrderService} once the order is placed.
 *
 * Student number: 21327332
 */
@SuppressWarnings("serial")
public class OrderForm extends JPanel implements ActionListener {

    private static final long serialVersionUID = 1L;
    private static final String ADD_LINE = "addline";
    private static final String REMOVE_LINE = "removeline";

    private ArrayList<Customer> customers;
    private ArrayList<Product> productList;
    private Order existing;
    private ArrayList<OrderItem> basket = new ArrayList<OrderItem>();

    private JComboBox<String> customerBox;
    private JComboBox<String> productBox;
    private JTextField quantityField;
    private DefaultListModel<String> basketModel;
    private JList<String> basketList;
    private JLabel totalLabel;

    /**
     * This creates the form.
     *
     * @param customerManager where the customers to choose from are kept
     * @param productManager  where the products to choose from are kept
     * @param existing        the order to change, or null to make a new one
     */
    public OrderForm(CustomerManager customerManager, ProductManager productManager, Order existing) {
        this.existing = existing;
        customers = new ArrayList<Customer>(customerManager.getAllCustomers());
        productList = new ArrayList<Product>(productManager.getAllProducts());

        customerBox = new JComboBox<String>();
        for (Customer c : customers) {
            customerBox.addItem(c.getId() + " - " + c.getName());
        }
        productBox = new JComboBox<String>();
        for (Product p : productList) {
            productBox.addItem(p.getId() + " - " + p.getName()
                    + String.format(" (GBP %.2f, %d in stock)", p.getPrice(), p.getQuantity()));
        }
        quantityField = new JTextField("1", 4);
        basketModel = new DefaultListModel<String>();
        basketList = new JList<String>(basketModel);
        totalLabel = new JLabel();

        if (existing != null) {
            for (int i = 0; i < customers.size(); i++) {
                if (customers.get(i).getId() == existing.getCustomerId()) {
                    customerBox.setSelectedIndex(i);
                }
            }
            for (OrderItem item : existing.getItems()) {
                basket.add(new OrderItem(item.getProductId(), item.getProductName(),
                        item.getUnitPrice(), item.getQuantity()));
            }
        }

        // Top: customer
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Customer:"));
        top.add(customerBox);

        // Middle: the lines in the order
        JScrollPane scroll = new JScrollPane(basketList);
        scroll.setPreferredSize(new Dimension(520, 150));
        JPanel middle = new JPanel(new BorderLayout(4, 4));
        middle.add(new JLabel("Products in this order:"), BorderLayout.NORTH);
        middle.add(scroll, BorderLayout.CENTER);
        middle.add(totalLabel, BorderLayout.SOUTH);

        // Bottom: add a line
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(new JLabel("Product:"));
        bottom.add(productBox);
        bottom.add(new JLabel("Quantity:"));
        bottom.add(quantityField);
        bottom.add(makeButton("Add to order", ADD_LINE));
        bottom.add(makeButton("Remove selected", REMOVE_LINE));

        setLayout(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        add(top, BorderLayout.NORTH);
        add(middle, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        showBasket();
    }

    /**
     * This makes a button that tells this form when it is clicked.
     *
     * @param text the words on the button
     * @param command the command name used to tell the buttons apart
     * @return the new button
     */
    private JButton makeButton(String text, String command) {
        JButton button = new JButton(text);
        button.setActionCommand(command);
        button.addActionListener(this);
        return button;
    }

    /** This redraws the list of lines and the total. */
    private void showBasket() {
        basketModel.clear();
        double total = 0;
        for (OrderItem item : basket) {
            basketModel.addElement(item.toString());
            total += item.getTotal();
        }
        totalLabel.setText(String.format("Total: GBP %.2f", total));
    }

    /** @return the quantity of a product that is already in the basket */
    private int basketQuantity(int productId) {
        for (OrderItem item : basket) {
            if (item.getProductId() == productId) {
                return item.getQuantity();
            }
        }
        return 0;
    }

    /** @return how many of a product can still be added to this order */
    private int availableFor(Product product) {
        int available = product.getQuantity();
        if (existing != null) {
            OrderItem old = existing.findItem(product.getId());
            if (old != null) {
                available += old.getQuantity();
            }
        }
        return available - basketQuantity(product.getId());
    }

    /** This handles the Add line and Remove line buttons. */
    @Override
    public void actionPerformed(ActionEvent ae) {
        if (ae.getActionCommand().equals(ADD_LINE)) {
            addLine();
        } else if (ae.getActionCommand().equals(REMOVE_LINE)) {
            int index = basketList.getSelectedIndex();
            if (index < 0) {
                warn("Click a line in the list first.");
            } else {
                basket.remove(index);
                showBasket();
            }
        }
    }

    /** This checks the chosen product and quantity and adds them to the basket, or shows a warning. */
    private void addLine() {
        int productIndex = productBox.getSelectedIndex();
        if (productIndex < 0) {
            warn("There are no products to add.");
            return;
        }
        int quantity;
        try {
            quantity = Integer.parseInt(quantityField.getText().trim());
        } catch (NumberFormatException e) {
            warn("Quantity must be a whole number.");
            return;
        }
        if (quantity <= 0) {
            warn("Quantity must be at least 1.");
            return;
        }
        Product product = productList.get(productIndex);
        int available = availableFor(product);
        if (quantity > available) {
            warn("Only " + available + " of " + product.getName() + " can still be added.");
            return;
        }

        boolean found = false;
        for (OrderItem item : basket) {
            if (item.getProductId() == product.getId()) {
                item.setQuantity(item.getQuantity() + quantity);
                found = true;
            }
        }
        if (!found) {
            basket.add(new OrderItem(product.getId(), product.getName(), product.getPrice(), quantity));
        }
        showBasket();
    }

    /**
     * This shows a warning pop-up.
     *
     * @param message the text to show
     */
    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    /** @return the customer chosen in the form, or null if there are no customers */
    public Customer getSelectedCustomer() {
        int index = customerBox.getSelectedIndex();
        if (index < 0) {
            return null;
        }
        return customers.get(index);
    }

    /** @return a copy of the product lines in the form */
    public ArrayList<OrderItem> getItems() {
        return new ArrayList<OrderItem>(basket);
    }

    /**
     * This shows the form in a pop-up and keeps asking until the order has at least one
     * product or the user cancels.
     *
     * @param parent          the component the pop-up appears over
     * @param customerManager where the customers are kept
     * @param productManager  where the products are kept
     * @param existing        the order being changed, or null to make a new one
     * @return the filled-in form, or null if the user cancelled
     */
    public static OrderForm ask(Component parent, CustomerManager customerManager,
            ProductManager productManager, Order existing) {
        OrderForm form = new OrderForm(customerManager, productManager, existing);
        String title = (existing == null) ? "New order" : "Edit order " + existing.getId();
        while (true) {
            int result = JOptionPane.showConfirmDialog(parent, form, title,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return null;
            }
            if (!form.basket.isEmpty()) {
                return form;
            }
            JOptionPane.showMessageDialog(parent, "An order needs at least one product.",
                    "Please check the form", JOptionPane.WARNING_MESSAGE);
        }
    }
}
