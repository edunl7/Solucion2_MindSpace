package solucion2;

public class Comentario2 {
    private final String postId;
    private final String fechaPost;      // YYYY-MM-DD (String)
    private final String comentadorId;   // quien comenta
    private final String texto;
    private final String timestamp;      // opcional (solo para ver orden), String simple

    public Comentario2(String postId, String fechaPost, String comentadorId, String texto, String timestamp) {
        this.postId = postId;
        this.fechaPost = fechaPost;
        this.comentadorId = comentadorId;
        this.texto = texto;
        this.timestamp = timestamp;
    }

    public String getPostId() { return postId; }
    public String getFechaPost() { return fechaPost; }
    public String getComentadorId() { return comentadorId; }
    public String getTexto() { return texto; }
    public String getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        // Ej: [ID] comentario
        return "[" + comentadorId + "] " + texto;
    }
}

