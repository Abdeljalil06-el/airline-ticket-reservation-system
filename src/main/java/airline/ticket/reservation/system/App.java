package airline.ticket.reservation.system;

import airline.ticket.reservation.system.ui.LoadingScreen;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Single entry point. Before the refactoring, nine screens each had their own {@code main} method. */
public final class App {

    private App() {
    }

    public static void main(String[] args) {
        AppContext app = AppContext.fromEnvironment();
        SwingUtilities.invokeLater(() -> {
            useNimbusLookAndFeel();
            LoadingScreen.start(app);
        });
    }

    private static void useNimbusLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException e) {
            // keep the default look and feel
        }
    }
}
