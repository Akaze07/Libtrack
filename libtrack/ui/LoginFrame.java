package libtrack.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import libtrack.model.User;
import libtrack.store.LibraryDatabase;

/** Sign-in screen. Staff accounts unlock lending and record management. */
public class LoginFrame extends JFrame {

    private final LibraryDatabase database;
    private final JTextField username = UITheme.textField(16);
    private final JPasswordField password = new JPasswordField(16);
    private final JLabel message = new JLabel(" ");

    public LoginFrame(LibraryDatabase database) {
        this.database = database;

        setTitle("LibTrack — Sign in");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(760, 440);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.add(buildBrandPanel(), BorderLayout.WEST);
        root.add(buildFormPanel(), BorderLayout.CENTER);
        setContentPane(root);
        getRootPane().setDefaultButton(null);
    }

    private JPanel buildBrandPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(UITheme.INK);
        panel.setPreferredSize(new Dimension(300, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(48, 32, 32, 32));

        JLabel title = new JLabel("LibTrack");
        title.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 34));
        title.setForeground(Color.WHITE);

        JLabel line = new JLabel("<html><br>Library book lending and inventory management "
                + "for CIT students of the University of Negros Occidental–Recoletos.</html>");
        line.setFont(UITheme.BODY);
        line.setForeground(new Color(0xB6, 0xC6, 0xD6));

        JLabel foot = new JLabel("<html><br><br>Data Structures and Algorithms · K-23</html>");
        foot.setFont(UITheme.SMALL);
        foot.setForeground(new Color(0x8C, 0xA1, 0xB6));

        panel.add(title);
        panel.add(line);
        panel.add(foot);
        return panel;
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.insets = new Insets(4, 0, 4, 0);

        JLabel heading = new JLabel("Sign in to continue");
        heading.setFont(UITheme.TITLE);
        heading.setForeground(UITheme.INK);

        password.setFont(UITheme.BODY);
        password.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.LINE),
                BorderFactory.createEmptyBorder(7, 9, 7, 9)));

        message.setFont(UITheme.SMALL);
        message.setForeground(UITheme.BORROWED);

        JButton signIn = UITheme.primaryButton("Sign in");
        signIn.addActionListener(e -> attemptLogin());
        getRootPane().setDefaultButton(signIn);
        username.addActionListener(e -> attemptLogin());
        password.addActionListener(e -> attemptLogin());

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttonRow.setBackground(Color.WHITE);
        buttonRow.add(signIn);

        JLabel hint = new JLabel("<html><br>Demo accounts<br>"
                + "staff — admin / admin123<br>"
                + "student — student / student123</html>");
        hint.setFont(UITheme.SMALL);
        hint.setForeground(UITheme.MUTED);
        hint.setHorizontalAlignment(SwingConstants.LEFT);

        gbc.gridy = 0;
        panel.add(heading, gbc);
        gbc.gridy = 1;
        panel.add(spacer(), gbc);
        gbc.gridy = 2;
        panel.add(UITheme.caption("Username"), gbc);
        gbc.gridy = 3;
        panel.add(username, gbc);
        gbc.gridy = 4;
        panel.add(UITheme.caption("Password"), gbc);
        gbc.gridy = 5;
        panel.add(password, gbc);
        gbc.gridy = 6;
        panel.add(message, gbc);
        gbc.gridy = 7;
        panel.add(buttonRow, gbc);
        gbc.gridy = 8;
        panel.add(hint, gbc);
        return panel;
    }

    private JLabel spacer() {
        JLabel label = new JLabel(" ");
        label.setFont(UITheme.SMALL);
        return label;
    }

    private void attemptLogin() {
        String name = username.getText();
        String pass = new String(password.getPassword());
        User user = database.authenticate(name, pass);

        if (user == null) {
            message.setText("That username and password do not match an account. Check both and try again.");
            password.setText("");
            return;
        }
        message.setText(" ");
        dispose();
        MainFrame frame = new MainFrame(database, user);
        frame.setVisible(true);
    }
}
