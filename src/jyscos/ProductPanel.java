package jyscos;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;

/**
 * This is the Products tab. It has a table of products with search, a type filter, a low-stock
 * filter, add, edit and delete.
 *
 * Student number: 21327332
 */
@SuppressWarnings("serial")
public class ProductPanel extends ListPanel {

    private static final long serialVersionUID = 1L;

    private static final String ALL_TYPES = "All types";
    /** A product with this many or fewer in stock counts as low stock. */
    private static final int LOW_STOCK = 5;

    private ProductManager productManager;
    private JComboBox<String> typeFilter;
    private JCheckBox lowStockBox;

    /**
     * This creates the tab.
     *
     * @param productManager where the products are kept
     */
    public ProductPanel(ProductManager productManager) {
        super(new String[] { "ID", "Type", "Name", "Price", "In stock", "Expiry / Temp C / Vol ml" },
                "product", false);
        this.productManager = productManager;

        // These are the extra filters, placed next to the search box. The "search" command redraws the table.
        typeFilter = new JComboBox<String>(new String[] { ALL_TYPES, Product.FRESH, Product.FROZEN, Product.DRINK });
        typeFilter.setActionCommand(searchCommand());
        typeFilter.addActionListener(this);
        lowStockBox = new JCheckBox("Low stock only (" + LOW_STOCK + " or fewer)");
        lowStockBox.setActionCommand(searchCommand());
        lowStockBox.addActionListener(this);
        addToSearchBar(new JLabel("Type:"));
        addToSearchBar(typeFilter);
        addToSearchBar(lowStockBox);
        refresh();
    }

    /** This fills the table with the products that match the search text and both filters. */
    @Override
    protected void fillTable(String searchText) {
        String type = (String) typeFilter.getSelectedItem();
        for (Product p : productManager.getAllProducts()) {
            if (!type.equals(ALL_TYPES) && !p.getType().equals(type)) {
                continue;
            }
            if (lowStockBox.isSelected() && p.getQuantity() > LOW_STOCK) {
                continue;
            }
            if (matches(p.getName(), searchText) || matches(p.getType(), searchText)) {
                addRow(new Object[] { p.getId(), p.getType(), p.getName(), p.getPrice(),
                        p.getQuantity(), p.getExtraDetail() });
            }
        }
    }

    /** This puts the type filter back to all types and clears the low stock tick box. */
    @Override
    protected void resetFilters() {
        typeFilter.setSelectedItem(ALL_TYPES);
        lowStockBox.setSelected(false);
    }

    /** This asks for the details of a new product and adds it to the list. */
    @Override
    protected void addRecord() {
        Product product = ProductForm.ask(this, null, productManager.getNextId());
        if (product != null) {
            try {
                productManager.addProduct(product);
            } catch (IllegalArgumentException e) {
                showError(e.getMessage());
            }
        }
    }

    /** This asks for new details for the chosen product and replaces it. */
    @Override
    protected void editRecord(int id) {
        Product existing = productManager.findById(id);
        if (existing == null) {
            showError("That product no longer exists.");
            return;
        }
        Product updated = ProductForm.ask(this, existing, id);
        if (updated != null) {
            productManager.replaceProduct(updated);
        }
    }

    /** This deletes the chosen product after the user confirms. */
    @Override
    protected void deleteRecord(int id) {
        Product existing = productManager.findById(id);
        if (existing != null && confirm("Delete " + existing.getName() + "?")) {
            productManager.deleteProduct(id);
        }
    }
}
