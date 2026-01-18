package solucion2;

import javax.swing.*;
import java.util.List;
import java.util.Map;

public class Ventana {

    private JPanel principal;
    private JTabbedPane tabbedPane1;

    // TAB 1: Registro
    private JTextField txtID;
    private JTextField txtFecha;
    private JButton btnIngresarFecha;
    private JComboBox cboFecha;
    private JComboBox cboEstado;
    private JTextArea txtNota;
    private JButton btnGuardarEstado;
    private JList lstEstados;

    // TAB 2: Staff
    private JList lstCasosRiesgos;
    private JButton btnAtenderSiguiente;
    private JButton btnRefrescarCasos;

    // TAB 3: Amigo (Feed + Reacciones)
    private JButton btnRefrescarFeed;
    private JList lstFeed;
    private JComboBox cboReaccionFeed;
    private JButton btnReaccionarFeed;

    // TAB 4: Red de Apoyo (GRAFO)  ✅ (debe existir en el .form con estos field names)
    private JTextField txtMiIdRed;
    private JTextField txtIdAmigoRed;
    private JButton btnAgregarAmigoRed;
    private JButton btnVerAmigosRed;
    private JButton btnSugerirRed;
    private JButton btnCirculoRed;
    private JList lstRedResultados;

    // Común
    private JButton btnCerrarSesion;

    private final DetectorRiesgoService2 detector;
    private final ReaccionService2 reaccionService;
    private final RedApoyoService2 red;

    public Ventana(DetectorRiesgoService2 detector, ReaccionService2 reaccionService, RedApoyoService2 red) {
        this.detector = detector;
        this.reaccionService = reaccionService;
        this.red = red;

        // TAB 1
        btnIngresarFecha.addActionListener(e -> ingresarFecha());
        btnGuardarEstado.addActionListener(e -> guardarEstado());

        // TAB 2
        btnRefrescarCasos.addActionListener(e -> actualizarListaCasos());
        btnAtenderSiguiente.addActionListener(e -> atenderSiguienteCaso());

        // TAB 3
        if (btnRefrescarFeed != null) btnRefrescarFeed.addActionListener(e -> actualizarFeed());
        if (btnReaccionarFeed != null) btnReaccionarFeed.addActionListener(e -> reaccionarEnFeed());

        // TAB 4 (GRAFO)
        if (btnAgregarAmigoRed != null) btnAgregarAmigoRed.addActionListener(e -> agregarAmigoRed());
        if (btnVerAmigosRed != null) btnVerAmigosRed.addActionListener(e -> verAmigosRed());
        if (btnSugerirRed != null) btnSugerirRed.addActionListener(e -> sugerirAmigosRed());
        if (btnCirculoRed != null) btnCirculoRed.addActionListener(e -> circulo2Red());

        // Sesión
        btnCerrarSesion.addActionListener(e -> cerrarSesion());

        // Cargas iniciales
        actualizarComboFechas();
        actualizarFeed();
    }

    // ----------------- Sesión -----------------

    private void cerrarSesion() {
        JFrame ventanaActual = (JFrame) SwingUtilities.getWindowAncestor(principal);
        ventanaActual.dispose();

        Login login = new Login();
        JFrame frameLogin = new JFrame("Login");
        frameLogin.setContentPane(login.getPrincipal());
        frameLogin.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frameLogin.pack();
        frameLogin.setLocationRelativeTo(null);
        frameLogin.setVisible(true);
    }

    // ----------------- TAB 1: Registro -----------------

