
package simuladoremergencias;

import javax.swing.SwingUtilities;
import vista.VentanaPrincipal;

public class SimuladorEmergencias {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal ventana = new VentanaPrincipal();
            ventana.setVisible(true);
        });
    }
}