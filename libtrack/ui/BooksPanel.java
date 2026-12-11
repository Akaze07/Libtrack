package libtrack.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import libtrack.algo.SearchAlgorithms;
import libtrack.algo.SortAlgorithms;
import libtrack.model.Book;
import libtrack.model.User;
import libtrack.store.LibraryDatabase;

/**
 * The inventory screen. Students get a read-only view; staff can add, edit and
 * delete records. Searching uses linear search, ordering uses insertion sort.
 */
public class BooksPanel extends JPanel implements Refreshable {

    private final LibraryDatabase database;
    private final boolean staffAccess;

    private final JTextField searchField = UITheme.textField(18);
    private final JComboBox<String> fieldBox = new JComboBox<>(new String[]{
            SearchAlgorithms.FIELD_ALL,
            SearchAlgorithms.FIELD_ID,
            SearchAlgorithms.FIELD_TITLE,
            SearchAlgorithms.FIELD_AUTHOR,
            SearchAlgorithms.FIELD_CATEGORY
    });
    private final JComboBox<String> sortBox = new JComboBox<>(new String[]{
            SortAlgorithms.KEY_TITLE,
            SortAlgorithms.KEY_ID,
            SortAlgorithms.KEY_AUTHOR,
            SortAlgorithms.KEY_CATEGORY,
            SortAlgorithms.KEY_AVAILABILITY
    });

    private final DefaultTableModel model;
    private final JTable table;
    private final JLabel resultLabel = UITheme.caption(" ");

    public BooksPanel(LibraryDatabase database, User user) {
        this.database = database;
        this.staffAccess = user.isStaff();

        setLayout(new BorderLayout(0, 14));
        setBackground(UITheme.PAPER);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        model = new DefaultTableModel(new String[]{"Book ID", "Title", "Author", "Category", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(260);
        table.getColumnModel().getColumn(4).setCellRenderer(UITheme.statusRenderer());

        JPanel card = UITheme.card();
        card.add(buildToolbar(), BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        card.add(buildFooter(), BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);

        refresh();
    }

    private JPanel buildToolbar() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        row.setBackground(UITheme.SURFACE);

        row.add(UITheme.heading("Book inventory"));
        row.add(javax.swing.Box.createHorizontalStrut(12));
        row.add(UITheme.caption("Find"));
        row.add(searchField);
        row.add(fieldBox);

        JButton search = UITheme.primaryButton("Search");
        search.addActionListener(e -> applyView());
        row.add(search);

        JButton clear = UITheme.quietButton("Clear");
        clear.addActionListener(e -> {
            searchField.setText("");
            fieldBox.setSelectedIndex(0);
            applyView();
        });
        row.add(clear);

        row.add(javax.swing.Box.createHorizontalStrut(12));
        row.add(UITheme.caption("Sort by"));
        row.add(sortBox);

        searchField.addActionListener(e -> applyView());
        sortBox.addActionListener(e -> applyView());
        fieldBox.addActionListener(e -> applyView());
        return row;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(UITheme.SURFACE);
        footer.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        footer.add(resultLabel, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setBackground(UITheme.SURFACE);

        if (staffAccess) {
            JButton add = UITheme.primaryButton("Add book");
            add.addActionListener(e -> addBook());
            JButton edit = UITheme.quietButton("Edit selected");
            edit.addActionListener(e -> editSelected());
            JButton delete = UITheme.quietButton("Delete selected");
            delete.addActionListener(e -> deleteSelected());
            actions.add(add);
            actions.add(edit);
            actions.add(delete);
        } else {
            actions.add(UITheme.caption("Student accounts can search and view availability."));
        }
        footer.add(actions, BorderLayout.EAST);
        return footer;
    }

    /** Linear search first, then insertion sort on whatever survived the search. */
    private void applyView() {
        String query = searchField.getText();
        String field = (String) fieldBox.getSelectedItem();
        String sortKey = (String) sortBox.getSelectedItem();

        ArrayList<Book> matches = SearchAlgorithms.searchBooks(database.getBooks(), query, field);
        ArrayList<Book> ordered = SortAlgorithms.sortBooks(matches, sortKey);

        model.setRowCount(0);
        for (Book book : ordered) {
            model.addRow(new Object[]{
                    book.getBookId(), book.getTitle(), book.getAuthor(), book.getCategory(), book.getStatus()
            });
        }

        if (ordered.isEmpty()) {
            resultLabel.setText("No book matches \"" + query.trim() + "\". Try a shorter word or search all fields.");
        } else {
            resultLabel.setText(ordered.size() + " of " + database.getTotalBooks()
                    + " records shown, sorted by " + sortKey.toLowerCase() + ".");
        }
    }

    private String selectedBookId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a book in the table first.",
                    "No book selected", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return String.valueOf(model.getValueAt(row, 0));
    }

    private void addBook() {
        JTextField id = UITheme.textField(14);
        JTextField title = UITheme.textField(14);
        JTextField author = UITheme.textField(14);
        JTextField category = UITheme.textField(14);

        JPanel form = form(id, title, author, category);
        int choice = JOptionPane.showConfirmDialog(this, form, "Add a book",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }
        if (id.getText().isBlank() || title.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Book ID and title are required.",
                    "Missing details", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            database.addBook(new Book(id.getText().trim(), title.getText().trim(),
                    author.getText().trim(), category.getText().trim(), true));
            applyView();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Book not added", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void editSelected() {
        String bookId = selectedBookId();
        if (bookId == null) {
            return;
        }
        Book book = database.findBook(bookId);
        if (book == null) {
            return;
        }

        JTextField id = UITheme.textField(14);
        id.setText(book.getBookId());
        id.setEditable(false);
        JTextField title = UITheme.textField(14);
        title.setText(book.getTitle());
        JTextField author = UITheme.textField(14);
        author.setText(book.getAuthor());
        JTextField category = UITheme.textField(14);
        category.setText(book.getCategory());

        int choice = JOptionPane.showConfirmDialog(this, form(id, title, author, category),
                "Edit " + book.getBookId(), JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            database.updateBook(book.getBookId(), title.getText().trim(),
                    author.getText().trim(), category.getText().trim());
            applyView();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Book not updated", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void deleteSelected() {
        String bookId = selectedBookId();
        if (bookId == null) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Remove " + bookId + " from the inventory?", "Delete book",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            database.deleteBook(bookId);
            applyView();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Book not deleted", JOptionPane.WARNING_MESSAGE);
        }
    }

    private JPanel form(JTextField id, JTextField title, JTextField author, JTextField category) {
        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        form.add(new JLabel("Book ID"));
        form.add(id);
        form.add(new JLabel("Title"));
        form.add(title);
        form.add(new JLabel("Author"));
        form.add(author);
        form.add(new JLabel("Category"));
        form.add(category);
        return form;
    }

    @Override
    public void refresh() {
        applyView();
    }
}
