package jyscos;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * This is the screen layout that the Products, Customers and Orders tabs all share. It has a search
 * box at the top, a table in the middle and Add / Edit / Delete buttons at the
 * bottom. Each tab extends this class and only says what goes in the table rows and what
 * the buttons do. The first column of every table must be the record's id.
 *
 * Student number: 21327332
 */
@SuppressWarnings("serial")
public abstract class ListPanel extends JPanel implements ActionListener {

    private static final String SEARCH = "search";
    private static final String SHOW_ALL = "showall";
    private static final String ADD = "add";
    private static final String EDIT = "edit";
    private static final String DELETE = "delete";
    private static final String VIEW = "view";

    private DefaultTableModel model;
    private JTable table;
    private JTextField searchField;
    private JPanel searchPanel;
    private JLabel statusLabel;
    private String recordName;

    /**
     * This builds the panel. A subclass must call {@link #refresh()} at the end of its
     * own constructor, once its own fields are set.
     *
     * @param columnNames   the table column headings (the first is the id)
     * @param recordName    what one row is called, e.g. "product" (used in the status line)
     * @param hasViewButton true to add a View button
     */
    protected ListPanel(String[] columnNames, String recordName, boolean hasViewButton) {
        this.recordName = recordName;

        model = new DefaultTableModel(columnNames, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            // This gives the table the real type of each column, so clicking a header sorts the numbers properly.
            @Override
            public Class<?> getColumnClass(int column) {
                if (getRowCount() > 0 && getValueAt(0, column) != null) {
                    return getValueAt(0, column).getClass();
                }
                return Object.class;
            }
        };
        table = new JTable(model);
        table.setRowHeight(24);
        table.setIntercellSpacing(new Dimension(6, 1));
        table.getColumnModel().getColumn(0).setMaxWidth(70);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setDefaultRenderer(Double.class, new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void setValue(Object value) {
                setText(String.format("\u00A3%.2f", (Double) value));
                setHorizontalAlignment(RIGHT);
            }
        });

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top: search
        searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search:"));
        searchField = new JTextField(20);
        searchField.setActionCommand(SEARCH);
        searchField.addActionListener(this);
        searchPanel.add(searchField);
        searchPanel.add(makeButton("Search", SEARCH));
        searchPanel.add(makeButton("Show all", SHOW_ALL));
        add(searchPanel, BorderLayout.NORTH);

        // Middle: table
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Bottom: buttons and status
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        buttonPanel.add(makeButton("Add", ADD));
        buttonPanel.add(makeButton("Edit", EDIT));
        buttonPanel.add(makeButton("Delete", DELETE));
        if (hasViewButton) {
            buttonPanel.add(makeButton("View details", VIEW));
        }
        statusLabel = new JLabel(" ");
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(buttonPanel, BorderLayout.CENTER);
        bottom.add(statusLabel, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);
    }

    /**
     * This makes a button that tells this panel when it is clicked.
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

    // ----------------------------------------- what each tab has to supply

    /**
     * This adds a row to the table for every record that matches the search text,
     * by calling {@link #addRow(Object[])}.
     *
     * @param searchText the text typed in the search box (empty means show everything)
     */
    protected abstract void fillTable(String searchText);

    /** This asks the user for a new record and adds it. */
    protected abstract void addRecord();

    /**
     * This lets the user change a record.
     *
     * @param id the id of the selected record
     */
    protected abstract void editRecord(int id);

    /**
     * This deletes a record, after asking the user to confirm.
     *
     * @param id the id of the selected record
     */
    protected abstract void deleteRecord(int id);

    /**
     * This shows the full details of a record. It is only used by tabs that have a View button.
     *
     * @param id the id of the selected record
     */
    protected void viewRecord(int id) {
    }

    /**
     * This clears any extra filters a tab has added. It is called when "Show all" is clicked.
     * A tab that has its own filters overrides this.
     */
    protected void resetFilters() {
    }

    /**
     * This lets a tab add its own filter controls to the search bar. A control added
     * here should use the action command "search" so that changing it redraws the table.
     *
     * @param control the control to add
     */
    protected void addToSearchBar(java.awt.Component control) {
        searchPanel.add(control);
    }

    /** @return the command that makes the table redraw (for filter controls to use) */
    protected static String searchCommand() {
        return SEARCH;
    }

    // ------------------------------------------------------ shared helpers

    /** This rebuilds the table from the current data and the current search text. */
    public void refresh() {
        model.setRowCount(0);
        fillTable(searchField.getText().trim());
        statusLabel.setText(model.getRowCount() + " " + recordName + "(s) shown");
    }

    /**
     * This adds one row to the table.
     *
     * @param row the values for the row, in column order
     */
    protected void addRow(Object[] row) {
        model.addRow(row);
    }

    /**
     * This checks whether some text contains the search text, ignoring upper/lower case.
     *
     * @param text   the text to look in
     * @param search the text to look for (empty matches everything)
     * @return true if it matches
     */
    protected static boolean matches(String text, String search) {
        return search.isEmpty() || text.toLowerCase().contains(search.toLowerCase());
    }

    /** @return the id in the selected row, or -1 if no row is selected */
    protected int getSelectedId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return -1;
        }
        return (Integer) model.getValueAt(table.convertRowIndexToModel(row), 0);
    }

    /**
     * This shows an error message.
     *
     * @param message the text to show
     */
    protected void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Problem", JOptionPane.WARNING_MESSAGE);
    }

    /**
     * This shows an information message.
     *
     * @param message the text to show
     */
    protected void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Jyscos", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * This asks a yes / no question.
     *
     * @param question the question to ask
     * @return true if the user chose Yes
     */
    protected boolean confirm(String question) {
        int answer = JOptionPane.showConfirmDialog(this, question, "Please confirm",
                JOptionPane.YES_NO_OPTION);
        return answer == JOptionPane.YES_OPTION;
    }

    // ----------------------------------------------------- button clicks

    /** This handles the search box and every button, then redraws the table. */
    @Override
    public void actionPerformed(ActionEvent ae) {
        String command = ae.getActionCommand();

        if (command.equals(SEARCH)) {
            refresh();
        } else if (command.equals(SHOW_ALL)) {
            searchField.setText("");
            resetFilters();
            refresh();
        } else if (command.equals(ADD)) {
            addRecord();
            refresh();
        } else {
            int id = getSelectedId();
            if (id < 0) {
                showError("Please click a row in the table first.");
                return;
            }
            if (command.equals(EDIT)) {
                editRecord(id);
            } else if (command.equals(DELETE)) {
                deleteRecord(id);
            } else if (command.equals(VIEW)) {
                viewRecord(id);
            }
            refresh();
        }
    }
}
