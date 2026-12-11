package libtrack.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import libtrack.model.Book;
import libtrack.model.Borrower;
import libtrack.model.Transaction;
import libtrack.store.LibraryDatabase;

/**
 * The lending desk. Borrowing marks a copy as Borrowed and opens a transaction;
 * returning closes that transaction and puts the copy back on the shelf.
 */
public class LendingPanel extends JPanel implements Refreshable {

    private final LibraryDatabase database;

    private final JTextField borrowBookId = UITheme.textField(12);
    private final JTextField studentId = UITheme.textField(12);
    private final JTextField studentName = UITheme.textField(12);
    private final JLabel borrowStatus = UITheme.caption(" ");

    private final JTextField returnBookId = UITheme.textField(12);
    private final JLabel returnStatus = UITheme.caption(" ");

    private final DefaultTableModel model;
    private final JTable table;

    public LendingPanel(LibraryDatabase database) {
        this.database = database;

        setLayout(new BorderLayout(0, 14));
        setBackground(UITheme.PAPER);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel forms = new JPanel(new GridLayout(1, 2, 14, 0));
        forms.setBackground(UITheme.PAPER);
        forms.add(buildBorrowCard());
        forms.add(buildReturnCard());
        add(forms, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{"Transaction", "Book ID", "Title", "Student ID", "Borrower", "Borrowed on"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        UITheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                returnBookId.setText(String.valueOf(model.getValueAt(row, 1)));
                describeLoan(String.valueOf(model.getValueAt(row, 1)));
            }
        });

        JPanel card = UITheme.card();
        card.add(UITheme.heading("Books currently out on loan"), BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        refresh();
    }

    private JPanel buildBorrowCard() {
        JPanel card = UITheme.card();
        card.add(UITheme.heading("Borrow a book"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.SURFACE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addField(form, gbc, 0, "Book ID", borrowBookId);
        addField(form, gbc, 1, "Student ID", studentId);
        addField(form, gbc, 2, "Borrower name", studentName);
        card.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setBackground(UITheme.SURFACE);
        JButton lookUp = UITheme.quietButton("Check availability");
        lookUp.addActionListener(e -> checkAvailability());
        JButton borrow = UITheme.primaryButton("Record borrowing");
        borrow.addActionListener(e -> recordBorrow());
        actions.add(borrow);
        actions.add(lookUp);

        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.setBackground(UITheme.SURFACE);
        south.add(actions, BorderLayout.NORTH);
        south.add(borrowStatus, BorderLayout.SOUTH);
        card.add(south, BorderLayout.SOUTH);

        studentId.addActionListener(e -> fillKnownBorrower());
        return card;
    }

    private JPanel buildReturnCard() {
        JPanel card = UITheme.card();
        card.add(UITheme.heading("Return a book"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.SURFACE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        addField(form, gbc, 0, "Book ID", returnBookId);

        JPanel hint = new JPanel(new BorderLayout());
        hint.setBackground(UITheme.SURFACE);
        hint.add(UITheme.caption("Pick a row below to fill this in automatically."), BorderLayout.WEST);

        JPanel centre = new JPanel(new BorderLayout(0, 8));
        centre.setBackground(UITheme.SURFACE);
        centre.add(form, BorderLayout.NORTH);
        centre.add(hint, BorderLayout.CENTER);
        card.add(centre, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setBackground(UITheme.SURFACE);
        JButton returnButton = UITheme.primaryButton("Record return");
        returnButton.addActionListener(e -> recordReturn());
        actions.add(returnButton);

        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.setBackground(UITheme.SURFACE);
        south.add(actions, BorderLayout.NORTH);
        south.add(returnStatus, BorderLayout.SOUTH);
        card.add(south, BorderLayout.SOUTH);
        return card;
    }

    private void addField(JPanel form, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        JLabel caption = new JLabel(label);
        caption.setFont(UITheme.BODY);
        caption.setForeground(UITheme.MUTED);
        form.add(caption, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(field, gbc);
    }

    /** Uses the HashMap index to recognise a returning borrower from the student ID. */
    private void fillKnownBorrower() {
        Borrower borrower = database.findBorrower(studentId.getText());
        if (borrower != null && studentName.getText().isBlank()) {
            studentName.setText(borrower.name());
            borrowStatus.setText("Borrower on file: " + borrower.name() + ".");
        }
    }

    private void checkAvailability() {
        Book book = database.findBook(borrowBookId.getText());
        if (book == null) {
            borrowStatus.setText("No book carries the ID " + borrowBookId.getText().trim() + ".");
            return;
        }
        if (book.isAvailable()) {
            borrowStatus.setText("\"" + book.getTitle() + "\" is on the shelf and can be lent out.");
        } else {
            Transaction open = database.findOpenTransaction(book.getBookId());
            String holder = open == null ? "another borrower" : open.getStudentName();
            borrowStatus.setText("\"" + book.getTitle() + "\" is out with " + holder + ".");
        }
    }

    private void recordBorrow() {
        try {
            Transaction transaction = database.borrowBook(borrowBookId.getText().trim(),
                    studentId.getText().trim(), studentName.getText().trim());
            borrowStatus.setText(transaction.getTransactionId() + " opened — \""
                    + transaction.getBookTitle() + "\" is now marked Borrowed.");
            borrowBookId.setText("");
            studentId.setText("");
            studentName.setText("");
            refresh();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Borrowing not recorded", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void recordReturn() {
        try {
            Transaction transaction = database.returnBook(returnBookId.getText().trim());
            returnStatus.setText("\"" + transaction.getBookTitle() + "\" returned on "
                    + transaction.getReturnDateText() + " and marked Available.");
            returnBookId.setText("");
            refresh();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Return not recorded", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void describeLoan(String bookId) {
        Transaction open = database.findOpenTransaction(bookId);
        if (open != null) {
            returnStatus.setText("Open since " + open.getBorrowDateText() + ", held by " + open.getStudentName() + ".");
        }
    }

    @Override
    public void refresh() {
        model.setRowCount(0);
        for (Transaction transaction : database.getOpenTransactions()) {
            model.addRow(new Object[]{
                    transaction.getTransactionId(),
                    transaction.getBookId(),
                    transaction.getBookTitle(),
                    transaction.getStudentId(),
                    transaction.getStudentName(),
                    transaction.getBorrowDateText()
            });
        }
    }
}
