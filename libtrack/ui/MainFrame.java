package libtrack.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import libtrack.model.User;
import libtrack.store.LibraryDatabase;

/** The main LibTrack window. Which tabs appear depends on who signed in. */
public class MainFrame extends JFrame {

    private final LibraryDatabase database;
    private final User user;
    private final JTabbedPane tabs = new JTabbedPane();

    public MainFrame(LibraryDatabase database, User user) {
        this.database = database;
        this.user = user;

        setTitle("LibTrack — UNO-Recoletos Library, College of Information Technology");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 700);
        setMinimumSize(new java.awt.Dimension(960, 600));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.PAPER);
        root.add(buildHeader(), BorderLayout.NORTH);

        tabs.setFont(UITheme.BODY_BOLD);
        tabs.setBackground(UITheme.PAPER);
        tabs.addTab("Dashboard", new DashboardPanel(database, user));
        tabs.addTab("Book inventory", new BooksPanel(database, user));
        if (user.isStaff()) {
            tabs.addTab("Borrow and return", new LendingPanel(database));
        }
        tabs.addTab("Borrowing history", new HistoryPanel(database));
        tabs.addChangeListener(e -> {
            Component selected = tabs.getSelectedComponent();
            if (selected instanceof Refreshable refreshable) {
                refreshable.refresh();
            }
        });

        root.add(tabs, BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);
        setContentPane(root);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.INK);
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 2));
        titles.setBackground(UITheme.INK);

        JLabel title = new JLabel("LibTrack");
        title.setFont(UITheme.TITLE);
        title.setForeground(java.awt.Color.WHITE);

        JLabel subtitle = new JLabel("Book lending and inventory management for CIT students");
        subtitle.setFont(UITheme.SMALL);
        subtitle.setForeground(new java.awt.Color(0xB6, 0xC6, 0xD6));

        titles.add(title);
        titles.add(subtitle);
        header.add(titles, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setBackground(UITheme.INK);

        JLabel who = new JLabel(user.displayName() + "  ·  " + user.role().getLabel());
        who.setFont(UITheme.BODY);
        who.setForeground(new java.awt.Color(0xD8, 0xE3, 0xEE));
        right.add(who);

        JButton signOut = UITheme.quietButton("Sign out");
        signOut.addActionListener(e -> signOut());
        right.add(signOut);

        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 6));
        bar.setBackground(UITheme.PAPER);
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.LINE));
        bar.add(UITheme.caption("Records held in ArrayLists, indexed by HashMap · "
                + "search: linear search with case-insensitive matching · sort: insertion sort"));
        return bar;
    }

    private void signOut() {
        dispose();
        LoginFrame login = new LoginFrame(database);
        login.setVisible(true);
    }
}
