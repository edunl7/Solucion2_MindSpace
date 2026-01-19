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

    // TAB 2: Staff (Casos + Enviar correo)
    private JList lstCasosRiesgos;
    private JButton btnAtenderSiguiente;
    private JButton btnRefrescarCasos;

    // ✅ Enviar correo (en Bienestar Estudiantil)
    private JTextArea txtCorreoStaff;
    private JButton btnEnviarCorreo;

    // TAB 3: Amigo (Feed + Reacciones + Comentarios)
    private JButton btnRefrescarFeed;
    private JList lstFeed;
    private JComboBox cboReaccionFeed;
    private JButton btnReaccionarFeed;
    private JList lstComentariosFeed;
    private JTextField txtComentarioFeed;
    private JButton btnComentarFeed;

    // TAB 4: Red de Apoyo
    private JTextField txtMiIdRed;
    private JTextField txtIdAmigoRed;
    private JButton btnAgregarAmigoRed;
    private JButton btnVerAmigosRed;
    private JButton btnSugerirRed;
    private JButton btnCirculoRed;
    private JList lstRedResultados;

    // TAB 5: Buzón Estudiante
    private JTextField txtMiIdBuzon;
    private JButton btnRefrescarBuzonEst;
    private JList lstBuzonEstudiante;
    private JLabel lblCorreoEstudiante;
    private JTextArea txtRespuestaEstudiante;
    private JButton btnResponderCorreo;

    // TAB 6: Buzón Bienestar
    private JButton btnRefrescarBuzonStaff;
    private JList lstBuzonStaffEnviados;
    private JList lstBuzonStaffRecibidos;
    private JLabel lblCorreoStaffVista;
    private JTextArea txtRespuestaStaff;
    private JButton btnResponderStaff;

    // Común
    private JButton btnCerrarSesion;
    private JLabel lblBuzonRecibidos;

    private final DetectorRiesgoService2 detector;
    private final ReaccionService2 reaccionService;
    private final ComentarioService2 comentarioService;
    private final RedApoyoService2 red;
    private final CorreoService2 correoService;

    // Selecciones actuales para responder
    private CorreoMensaje2 seleccionadoEstudiante = null;
    private CorreoMensaje2 seleccionadoStaffRecibido = null;

    public Ventana(DetectorRiesgoService2 detector,
                   ReaccionService2 reaccionService,
                   ComentarioService2 comentarioService,
                   RedApoyoService2 red,
                   CorreoService2 correoService) {

        this.detector = detector;
        this.reaccionService = reaccionService;
        this.comentarioService = comentarioService;
        this.red = red;
        this.correoService = correoService;

        // TAB 1
        btnIngresarFecha.addActionListener(e -> ingresarFecha());
        btnGuardarEstado.addActionListener(e -> guardarEstado());

        // TAB 2
        if (btnRefrescarCasos != null) btnRefrescarCasos.addActionListener(e -> actualizarListaCasos());
        if (btnAtenderSiguiente != null) btnAtenderSiguiente.addActionListener(e -> atenderSiguienteCaso());
        if (btnEnviarCorreo != null) btnEnviarCorreo.addActionListener(e -> enviarCorreoDesdeBienestar());

        // TAB 3
        if (btnRefrescarFeed != null) btnRefrescarFeed.addActionListener(e -> actualizarFeed());
        if (btnReaccionarFeed != null) btnReaccionarFeed.addActionListener(e -> reaccionarEnFeed());
        if (btnComentarFeed != null) btnComentarFeed.addActionListener(e -> comentarEnFeed());
        if (lstFeed != null) {
            lstFeed.addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) cargarComentariosDelPostSeleccionado();
            });
        }

        // TAB 4
        if (btnAgregarAmigoRed != null) btnAgregarAmigoRed.addActionListener(e -> agregarAmigoRed());
        if (btnVerAmigosRed != null) btnVerAmigosRed.addActionListener(e -> verAmigosRed());
        if (btnSugerirRed != null) btnSugerirRed.addActionListener(e -> sugerirAmigosRed());
        if (btnCirculoRed != null) btnCirculoRed.addActionListener(e -> circulo2Red());

        // TAB 5: Buzón Estudiante
        if (btnRefrescarBuzonEst != null) btnRefrescarBuzonEst.addActionListener(e -> refrescarBuzonEstudiante());
        if (btnResponderCorreo != null) btnResponderCorreo.addActionListener(e -> responderDesdeEstudiante());
        if (lstBuzonEstudiante != null) {
            lstBuzonEstudiante.addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) mostrarSeleccionEstudiante();
            });
        }

        // TAB 6: Buzón Bienestar
        if (btnRefrescarBuzonStaff != null) btnRefrescarBuzonStaff.addActionListener(e -> refrescarBuzonStaff());
        if (btnResponderStaff != null) btnResponderStaff.addActionListener(e -> responderDesdeBienestar());
        if (lstBuzonStaffRecibidos != null) {
            lstBuzonStaffRecibidos.addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) mostrarSeleccionStaffRecibido();
            });
        }
        if (lstBuzonStaffEnviados != null) {
            lstBuzonStaffEnviados.addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) mostrarSeleccionStaffEnviado();
            });
        }

        // Sesión
        if (btnCerrarSesion != null) btnCerrarSesion.addActionListener(e -> cerrarSesion());

        // Inicial
        actualizarComboFechas();
        actualizarListaCasos();
        actualizarFeed();
        limpiarComentariosUI();
        refrescarBuzonEstudiante();
        refrescarBuzonStaff();
        actualizarEstadoBotonEnviarCorreo();
        actualizarEstadoBotonesResponder();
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
            JOptionPane.showMessageDialog(principal, "Ingresa el ID del estudiante.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (fechaObj == null) {
            JOptionPane.showMessageDialog(principal, "Selecciona una fecha válida.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (estadoObj == null) {
            JOptionPane.showMessageDialog(principal, "Selecciona un estado de ánimo.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String fecha = fechaObj.toString();
        String estado = estadoObj.toString();

        detector.registrarEstado(id.trim(), fecha, estado, nota);

        txtNota.setText("");
        actualizarListaEstados();
        actualizarFeed();
        actualizarListaCasos();
        actualizarEstadoBotonEnviarCorreo();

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
        actualizarEstadoBotonEnviarCorreo();
    }

    private void atenderSiguienteCaso() {
        CasoRiesgo2 caso = detector.obtenerSiguienteCaso();

        if (caso == null) {
            JOptionPane.showMessageDialog(principal, "No hay casos pendientes.", "Información", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(principal, "Atendiendo caso:\n" + caso.toString(), "Caso atendido", JOptionPane.INFORMATION_MESSAGE);
        }
        actualizarListaCasos();
        actualizarEstadoBotonEnviarCorreo();
    }

    private void actualizarEstadoBotonEnviarCorreo() {
        if (btnEnviarCorreo == null) return;
        boolean hayCasos = !detector.getCasosPendientesSnapshot().isEmpty();
        btnEnviarCorreo.setEnabled(hayCasos);
    }

    private void enviarCorreoDesdeBienestar() {
        if (txtCorreoStaff == null || btnEnviarCorreo == null) return;

        List<CasoRiesgo2> casos = detector.getCasosPendientesSnapshot();
        if (casos.isEmpty()) {
            JOptionPane.showMessageDialog(principal, "No hay casos activos.", "Info", JOptionPane.INFORMATION_MESSAGE);
            actualizarEstadoBotonEnviarCorreo();
            return;
        }

        // Por simplicidad: se envía al caso con mayor prioridad (primero del snapshot ya ordenado)
        CasoRiesgo2 caso = casos.get(0);
        String estudianteId = caso.getIdEstudiante();

        String cuerpo = txtCorreoStaff.getText().trim();
        if (cuerpo.isEmpty()) {
            JOptionPane.showMessageDialog(principal, "Escribe el correo antes de enviar.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String asunto = "Seguimiento Bienestar | Racha: " + caso.getDiasRacha() + " días";

        correoService.enviarStaffAEstudiante("staff", estudianteId, asunto, cuerpo);

        JOptionPane.showMessageDialog(principal,
                "Correo enviado a: " + estudianteId,
                "OK",
                JOptionPane.INFORMATION_MESSAGE);

        txtCorreoStaff.setText("");

        refrescarBuzonStaff();      // staff ve lo enviado
        refrescarBuzonEstudiante(); // si el estudiante pone su id, lo ve
    }

    // ----------------- TAB 3: Feed + Reacciones + Comentarios -----------------

    private void actualizarFeed() {
        if (lstFeed == null) return;

        List<RegistroEstadoAnimo2> feed = detector.getHistorial();
        DefaultListModel modelo = new DefaultListModel();

        for (RegistroEstadoAnimo2 r : feed) {
            String postId = construirPostId(r);
            Map<String, Integer> conteos = reaccionService.getConteos(postId);
            int totalComentarios = comentarioService.getTotalComentarios(postId);

            modelo.addElement(r.toString()
                    + formatearConteos(conteos)
                    + "   |   💬 " + totalComentarios);
        }

        lstFeed.setModel(modelo);
        cargarComentariosDelPostSeleccionado();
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
            JOptionPane.showMessageDialog(principal, "Selecciona una reacción.", "Falta reacción", JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<RegistroEstadoAnimo2> feed = detector.getHistorial();
        if (idx >= feed.size()) {
            JOptionPane.showMessageDialog(principal, "No se pudo identificar el estado. Refresca el feed.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        RegistroEstadoAnimo2 registro = feed.get(idx);

        String postId = construirPostId(registro);
        String fechaPost = String.valueOf(registro.getFecha());
        String tipoReaccion = reaccionObj.toString();

        ReaccionResultado res = reaccionService.reaccionar(postId, fechaPost, reactorId, tipoReaccion);

        JOptionPane.showMessageDialog(principal,
                res.getMensaje(),
                res.isOk() ? "OK" : "Aviso",
                res.isOk() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);

        actualizarFeed();
    }

    private void comentarEnFeed() {
        if (lstFeed == null) return;

        String comentadorId = (txtID == null) ? "" : txtID.getText().trim();
        if (comentadorId.isEmpty()) {
            JOptionPane.showMessageDialog(principal,
                    "Ingresa tu ID (en Registro de Estado) para comentar.",
                    "Falta ID",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int idx = lstFeed.getSelectedIndex();
        if (idx < 0) {
            JOptionPane.showMessageDialog(principal,
                    "Selecciona un post del feed para comentar.",
                    "Falta selección",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String texto = (txtComentarioFeed == null) ? "" : txtComentarioFeed.getText().trim();
        if (texto.isEmpty()) {
            JOptionPane.showMessageDialog(principal,
                    "Escribe un comentario antes de enviar.",
                    "Comentario vacío",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<RegistroEstadoAnimo2> feed = detector.getHistorial();
        if (idx >= feed.size()) {
            JOptionPane.showMessageDialog(principal,
                    "No se pudo identificar el post. Refresca el feed.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        RegistroEstadoAnimo2 registro = feed.get(idx);
        String postId = construirPostId(registro);
        String fechaPost = String.valueOf(registro.getFecha());

        ReaccionResultado res = comentarioService.comentar(postId, fechaPost, comentadorId, texto);

        JOptionPane.showMessageDialog(principal,
                res.getMensaje(),
                res.isOk() ? "OK" : "Aviso",
                res.isOk() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);

        if (res.isOk() && txtComentarioFeed != null) txtComentarioFeed.setText("");

        actualizarFeed();
        cargarComentariosDelPostSeleccionado();
    }

    private void cargarComentariosDelPostSeleccionado() {
        if (lstComentariosFeed == null || lstFeed == null) return;

        int idx = lstFeed.getSelectedIndex();
        List<RegistroEstadoAnimo2> feed = detector.getHistorial();

        if (idx < 0 || idx >= feed.size()) {
            limpiarComentariosUI();
            return;
        }

        RegistroEstadoAnimo2 registro = feed.get(idx);
        String postId = construirPostId(registro);

        List<Comentario2> comentarios = comentarioService.getComentarios(postId);

        DefaultListModel model = new DefaultListModel();
        if (comentarios.isEmpty()) {
            model.addElement("(sin comentarios)");
        } else {
            for (Comentario2 c : comentarios) model.addElement(c.toString());
        }

        lstComentariosFeed.setModel(model);
    }

    private void limpiarComentariosUI() {
        if (lstComentariosFeed == null) return;
        DefaultListModel model = new DefaultListModel();
        model.addElement("(selecciona un post del feed)");
        lstComentariosFeed.setModel(model);
    }

    private String construirPostId(RegistroEstadoAnimo2 r) {
        String nota = (r.getNota() == null) ? "" : r.getNota().trim();
        String estado = (r.getEstado() == null) ? "" : r.getEstado().trim();
        String fecha = String.valueOf(r.getFecha());
        return r.getIdEstudiante() + "|" + fecha + "|" + estado + "|" + nota;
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

    // ----------------- TAB 4: Red de Apoyo -----------------

    private String getMiIdRed() {
        if (txtMiIdRed == null || txtMiIdRed.getText() == null) return "";
        return txtMiIdRed.getText().trim();
    }

    private void mostrarEnListaRed(String titulo, List<String> items) {
        if (lstRedResultados == null) return;

        DefaultListModel model = new DefaultListModel();
        model.addElement(titulo);

        if (items == null || items.isEmpty()) model.addElement("(sin resultados)");
        else for (String s : items) model.addElement("• " + s);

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
        mostrarEnListaRed("👥 Amigos directos de " + mi.toUpperCase() + ":", red.getAmigosDirectos(mi));
    }

    private void sugerirAmigosRed() {
        String mi = getMiIdRed();
        if (mi.isEmpty()) {
            JOptionPane.showMessageDialog(principal, "Ingresa tu ID en Mi ID.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        mostrarEnListaRed("✨ Sugerencias para " + mi.toUpperCase() + ":", red.sugerirAmigos(mi));
    }

    private void circulo2Red() {
        String mi = getMiIdRed();
        if (mi.isEmpty()) {
            JOptionPane.showMessageDialog(principal, "Ingresa tu ID en Mi ID.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        mostrarEnListaRed("🛡 Círculo de confianza (2 saltos) de " + mi.toUpperCase() + ":", red.circuloConfianza2Saltos(mi));
    }

    // ----------------- TAB 5: Buzón Estudiante -----------------

    private String getMiIdBuzon() {
        if (txtMiIdBuzon == null || txtMiIdBuzon.getText() == null) return "";
        return txtMiIdBuzon.getText().trim();
    }

    private void refrescarBuzonEstudiante() {
        if (lstBuzonEstudiante == null) return;

        String mi = getMiIdBuzon();
        DefaultListModel model = new DefaultListModel();

        if (mi.isEmpty()) {
            model.addElement("(ingresa tu ID arriba y presiona refrescar)");
            lstBuzonEstudiante.setModel(model);
            seleccionadoEstudiante = null;
            setLabel(lblCorreoEstudiante, "Correo:");
            actualizarEstadoBotonesResponder();
            return;
        }

        List<CorreoMensaje2> inbox = correoService.getBuzonEstudiante(mi);
        if (inbox.isEmpty()) {
            model.addElement("(sin correos)");
        } else {
            for (CorreoMensaje2 m : inbox) model.addElement(m.toString());
        }

        lstBuzonEstudiante.setModel(model);
        seleccionadoEstudiante = null;
        setLabel(lblCorreoEstudiante, "Correo:");
        actualizarEstadoBotonesResponder();
    }

    private void mostrarSeleccionEstudiante() {
        String mi = getMiIdBuzon();
        if (mi.isEmpty()) return;

        int idx = lstBuzonEstudiante.getSelectedIndex();
        List<CorreoMensaje2> inbox = correoService.getBuzonEstudiante(mi);

        if (idx < 0 || idx >= inbox.size()) {
            seleccionadoEstudiante = null;
            setLabel(lblCorreoEstudiante, "Correo:");
            actualizarEstadoBotonesResponder();
            return;
        }

        seleccionadoEstudiante = inbox.get(idx);

        String texto = "De: " + seleccionadoEstudiante.getDeRol() + ":" + seleccionadoEstudiante.getDeId()
                + "\nAsunto: " + seleccionadoEstudiante.getAsunto()
                + "\nFecha: " + seleccionadoEstudiante.getFechaBonita()
                + "\n\n" + seleccionadoEstudiante.getCuerpo();

        setLabelMultiline(lblCorreoEstudiante, texto);
        actualizarEstadoBotonesResponder();
    }

    private void responderDesdeEstudiante() {
        String mi = getMiIdBuzon();
        if (mi.isEmpty()) {
            JOptionPane.showMessageDialog(principal, "Ingresa tu ID en el Buzón Estudiante.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (seleccionadoEstudiante == null) {
            JOptionPane.showMessageDialog(principal, "Selecciona un correo primero.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String cuerpo = (txtRespuestaEstudiante == null) ? "" : txtRespuestaEstudiante.getText().trim();
        if (cuerpo.isEmpty()) {
            JOptionPane.showMessageDialog(principal, "Escribe una respuesta.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        correoService.responderEstudianteAStaff(mi, seleccionadoEstudiante.getThreadId(), cuerpo);

        JOptionPane.showMessageDialog(principal, "Respuesta enviada a Bienestar.", "OK", JOptionPane.INFORMATION_MESSAGE);

        if (txtRespuestaEstudiante != null) txtRespuestaEstudiante.setText("");

        refrescarBuzonEstudiante();
        refrescarBuzonStaff();
    }

    // ----------------- TAB 6: Buzón Bienestar -----------------

    private void refrescarBuzonStaff() {
        if (lstBuzonStaffEnviados != null) {
            DefaultListModel modelEnv = new DefaultListModel();
            List<CorreoMensaje2> enviados = correoService.getEnviadosStaff();
            if (enviados.isEmpty()) modelEnv.addElement("(sin enviados)");
            else for (CorreoMensaje2 m : enviados) modelEnv.addElement(m.toString());
            lstBuzonStaffEnviados.setModel(modelEnv);
        }

        if (lstBuzonStaffRecibidos != null) {
            DefaultListModel modelRec = new DefaultListModel();
            List<CorreoMensaje2> recibidos = correoService.getRecibidosStaff();
            if (recibidos.isEmpty()) modelRec.addElement("(sin recibidos)");
            else for (CorreoMensaje2 m : recibidos) modelRec.addElement(m.toString());
            lstBuzonStaffRecibidos.setModel(modelRec);
        }

        seleccionadoStaffRecibido = null;
        setLabel(lblCorreoStaffVista, "Correo:");
        actualizarEstadoBotonesResponder();
    }

    private void mostrarSeleccionStaffEnviado() {
        if (lstBuzonStaffEnviados == null) return;
        int idx = lstBuzonStaffEnviados.getSelectedIndex();
        List<CorreoMensaje2> enviados = correoService.getEnviadosStaff();

        if (idx < 0 || idx >= enviados.size()) return;

        CorreoMensaje2 m = enviados.get(idx);
        String texto = "ENVIADO\n\nPara: " + m.getParaRol() + ":" + m.getParaId()
                + "\nAsunto: " + m.getAsunto()
                + "\nFecha: " + m.getFechaBonita()
                + "\n\n" + m.getCuerpo();

        setLabelMultiline(lblCorreoStaffVista, texto);
    }

    private void mostrarSeleccionStaffRecibido() {
        if (lstBuzonStaffRecibidos == null) return;

        int idx = lstBuzonStaffRecibidos.getSelectedIndex();
        List<CorreoMensaje2> recibidos = correoService.getRecibidosStaff();

        if (idx < 0 || idx >= recibidos.size()) {
            seleccionadoStaffRecibido = null;
            setLabel(lblCorreoStaffVista, "Correo:");
            actualizarEstadoBotonesResponder();
            return;
        }

        seleccionadoStaffRecibido = recibidos.get(idx);

        String texto = "RECIBIDO\n\nDe: " + seleccionadoStaffRecibido.getDeRol() + ":" + seleccionadoStaffRecibido.getDeId()
                + "\nAsunto: " + seleccionadoStaffRecibido.getAsunto()
                + "\nFecha: " + seleccionadoStaffRecibido.getFechaBonita()
                + "\n\n" + seleccionadoStaffRecibido.getCuerpo();

        setLabelMultiline(lblCorreoStaffVista, texto);
        actualizarEstadoBotonesResponder();
    }

    private void responderDesdeBienestar() {
        if (seleccionadoStaffRecibido == null) {
            JOptionPane.showMessageDialog(principal, "Selecciona un correo RECIBIDO primero.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String cuerpo = (txtRespuestaStaff == null) ? "" : txtRespuestaStaff.getText().trim();
        if (cuerpo.isEmpty()) {
            JOptionPane.showMessageDialog(principal, "Escribe una respuesta.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String estudianteId = seleccionadoStaffRecibido.getDeId(); // quien envió fue el estudiante
        correoService.responderStaffAEstudiante("staff", estudianteId, seleccionadoStaffRecibido.getThreadId(), cuerpo);

        JOptionPane.showMessageDialog(principal, "Respuesta enviada al estudiante " + estudianteId, "OK", JOptionPane.INFORMATION_MESSAGE);

        if (txtRespuestaStaff != null) txtRespuestaStaff.setText("");

        refrescarBuzonStaff();
        refrescarBuzonEstudiante();
    }

    private void actualizarEstadoBotonesResponder() {
        if (btnResponderCorreo != null) btnResponderCorreo.setEnabled(seleccionadoEstudiante != null);
        if (btnResponderStaff != null) btnResponderStaff.setEnabled(seleccionadoStaffRecibido != null);
    }

    // Helpers para labels multilínea
    private void setLabel(JLabel lbl, String text) {
        if (lbl == null) return;
        lbl.setText(text);
    }

    private void setLabelMultiline(JLabel lbl, String text) {
        if (lbl == null) return;
        // HTML para soportar saltos de línea en JLabel
        String safe = (text == null) ? "" : text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        safe = safe.replace("\n", "<br>");
        lbl.setText("<html>" + safe + "</html>");
    }

    // ----------------- Roles / Mostrar -----------------

    public void aplicarRol(String rol) {
        boolean esStaff = "STAFF".equalsIgnoreCase(rol);

        // STAFF: todas las pestañas
        if (esStaff) {
            for (int i = 0; i < tabbedPane1.getTabCount(); i++) tabbedPane1.setEnabledAt(i, true);
            tabbedPane1.setSelectedIndex(1);
            return;
        }

        // Estudiante: NO Bienestar (tab 2) ni Buzón Bienestar (tab 6)
        // Ajusta índices según tu orden real de tabs
        for (int i = 0; i < tabbedPane1.getTabCount(); i++) tabbedPane1.setEnabledAt(i, true);

        // Si tu orden de tabs es distinto, cambia estos índices:
        // 0 Registro, 1 Bienestar, 2 Amigo, 3 Red, 4 Buzón Est, 5 Buzón Bienestar
        if (tabbedPane1.getTabCount() >= 6) {
            tabbedPane1.setEnabledAt(1, false); // Bienestar
            tabbedPane1.setEnabledAt(5, false); // Buzón Bienestar
        }

        tabbedPane1.setSelectedIndex(0);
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
