package solucion2;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class CorreoMensaje2 {

    private final String id;          // UUID del mensaje
    private final String threadId;     // conversación (staff <-> estudiante)
    private final String deRol;        // "STAFF" o "ESTUDIANTE"
    private final String deId;         // id del emisor
    private final String paraRol;      // "STAFF" o "ESTUDIANTE"
    private final String paraId;       // id del receptor
    private final LocalDateTime fechaHora;
    private final String asunto;
    private final String cuerpo;

    public CorreoMensaje2(String threadId,
                          String deRol, String deId,
                          String paraRol, String paraId,
                          String asunto, String cuerpo) {
        this.id = UUID.randomUUID().toString();
        this.threadId = threadId;
        this.deRol = deRol;
        this.deId = deId;
        this.paraRol = paraRol;
        this.paraId = paraId;
        this.fechaHora = LocalDateTime.now();
        this.asunto = (asunto == null) ? "" : asunto.trim();
        this.cuerpo = (cuerpo == null) ? "" : cuerpo.trim();
    }

    public String getId() { return id; }
    public String getThreadId() { return threadId; }
    public String getDeRol() { return deRol; }
    public String getDeId() { return deId; }
    public String getParaRol() { return paraRol; }
    public String getParaId() { return paraId; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public String getAsunto() { return asunto; }
    public String getCuerpo() { return cuerpo; }

    public String getPreview() {
        String t = cuerpo.replace("\n", " ").trim();
        if (t.length() > 50) t = t.substring(0, 50) + "...";
        return t;
    }

    public String getFechaBonita() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return fechaHora.format(fmt);
    }

    @Override
    public String toString() {
        return "[" + getFechaBonita() + "] "
                + deRol + ":" + deId + " -> " + paraRol + ":" + paraId
                + " | " + (asunto.isEmpty() ? "(sin asunto)" : asunto)
                + " | " + getPreview();
    }
}
