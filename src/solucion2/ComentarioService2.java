package solucion2;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ComentarioService2 {

    // postId -> lista de comentarios
    private final Map<String, List<Comentario2>> comentariosPorPost = new HashMap<>();

    // fechaPost -> set("comentadorId|postId")  (1 comentario por dia por post por comentador)
    private final Map<String, Set<String>> comentarioDelDia = new HashMap<>();

    public ReaccionResultado comentar(String postId, String fechaPost, String comentadorId, String texto) {

        if (postId == null || postId.trim().isEmpty())
            return new ReaccionResultado(false, "No se pudo identificar el registro (post).");

        if (fechaPost == null || fechaPost.trim().isEmpty())
            return new ReaccionResultado(false, "El registro no tiene fecha válida.");

        if (comentadorId == null || comentadorId.trim().isEmpty())
            return new ReaccionResultado(false, "Ingresa tu ID para comentar.");

        if (texto == null || texto.trim().isEmpty())
            return new ReaccionResultado(false, "Escribe un comentario antes de enviar.");

        comentadorId = comentadorId.trim();
        String t = texto.trim();

        // Regla: 1 comentario por día a ese post (por comentador)
        Set<String> set = comentarioDelDia.computeIfAbsent(fechaPost, k -> new HashSet<>());
        String clave = comentadorId + "|" + postId;

        if (set.contains(clave)) {
            return new ReaccionResultado(false, "Ya comentaste este post hoy. Vuelve mañana 🙂");
        }

        set.add(clave);

        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        Comentario2 c = new Comentario2(postId, fechaPost, comentadorId, t, stamp);

        List<Comentario2> lista = comentariosPorPost.computeIfAbsent(postId, k -> new ArrayList<>());
        lista.add(c);

        return new ReaccionResultado(true, "✅ Comentario publicado.");
    }

    public List<Comentario2> getComentarios(String postId) {
        if (postId == null) return Collections.emptyList();
        List<Comentario2> lista = comentariosPorPost.get(postId);
        if (lista == null) return Collections.emptyList();
        return new ArrayList<>(lista); // snapshot
    }

    public int getTotalComentarios(String postId) {
        return getComentarios(postId).size();
    }
}
