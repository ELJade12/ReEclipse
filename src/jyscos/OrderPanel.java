package jyscos;

import javax.swing.JOptionPane;

/**
 * This is the Orders tab. It has a table of orders with search, add, edit, delete and a way to
 * see the full details of one order. The stock changes are handled by
 * {@link OrderService}.
 *
 * Student number: 21327332
 */
@SuppressWarnings("serial")
public class OrderPanel extends ListPanel {

    private static final long serialVersionUID = 1L;

    private OrderManager orderManager;
    private ProductManager productManager;
    private CustomerManager customerManager;
    private OrderService orderService;

    /**
     * This creates the tab.
     *
     * @param orderManager    where the orders are kept
     * @param productManager  where the products are kept
     * @param customerManager where the customers are kept
     */
    public OrderPanel(OrderManager orderManager, ProductManager productManager,
            CustomerManager customerManager) {
        super(new String[] { "ID", "Date", "Customer", "Products", "Total" }, "order", true);
        this.orderManager = orderManager;
        this.productManager = productManager;
        this.customerManager = customerManager;
        this.orderService = new OrderService(orderManager, productManager);
        refresh();
    }

    /** This fills the table with the orders whose customer name or date matches the search text. */
    @Override
    protected void fillTable(String searchText) {
        for (Order o : orderManager.getAllOrders()) {
            if (matches(o.getCustomerName(), searchText) || matches(o.getDate(), searchText)) {
                addRow(new Object[] { o.getId(), o.getDate(), o.getCustomerName(),
                        o.getItems().size(), o.getTotal() });
            }
        }
    }

    /** This asks for a new order and places it, which takes the stock out. */
    @Override
    protected void addRecord() {
        if (customerManager.isEmpty() || productManager.isEmpty()) {
            showError("You need at least one customer and one product before you can make an order.");
            return;
        }
        OrderForm form = OrderForm.ask(this, customerManager, productManager, null);
        if (form == null) {
            return;
        }
        Customer customer = form.getSelectedCustomer();
        Order order = new Order(orderManager.getNextId(), customer.getId(), customer.getName(),
                OrderService.todayAsText());
        for (OrderItem item : form.getItems()) {
            order.addItem(item);
        }
        try {
            orderService.placeOrder(order);
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    /** This asks for changes to the chosen order and updates it, and the stock is adjusted. */
    @Override
    protected void editRecord(int id) {
        Order order = orderManager.findById(id);
        if (order == null) {
            showError("That order no longer exists.");
            return;
        }
        if (customerManager.isEmpty()) {
            showError("There are no customers to choose from.");
            return;
        }
        OrderForm form = OrderForm.ask(this, customerManager, productManager, order);
        if (form == null) {
            return;
        }
        Customer customer = form.getSelectedCustomer();
        // This keeps the name that was on the order, unless a different customer was chosen.
        String name = customer.getName();
        if (customer.getId() == order.getCustomerId()) {
            name = order.getCustomerName();
        }
        try {
            orderService.updateOrder(order, customer.getId(), name, form.getItems());
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    /** This deletes the chosen order after the user confirms, and puts its stock back. */
    @Override
    protected void deleteRecord(int id) {
        if (confirm("Delete order " + id + "? The stock will be put back.")) {
            orderService.deleteOrder(id);
        }
    }

    /** This shows the full details of the chosen order in a pop-up. */
    @Override
    protected void viewRecord(int id) {
        Order order = orderManager.findById(id);
        if (order != null) {
            JOptionPane.showMessageDialog(this, order.getDetails(), "Order " + id,
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
