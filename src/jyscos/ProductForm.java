package jyscos;

import java.awt.Component;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * This is the form used to add a new product or edit an existing one. The label of the
 * last field changes to match the chosen product type. When editing, the type
 * cannot be changed.
 *
 * Student number: 21327332
 */
@SuppressWarnings("serial")
public class ProductForm extends JPanel implements ActionListener {

    private static final long serialVersionUID = 1L;
    private static final String[] TYPES = { Product.FRESH, Product.FROZEN, Product.DRINK };

    private JComboBox<String> typeBox;
    private JTextField nameField;
    private JTextField priceField;
    private JTextField quantityField;
    private JTextField extraField;
    private JLabel extraLabel;

    /**
     * This creates the form.
     *
     * @param existing the product to edit, or null to add a new one
     */
    public ProductForm(Product existing) {
        setLayout(new GridLayout(5, 2, 8, 8));
        setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        typeBox = new JComboBox<String>(TYPES);
        nameField = new JTextField(20);
        priceField = new JTextField(20);
        quantityField = new JTextField(20);
        extraField = new JTextField(20);
        extraLabel = new JLabel();

        if (existing != null) {
            typeBox.setSelectedItem(existing.getType());
            typeBox.setEnabled(false);
            nameField.setText(existing.getName());
            priceField.setText(String.valueOf(existing.getPrice()));
            quantityField.setText(String.valueOf(existing.getQuantity()));
            extraField.setText(existing.getExtraDetail());
        }
        typeBox.addActionListener(this);
        updateExtraLabel();

        add(new JLabel("Type:"));
        add(typeBox);
        add(new JLabel("Name:"));
        add(nameField);
        add(new JLabel("Price in pounds:"));
        add(priceField);
        add(new JLabel("Number in stock:"));
        add(quantityField);
        add(extraLabel);
        add(extraField);
    }

    /** This changes the label of the extra field to match the chosen product type. */
    private void updateExtraLabel() {
        String type = (String) typeBox.getSelectedItem();
        if (type.equals(Product.FRESH)) {
            extraLabel.setText("Expiry date (dd/mm/yyyy):");
        } else if (type.equals(Product.FROZEN)) {
            extraLabel.setText("Storage temp in C (-50 to 0):");
        } else {
            extraLabel.setText("Volume in ml:");
        }
    }

    /** This updates the extra label when a different type is chosen. */
    @Override
    public void actionPerformed(ActionEvent ae) {
        updateExtraLabel();
    }

    /**
     * This builds a product from what is typed in the form.
     *
     * @param id the id the product should have
     * @return the new product
     * @throws IllegalArgumentException with a readable message if anything is not valid
     */
    public Product build(int id) {
        String name = nameField.getText();
        double price = toDouble(priceField.getText(), "Price");
        int quantity = toInt(quantityField.getText(), "Number in stock");
        String extra = extraField.getText().trim();
        String type = (String) typeBox.getSelectedItem();

        if (type.equals(Product.FRESH)) {
            return new FreshProduct(id, name, price, quantity, extra);
        } else if (type.equals(Product.FROZEN)) {
            return new FrozenProduct(id, name, price, quantity, toDouble(extra, "Storage temperature"));
        }
        return new DrinkProduct(id, name, price, quantity, toInt(extra, "Volume"));
    }

    /**
     * This turns typed text into a number.
     *
     * @param text the text typed by the user
     * @param fieldName the name of the field, used in the error message
     * @return the number
     * @throws IllegalArgumentException if the text is not a real number
     */
    private static double toDouble(String text, String fieldName) {
        try {
            double value = Double.parseDouble(text.trim());
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                throw new NumberFormatException();
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a number.");
        }
    }

    /**
     * This turns typed text into a whole number.
     *
     * @param text the text typed by the user
     * @param fieldName the name of the field, used in the error message
     * @return the whole number
     * @throws IllegalArgumentException if the text is not a whole number
     */
    private static int toInt(String text, String fieldName) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a whole number.");
        }
    }

    /**
     * This shows the form in a pop-up and keeps asking until the details are valid or
     * the user cancels.
     *
     * @param parent   the component the pop-up appears over
     * @param existing the product being edited, or null to add a new one
     * @param id       the id for the product
     * @return the product described by the form, or null if the user cancelled
     */
    public static Product ask(Component parent, Product existing, int id) {
        ProductForm form = new ProductForm(existing);
        String title = (existing == null) ? "Add a product" : "Edit product " + id;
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
