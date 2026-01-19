package solucion2;

import java.util.*;

public class CorreoService2 {

    // Guardamos todos los mensajes (tipo "BD en memoria")
    private final List<CorreoMensaje2> mensajes = new ArrayList<>();

    // Para generar un thread estable por estudiante (si ya existe conversación)
    private final Map<String, String> threadPorEstudiante = new HashMap<>();

    private String getOrCreateThread(String estudianteId) {
        String key = (estudianteId == null) ? "" : estudianteId.trim().toUpperCase();
        if (key.isEmpty()) return UUID.randomUUID().toString();
        if (!threadPorEstudiante.containsKey(key)) {
            threadPorEstudiante.put(key, UUID.randomUUID().toString());
        }
        return threadPorEstudiante.get(key);
    }

    // STAFF -> ESTUDIANTE (correo inicial o continuidad)
    public CorreoMensaje2 enviarStaffAEstudiante(String staffId, String estudianteId, String asunto, String cuerpo) {
        String threadId = getOrCreateThread(estudianteId);
        CorreoMensaje2 m = new CorreoMensaje2(
                threadId,
                "STAFF", safe(staffId),
                "ESTUDIANTE", safe(estudianteId),
                asunto, cuerpo
        );
        mensajes.add(m);
        return m;
    }

    // ESTUDIANTE -> STAFF (respuesta)
    public CorreoMensaje2 responderEstudianteAStaff(String estudianteId, String threadId, String cuerpo) {
        String th = (threadId == null || threadId.trim().isEmpty())
                ? getOrCreateThread(estudianteId)
                : threadId.trim();

        CorreoMensaje2 m = new CorreoMensaje2(
                th,
                "ESTUDIANTE", safe(estudianteId),
                "STAFF", "staff",
                "Respuesta del estudiante", cuerpo
        );
        mensajes.add(m);
        return m;
    }

    // STAFF -> ESTUDIANTE (respuesta desde buzón bienestar)
    public CorreoMensaje2 responderStaffAEstudiante(String staffId, String estudianteId, String threadId, String cuerpo) {
        String th = (threadId == null || threadId.trim().isEmpty())
                ? getOrCreateThread(estudianteId)
                : threadId.trim();

        CorreoMensaje2 m = new CorreoMensaje2(
                th,
                "STAFF", safe(staffId),
                "ESTUDIANTE", safe(estudianteId),
                "Respuesta de Bienestar", cuerpo
        );
        mensajes.add(m);
        return m;
    }

    public List<CorreoMensaje2> getBuzonEstudiante(String estudianteId) {
        String id = safe(estudianteId);
        List<CorreoMensaje2> out = new ArrayList<>();
        for (CorreoMensaje2 m : mensajes) {
            if ("ESTUDIANTE".equalsIgnoreCase(m.getParaRol()) && m.getParaId().equalsIgnoreCase(id)) {
                out.add(m);
            }
        }
        out.sort(Comparator.comparing(CorreoMensaje2::getFechaHora).reversed());
        return out;
    }

    public List<CorreoMensaje2> getEnviadosStaff() {
        List<CorreoMensaje2> out = new ArrayList<>();
        for (CorreoMensaje2 m : mensajes) {
            if ("STAFF".equalsIgnoreCase(m.getDeRol())) out.add(m);
        }
        out.sort(Comparator.comparing(CorreoMensaje2::getFechaHora).reversed());
        return out;
    }

    public List<CorreoMensaje2> getRecibidosStaff() {
        List<CorreoMensaje2> out = new ArrayList<>();
        for (CorreoMensaje2 m : mensajes) {
            if ("STAFF".equalsIgnoreCase(m.getParaRol())) out.add(m);
        }
        out.sort(Comparator.comparing(CorreoMensaje2::getFechaHora).reversed());
        return out;
    }

    private String safe(String s) {
        return (s == null) ? "" : s.trim();
    }
}
