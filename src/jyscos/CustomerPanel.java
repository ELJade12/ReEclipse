package jyscos;

/**
 * The Customers tab: a table of customers with search, add, edit and delete.
 *
 * Student number: 21327332
 */
@SuppressWarnings("serial")
public class CustomerPanel extends ListPanel {

    private static final long serialVersionUID = 1L;

    private CustomerManager customerManager;

    /**
     * Creates the tab.
     *
     * @param customerManager where the customers are kept
     */
    public CustomerPanel(CustomerManager customerManager) {
        super(new String[] { "ID", "Name", "Email", "Phone" }, "customer", false);
        this.customerManager = customerManager;
        refresh();
    }

    @Override
    protected void fillTable(String searchText) {
        for (Customer c : customerManager.getAllCustomers()) {
            if (matches(c.getName(), searchText) || matches(c.getEmail(), searchText)) {
                addRow(new Object[] { c.getId(), c.getName(), c.getEmail(), c.getPhone() });
            }
        }
    }

    @Override
    protected void addRecord() {
        Customer customer = CustomerForm.ask(this, null, customerManager.getNextId());
        if (customer != null) {
            try {
                customerManager.addCustomer(customer);
            } catch (IllegalArgumentException e) {
                showError(e.getMessage());
            }
        }
    }

    @Override
    protected void editRecord(int id) {
        Customer existing = customerManager.findById(id);
        if (existing == null) {
            showError("That customer no longer exists.");
            return;
        }
        // The form has already checked the new details by building a whole new customer.
        Customer updated = CustomerForm.ask(this, existing, id);
        if (updated != null) {
            existing.setName(updated.getName());
            existing.setEmail(updated.getEmail());
            existing.setPhone(updated.getPhone());
        }
    }

    @Override
    protected void deleteRecord(int id) {
        Customer existing = customerManager.findById(id);
        if (existing != null && confirm("Delete " + existing.getName() + "?")) {
            customerManager.deleteCustomer(id);
        }
    }
}
