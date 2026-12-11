package libtrack.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import libtrack.algo.SearchAlgorithms;
import libtrack.algo.SortAlgorithms;
import libtrack.model.Transaction;
import libtrack.store.LibraryDatabase;

/** Full borrowing history: every past and current loan, filterable and searchable. */
public class HistoryPanel extends JPanel implements Refreshable {

    private static final String ALL = "All transactions";
    private static final String OPEN = "Still borrowed";
    private static final String CLOSED = "Returned";

    private final LibraryDatabase database;
    private final JTextField searchField = UITheme.textField(18);
    private final JComboBox<String> statusBox = new JComboBox<>(new String[]{ALL, OPEN, CLOSED});
    private final JLabel resultLabel = UITheme.caption(" ");
    private final DefaultTableModel model;

    public HistoryPanel(LibraryDatabase database) {
        this.database = database;

        setLayout(new BorderLayout(0, 14));
        setBackground(UITheme.PAPER);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        model = new DefaultTableModel(new String[]{
                "Transaction", "Book ID", "Title", "Student ID", "Borrower", "Borrowed", "Returned", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(7).setCellRenderer(UITheme.statusRenderer());

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        toolbar.setBackground(UITheme.SURFACE);
        toolbar.add(UITheme.heading("Borrowing history"));
        toolbar.add(javax.swing.Box.createHorizontalStrut(12));
        toolbar.add(UITheme.caption("Find a book, borrower or student ID"));
        toolbar.add(searchField);
        toolbar.add(statusBox);

        JButton search = UITheme.primaryButton("Search");
        search.addActionListener(e -> applyView());
        toolbar.add(search);

        JButton clear = UITheme.quietButton("Clear");
        clear.addActionListener(e -> {
            searchField.setText("");
            statusBox.setSelectedItem(ALL);
            applyView();
        });
        toolbar.add(clear);

        searchField.addActionListener(e -> applyView());
        statusBox.addActionListener(e -> applyView());

        JPanel card = UITheme.card();
        card.add(toolbar, BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(UITheme.SURFACE);
        footer.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        footer.add(resultLabel, BorderLayout.WEST);
        card.add(footer, BorderLayout.SOUTH);

        add(card, BorderLayout.CENTER);
        refresh();
    }

    private void applyView() {
        ArrayList<Transaction> matches =
                SearchAlgorithms.searchTransactions(database.getTransactions(), searchField.getText());

        String status = (String) statusBox.getSelectedItem();
        ArrayList<Transaction> filtered = new ArrayList<>();
        for (Transaction transaction : matches) {
            boolean keep = ALL.equals(status)
                    || (OPEN.equals(status) && transaction.isOpen())
                    || (CLOSED.equals(status) && !transaction.isOpen());
            if (keep) {
                filtered.add(transaction);
            }
        }

        ArrayList<Transaction> ordered = SortAlgorithms.sortTransactionsNewestFirst(filtered);
        model.setRowCount(0);
        for (Transaction transaction : ordered) {
            model.addRow(new Object[]{
                    transaction.getTransactionId(),
                    transaction.getBookId(),
                    transaction.getBookTitle(),
                    transaction.getStudentId(),
                    transaction.getStudentName(),
                    transaction.getBorrowDateText(),
                    transaction.getReturnDateText(),
                    transaction.getStatus()
            });
        }

        if (ordered.isEmpty()) {
            resultLabel.setText("Nothing in the log matches that yet.");
        } else {
            resultLabel.setText(ordered.size() + " transaction record(s), newest first.");
        }
    }

    @Override
    public void refresh() {
        applyView();
    }
}
