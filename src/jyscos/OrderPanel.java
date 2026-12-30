package jyscos;

import javax.swing.JOptionPane;

/**
 * The Orders tab: a table of orders with search, add, edit, delete and a way to
 * see the full details of one order. Stock changes are handled by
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
     * Creates the tab.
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

    @Override
    protected void fillTable(String searchText) {
        for (Order o : orderManager.getAllOrders()) {
            if (matches(o.getCustomerName(), searchText) || matches(o.getDate(), searchText)) {
                addRow(new Object[] { o.getId(), o.getDate(), o.getCustomerName(),
                        o.getItems().size(), o.getTotal() });
            }
        }
    }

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
        // Keep the name that was on the order unless a different customer was chosen.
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

    @Override
    protected void deleteRecord(int id) {
        if (confirm("Delete order " + id + "? The stock will be put back.")) {
            orderService.deleteOrder(id);
        }
    }

    @Override
    protected void viewRecord(int id) {
        Order order = orderManager.findById(id);
        if (order != null) {
            JOptionPane.showMessageDialog(this, order.getDetails(), "Order " + id,
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
