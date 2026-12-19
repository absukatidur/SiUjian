import dao.DatabaseConnection;
import exception.DataAccessException;
import gui.LoginPage;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException |
                 javax.swing.UnsupportedLookAndFeelException ignored) {
            // Pakai tampilan bawaan
        }

        SwingUtilities.invokeLater(() -> {
            try {
                DatabaseConnection.getInstance().getConnection();
            } catch (DataAccessException e) {
                String detail = e.getCause() == null
                        ? ""
                        : e.getCause().getMessage();

                JOptionPane.showMessageDialog(
                        null,
                        e.getMessage()
                                + "\n\nDetail: " + detail
                                + "\n\nCek juga file lib/mysql-connector-j-*.jar.",
                        "Koneksi Database Gagal",
                        JOptionPane.ERROR_MESSAGE
                );

                System.exit(1);
            }

            new LoginPage().tampilkanLogin();
        });
    }
}
