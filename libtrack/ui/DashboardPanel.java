package libtrack.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import libtrack.model.Transaction;
import libtrack.model.User;
import libtrack.store.LibraryDatabase;

/** Opening screen: collection totals plus the latest lending activity. */
public class DashboardPanel extends JPanel implements Refreshable {

    private final LibraryDatabase database;
    private final User user;
    private final JPanel tileRow = new JPanel(new GridLayout(1, 3, 14, 0));
    private final DefaultTableModel model;

    public DashboardPanel(LibraryDatabase database, User user) {
        this.database = database;
        this.user = user;

        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.PAPER);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        tileRow.setBackground(UITheme.PAPER);
        add(tileRow, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{"Transaction", "Book", "Borrower", "Borrowed", "Returned", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(5).setCellRenderer(UITheme.statusRenderer());

        JPanel card = UITheme.card();
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.SURFACE);
        header.add(UITheme.heading("Recent lending activity"), BorderLayout.WEST);
        header.add(UITheme.caption(greeting()), BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        refresh();
    }

    private String greeting() {
        return "Signed in as " + user.displayName() + " (" + user.role().getLabel() + ")";
    }

    @Override
    public void refresh() {
        tileRow.removeAll();
        tileRow.add(UITheme.statTile(String.valueOf(database.getTotalBooks()), "Books in the collection", UITheme.ACCENT));
        tileRow.add(UITheme.statTile(String.valueOf(database.getAvailableCount()), "On the shelf now", UITheme.AVAILABLE));
        tileRow.add(UITheme.statTile(String.valueOf(database.getBorrowedCount()), "Currently borrowed", UITheme.BORROWED));
        tileRow.revalidate();
        tileRow.repaint();

        model.setRowCount(0);
        List<Transaction> recent = database.getRecentTransactions(8);
        for (Transaction transaction : recent) {
            model.addRow(new Object[]{
                    transaction.getTransactionId(),
                    transaction.getBookTitle(),
                    transaction.getStudentName(),
                    transaction.getBorrowDateText(),
                    transaction.getReturnDateText(),
                    transaction.getStatus()
            });
        }
    }
}
