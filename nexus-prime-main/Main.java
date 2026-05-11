import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        // Intentar Nimbus para aspecto moderno; si no, FlatLaf/sistema
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignore) {}

        // Lanzar ventana de login en el Event Dispatch Thread
        SwingUtilities.invokeLater(() -> new NexusPrime().setVisible(true));
    }
}
