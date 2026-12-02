package vista;

import estructuras.NodoHistorial;
import hilos.ControladorSimulacion;
import hilos.ObservadorSimulacion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.TitledBorder;

public class VentanaPrincipal extends JFrame implements ObservadorSimulacion {
    private final ControladorSimulacion controlador;
    private final PanelCiudad panelCiudad;

    private JButton btnGenerarEmergencia;
    private JButton btnGenerarTres;
    private JButton btnNuevaSimulacion;
    private JLabel lblContadorEmergencias;
    private JTextArea txtBitacora;

    // Componentes del Historial (Lista Circular Doblemente Enlazada)
    private JTextArea txtDetalleHistorial;
    private JLabel lblPosicionHistorial;
    private JButton btnPrimera;
    private JButton btnAnterior;
    private JButton btnSiguiente;
    private JButton btnUltima;

    public VentanaPrincipal() {
        controlador = new ControladorSimulacion();
        controlador.setObservador(this);
        controlador.inicializarSimulacion();

        setTitle("Simulador de Atención de Emergencias - Grafos y Lista Circular Doble");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(24, 30, 38));

        // 1. Panel central del mapa de la ciudad
        panelCiudad = new PanelCiudad(controlador);
        add(panelCiudad, BorderLayout.CENTER);

        // 2. Panel lateral derecho (Controles, Bitácora e Historial)
        JPanel panelDerecho = new JPanel(new BorderLayout(8, 8));
        panelDerecho.setPreferredSize(new Dimension(370, 560));
        panelDerecho.setBackground(new Color(24, 30, 38));
        panelDerecho.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 8));

        panelDerecho.add(crearPanelControles(), BorderLayout.NORTH);
        panelDerecho.add(crearPanelBitacora(), BorderLayout.CENTER);
        panelDerecho.add(crearPanelHistorial(), BorderLayout.SOUTH);

        add(panelDerecho, BorderLayout.EAST);

        actualizarVistaHistorial();
        pack();
        setLocationRelativeTo(null); // Centrar ventana en pantalla
    }

    private JPanel crearPanelControles() {
        JPanel panel = new JPanel(new GridLayout(3, 1, 6, 6));
        panel.setBackground(new Color(33, 41, 52));
        panel.setBorder(crearBordeTitulado("Control de Emergencias"));

        // Fila 1: Botón para 1 emergencia y botón para generar de 3 en 3
        JPanel filaBotones = new JPanel(new GridLayout(1, 2, 6, 0));
        filaBotones.setBackground(new Color(33, 41, 52));

        btnGenerarEmergencia = new JButton("+1 Emergencia");
        btnGenerarEmergencia.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnGenerarEmergencia.setBackground(new Color(211, 47, 47));
        btnGenerarEmergencia.setForeground(Color.WHITE);
        btnGenerarEmergencia.setFocusPainted(false);
        btnGenerarEmergencia.addActionListener(e -> accionGenerarUna());

        btnGenerarTres = new JButton("+3 Emergencias");
        btnGenerarTres.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnGenerarTres.setBackground(new Color(230, 81, 0));
        btnGenerarTres.setForeground(Color.WHITE);
        btnGenerarTres.setFocusPainted(false);
        btnGenerarTres.addActionListener(e -> accionGenerarTres());

        filaBotones.add(btnGenerarEmergencia);
        filaBotones.add(btnGenerarTres);

        // Fila 2: Contador sin límite
        lblContadorEmergencias = new JLabel("Emergencias generadas: 0", JLabel.CENTER);
        lblContadorEmergencias.setForeground(new Color(236, 240, 241));
        lblContadorEmergencias.setFont(new Font("SansSerif", Font.BOLD, 12));

        // Fila 3: Botón de reinicio
        btnNuevaSimulacion = new JButton("Regenerar ciudad / sedes");
        btnNuevaSimulacion.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btnNuevaSimulacion.setBackground(new Color(52, 73, 94));
        btnNuevaSimulacion.setForeground(Color.WHITE);
        btnNuevaSimulacion.setFocusPainted(false);
        btnNuevaSimulacion.addActionListener(e -> accionReiniciarSimulacion());

        panel.add(filaBotones);
        panel.add(lblContadorEmergencias);
        panel.add(btnNuevaSimulacion);
        return panel;
    }

    private JPanel crearPanelBitacora() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(33, 41, 52));
        panel.setBorder(crearBordeTitulado("Bitácora de Ejecución (Hilos)"));

        txtBitacora = new JTextArea();
        txtBitacora.setEditable(false);
        txtBitacora.setLineWrap(true);
        txtBitacora.setWrapStyleWord(true);
        txtBitacora.setBackground(new Color(20, 25, 32));
        txtBitacora.setForeground(new Color(169, 223, 191));
        txtBitacora.setFont(new Font("Monospaced", Font.PLAIN, 11));
        txtBitacora.setText("Ciudad construida y sedes ubicadas.\nUse '+1 Emergencia' o '+3 Emergencias'.\n");

        JScrollPane scroll = new JScrollPane(txtBitacora);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelHistorial() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBackground(new Color(33, 41, 52));
        panel.setBorder(crearBordeTitulado("Historial (Lista Circular Doble)"));

        lblPosicionHistorial = new JLabel("Registros atendidos: 0", JLabel.CENTER);
        lblPosicionHistorial.setForeground(new Color(241, 196, 15));
        lblPosicionHistorial.setFont(new Font("SansSerif", Font.BOLD, 11));

        txtDetalleHistorial = new JTextArea(6, 20);
        txtDetalleHistorial.setEditable(false);
        txtDetalleHistorial.setLineWrap(true);
        txtDetalleHistorial.setWrapStyleWord(true);
        txtDetalleHistorial.setBackground(new Color(20, 25, 32));
        txtDetalleHistorial.setForeground(Color.WHITE);
        txtDetalleHistorial.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JPanel panelBotones = new JPanel(new GridLayout(1, 4, 4, 4));
        panelBotones.setBackground(new Color(33, 41, 52));

        btnPrimera = crearBotonNavegacion("Primera");
        btnAnterior = crearBotonNavegacion("Anterior");
        btnSiguiente = crearBotonNavegacion("Siguiente");
        btnUltima = crearBotonNavegacion("Última");

        btnPrimera.addActionListener(e -> {
            controlador.historial.irPrimera();
            actualizarVistaHistorial();
        });
        btnAnterior.addActionListener(e -> {
            controlador.historial.irAnterior();
            actualizarVistaHistorial();
        });
        btnSiguiente.addActionListener(e -> {
            controlador.historial.irSiguiente();
            actualizarVistaHistorial();
        });
        btnUltima.addActionListener(e -> {
            controlador.historial.irUltima();
            actualizarVistaHistorial();
        });

        panelBotones.add(btnPrimera);
        panelBotones.add(btnAnterior);
        panelBotones.add(btnSiguiente);
        panelBotones.add(btnUltima);

        panel.add(lblPosicionHistorial, BorderLayout.NORTH);
        panel.add(new JScrollPane(txtDetalleHistorial), BorderLayout.CENTER);
        panel.add(panelBotones, BorderLayout.SOUTH);
        return panel;
    }

    private JButton crearBotonNavegacion(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("SansSerif", Font.BOLD, 11));
        btn.setBackground(new Color(41, 128, 185));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }

    private TitledBorder crearBordeTitulado(String titulo) {
        TitledBorder borde = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(86, 101, 115)), titulo);
        borde.setTitleColor(Color.WHITE);
        borde.setTitleFont(new Font("SansSerif", Font.BOLD, 12));
        return borde;
    }

    private void accionGenerarUna() {
        controlador.generarEmergencia();
        lblContadorEmergencias.setText("Emergencias generadas: " + controlador.contadorEmergencias);
        panelCiudad.repaint();
    }

    private void accionGenerarTres() {
        controlador.generarTresEmergencias();
        lblContadorEmergencias.setText("Emergencias generadas: " + controlador.contadorEmergencias);
        panelCiudad.repaint();
    }

    private void accionReiniciarSimulacion() {
        controlador.inicializarSimulacion();
        lblContadorEmergencias.setText("Emergencias generadas: 0");
        txtBitacora.append("\n--- Nueva ciudad y sedes generadas ---\n");
        panelCiudad.repaint();
    }

    private void actualizarVistaHistorial() {
        if (controlador.historial.estaVacia() || controlador.historial.actual == null) {
            lblPosicionHistorial.setText("Registros atendidos: 0");
            txtDetalleHistorial.setText("Aún no hay emergencias atendidas registradas en la lista circular.");
            return;
        }

        NodoHistorial n = controlador.historial.actual;
        lblPosicionHistorial.setText("Total en lista circular: " + controlador.historial.tamano
                + " | Viendo Emergencia #" + n.idEmergencia);

        txtDetalleHistorial.setText(
                "ID Emergencia: #" + n.idEmergencia + "\n"
                + "Tipo: " + n.tipoEmergencia + "\n"
                + "Ubicación: " + n.ubicacion + "\n"
                + "Sede de salida: " + n.sedeSalida + "\n"
                + "Sede de regreso: " + n.sedeRegreso + "\n"
                + "Estado / Resultado: " + n.resultado
        );
    }

    // --- Métodos de ObservadorSimulacion (llamados de forma segura desde los hilos) ---

    @Override
    public void onActualizarMapa() {
        panelCiudad.repaint();
    }

    @Override
    public void onRegistrarEvento(String mensaje) {
        txtBitacora.append("• " + mensaje + "\n");
        txtBitacora.setCaretPosition(txtBitacora.getDocument().getLength());
    }

    @Override
    public void onHistorialActualizado() {
        actualizarVistaHistorial();
    }
}