    private void ingresarFecha() {
        String fecha = txtFecha.getText();

        if (fecha == null || fecha.trim().isEmpty()) {
            JOptionPane.showMessageDialog(principal,
                    "Ingresa una fecha (YYYY-MM-DD).",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean ok = detector.agregarFecha(fecha.trim());

        if (!ok) {
            JOptionPane.showMessageDialog(principal,
                    "La fecha ingresada NO es válida.\nEjemplo: 2025-11-29",
                    "Fecha inválida",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        txtFecha.setText("");
        actualizarComboFechas();
    }

    private void actualizarComboFechas() {
        List<String> fechas = detector.getFechasDisponibles();
        cboFecha.removeAllItems();
        for (String f : fechas) cboFecha.addItem(f);
    }

    private void guardarEstado() {
        String id = txtID.getText();
        Object fechaObj = cboFecha.getSelectedItem();
        Object estadoObj = cboEstado.getSelectedItem();
        String nota = txtNota.getText();

        if (id == null || id.trim().isEmpty()) {
            JOptionPane.showMessageDialog(principal,
                    "Ingresa el ID del estudiante.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (fechaObj == null) {
            JOptionPane.showMessageDialog(principal,
                    "Selecciona una fecha válida.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (estadoObj == null) {
            JOptionPane.showMessageDialog(principal,
                    "Selecciona un estado de ánimo.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String fecha = fechaObj.toString();
        String estado = estadoObj.toString();

        detector.registrarEstado(id.trim(), fecha, estado, nota);

        txtNota.setText("");
        actualizarListaEstados();
        actualizarFeed();

        CasoRiesgo2 ultimo = detector.getUltimoCasoDetectado();
        if (ultimo != null) {
            int totalCasos = detector.getCasosPendientesSnapshot().size();

            JOptionPane.showMessageDialog(principal,
                    "ALERTA DE RIESGO\n\n" +
                            "Estudiante: " + ultimo.getIdEstudiante() + "\n" +
                            "Racha detectada: " + ultimo.getDiasRacha() + " días tristes consecutivos\n" +
                            "Fecha del último día triste: " + ultimo.getUltimaFecha() + "\n\n" +
                            "Casos pendientes en Bienestar Estudiantil: " + totalCasos,
                    "Racha detectada",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void actualizarListaEstados() {
        List<RegistroEstadoAnimo2> historial = detector.getHistorial();
        DefaultListModel modelo = new DefaultListModel();
        for (RegistroEstadoAnimo2 r : historial) modelo.addElement(r.toString());
        lstEstados.setModel(modelo);
    }

    // ----------------- TAB 2: Staff -----------------

    private void actualizarListaCasos() {
        List<CasoRiesgo2> casos = detector.getCasosPendientesSnapshot();
        DefaultListModel modelo = new DefaultListModel();
        for (CasoRiesgo2 c : casos) modelo.addElement(c.toString());
        lstCasosRiesgos.setModel(modelo);
    }

    private void atenderSiguienteCaso() {
        CasoRiesgo2 caso = detector.obtenerSiguienteCaso();

        if (caso == null) {
            JOptionPane.showMessageDialog(principal,
                    "No hay casos pendientes.",
                    "Información",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(principal,
                    "Atendiendo caso:\n" + caso.toString(),
                    "Caso atendido",
                    JOptionPane.INFORMATION_MESSAGE);
        }

        actualizarListaCasos();
    }

    // ----------------- TAB 3: Feed + Reacciones -----------------

    private void actualizarFeed() {
        if (lstFeed == null) return;

        List<RegistroEstadoAnimo2> feed = detector.getHistorial();
        DefaultListModel modelo = new DefaultListModel();

        for (RegistroEstadoAnimo2 r : feed) {
            String postId = construirPostId(r);
            Map<String, Integer> conteos = reaccionService.getConteos(postId);
            modelo.addElement(r.toString() + formatearConteos(conteos));
        }

        lstFeed.setModel(modelo);
    }

    private void reaccionarEnFeed() {
        if (lstFeed == null) return;

        String reactorId = (txtID == null) ? "" : txtID.getText().trim();
        if (reactorId.isEmpty()) {
            JOptionPane.showMessageDialog(principal,
                    "Ingresa tu ID (en Registro de Estado) para reaccionar.",
                    "Falta ID",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int idx = lstFeed.getSelectedIndex();
        if (idx < 0) {
            JOptionPane.showMessageDialog(principal,
                    "Selecciona un estado del feed para reaccionar.",
                    "Falta selección",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        Object reaccionObj = (cboReaccionFeed == null) ? null : cboReaccionFeed.getSelectedItem();
        if (reaccionObj == null) {
            JOptionPane.showMessageDialog(principal,
                    "Selecciona una reacción.",
                    "Falta reacción",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<RegistroEstadoAnimo2> feed = detector.getHistorial();
        if (idx >= feed.size()) {
            JOptionPane.showMessageDialog(principal,
                    "No se pudo identificar el estado. Refresca el feed.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        RegistroEstadoAnimo2 registro = feed.get(idx);

        String postId = construirPostId(registro);
        String fechaPost = registro.getFecha().toString();

        String tipoReaccion = reaccionObj.toString();

        ReaccionResultado res = reaccionService.reaccionar(postId, fechaPost, reactorId, tipoReaccion);

        JOptionPane.showMessageDialog(principal,
                res.getMensaje(),
                res.isOk() ? "OK" : "Aviso",
                res.isOk() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);

        actualizarFeed();
    }

    private String construirPostId(RegistroEstadoAnimo2 r) {
        String nota = (r.getNota() == null) ? "" : r.getNota().trim();
        String estado = (r.getEstado() == null) ? "" : r.getEstado().trim();
        return r.getIdEstudiante() + "|" + r.getFecha() + "|" + estado + "|" + nota;
    }

    private String formatearConteos(Map<String, Integer> conteos) {
        if (conteos == null || conteos.isEmpty()) return "";

        int apoyo = conteos.getOrDefault("APOYO", 0);
        int animo = conteos.getOrDefault("ANIMO", 0);
        int abrazo = conteos.getOrDefault("ABRAZO", 0);
        int teleo = conteos.getOrDefault("TELEO", 0);

        StringBuilder sb = new StringBuilder("   |   ");
        if (apoyo > 0) sb.append("❤️ ").append(apoyo).append("  ");
        if (animo > 0) sb.append("💪 ").append(animo).append("  ");
        if (abrazo > 0) sb.append("🤝 ").append(abrazo).append("  ");
        if (teleo > 0) sb.append("👀 ").append(teleo).append("  ");
        return sb.toString();
    }

    // ----------------- TAB 4: Red de Apoyo (GRAFO) -----------------

    private String getMiIdRed() {
        if (txtMiIdRed == null || txtMiIdRed.getText() == null) return "";
        return txtMiIdRed.getText().trim();
    }

    private void mostrarEnListaRed(String titulo, List<String> items) {
        if (lstRedResultados == null) return;

        DefaultListModel model = new DefaultListModel();
        model.addElement(titulo);

        if (items == null || items.isEmpty()) {
            model.addElement("(sin resultados)");
        } else {
            for (String s : items) model.addElement("• " + s);
        }

        lstRedResultados.setModel(model);
    }

    private void agregarAmigoRed() {
        String mi = getMiIdRed();
        String amigo = (txtIdAmigoRed == null) ? "" : txtIdAmigoRed.getText().trim();

        if (mi.isEmpty()) {
            JOptionPane.showMessageDialog(principal, "Ingresa tu ID en Mi ID.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (amigo.isEmpty()) {
            JOptionPane.showMessageDialog(principal, "Ingresa el ID del amigo.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String msg = red.agregarAmigo(mi, amigo);
        JOptionPane.showMessageDialog(principal, msg, "Red de Apoyo", JOptionPane.INFORMATION_MESSAGE);

        if (txtIdAmigoRed != null) txtIdAmigoRed.setText("");
    }

    private void verAmigosRed() {
        String mi = getMiIdRed();
        if (mi.isEmpty()) {
            JOptionPane.showMessageDialog(principal, "Ingresa tu ID en Mi ID.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<String> amigos = red.getAmigosDirectos(mi);
        mostrarEnListaRed("👥 Amigos directos de " + mi.toUpperCase() + ":", amigos);
    }

    private void sugerirAmigosRed() {
        String mi = getMiIdRed();
        if (mi.isEmpty()) {
            JOptionPane.showMessageDialog(principal, "Ingresa tu ID en Mi ID.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<String> sug = red.sugerirAmigos(mi);
        mostrarEnListaRed("✨ Sugerencias (amigos de amigos) para " + mi.toUpperCase() + ":", sug);
    }

    private void circulo2Red() {
        String mi = getMiIdRed();
        if (mi.isEmpty()) {
            JOptionPane.showMessageDialog(principal, "Ingresa tu ID en Mi ID.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<String> cir = red.circuloConfianza2Saltos(mi);
        mostrarEnListaRed("🛡 Círculo de confianza (2 saltos) de " + mi.toUpperCase() + ":", cir);
    }

    // ----------------- Roles / Mostrar -----------------

    public void aplicarRol(String rol) {
        if (rol.equals("STAFF")) {
            tabbedPane1.setSelectedIndex(1);
            tabbedPane1.setEnabledAt(0, false); // Registro
            tabbedPane1.setEnabledAt(1, true);  // Staff
            tabbedPane1.setEnabledAt(2, false); // Amigo
            tabbedPane1.setEnabledAt(3, false); // Red de apoyo
        } else {
            tabbedPane1.setSelectedIndex(0);
            tabbedPane1.setEnabledAt(0, true);
            tabbedPane1.setEnabledAt(1, false);
            tabbedPane1.setEnabledAt(2, true);
            tabbedPane1.setEnabledAt(3, true);
        }
    }

    public void mostrar() {
        JFrame frame = new JFrame("MindSpace - Solución 2");
        frame.setContentPane(principal);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
