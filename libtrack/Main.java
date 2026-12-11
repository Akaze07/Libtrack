package libtrack;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import libtrack.store.LibraryDatabase;
import libtrack.ui.LoginFrame;

/** Entry point for LibTrack. Builds the shared database, then opens the sign-in window. */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            applyLookAndFeel();
            LibraryDatabase database = new LibraryDatabase();
            new LoginFrame(database).setVisible(true);
        });
    }

    private static void applyLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // The default look and feel is fine if neither is available.
        }
    }
}
