package solucion2;

import java.util.*;

/**
 * Grafo no dirigido (Red de apoyo) usando lista de adyacencia:
 * Map<String, Set<String>>  =>  usuario -> vecinos
 */
public class RedApoyoService2 {

    private final Map<String, Set<String>> ady = new HashMap<>();

    private String norm(String id) {
        return (id == null) ? "" : id.trim().toUpperCase();
    }

    public void asegurarUsuario(String id) {
        String u = norm(id);
        if (u.isEmpty()) return;
        ady.computeIfAbsent(u, k -> new HashSet<>());
    }

    /** Agrega amistad (arista) bidireccional */
    public String agregarAmigo(String idA, String idB) {
        String a = norm(idA);
        String b = norm(idB);

        if (a.isEmpty() || b.isEmpty()) return "IDs inválidos.";
        if (a.equals(b)) return "No puedes agregarte a ti mismo.";

        asegurarUsuario(a);
        asegurarUsuario(b);

        boolean nuevo = ady.get(a).add(b) | ady.get(b).add(a);

        if (nuevo) return "✅ Amistad creada: " + a + " ↔ " + b;
        return "ℹ Ya eran amigos: " + a + " ↔ " + b;
    }

    /** Vecinos directos */
    public List<String> getAmigosDirectos(String id) {
        String u = norm(id);
        Set<String> v = ady.getOrDefault(u, Collections.emptySet());
        List<String> lista = new ArrayList<>(v);
        Collections.sort(lista);
        return lista;
    }

    /**
     * Sugerencias por amigos en común:
     * candidatos = vecinos de mis vecinos, que no sean yo ni mis amigos directos
     * se ordena por cantidad de amigos en común (desc), luego alfabético
     */
    public List<String> sugerirAmigos(String id) {
        String u = norm(id);
        if (u.isEmpty()) return Collections.emptyList();

        Set<String> directos = new HashSet<>(ady.getOrDefault(u, Collections.emptySet()));
        Map<String, Integer> conteo = new HashMap<>();

        for (String amigo : directos) {
            for (String candidato : ady.getOrDefault(amigo, Collections.emptySet())) {
                if (candidato.equals(u)) continue;
                if (directos.contains(candidato)) continue;
                conteo.put(candidato, conteo.getOrDefault(candidato, 0) + 1);
            }
        }

        List<String> sugerencias = new ArrayList<>(conteo.keySet());
        sugerencias.sort((a, b) -> {
            int ca = conteo.getOrDefault(a, 0);
            int cb = conteo.getOrDefault(b, 0);
            if (ca != cb) return Integer.compare(cb, ca);
            return a.compareTo(b);
        });

        return sugerencias;
    }

    /**
     * BFS hasta 2 saltos:
     * retorna todos los usuarios alcanzables a distancia 1 o 2 (sin incluir a "yo")
     */
    public List<String> circuloConfianza2Saltos(String id) {
        String u = norm(id);
        if (u.isEmpty()) return Collections.emptyList();

        Set<String> visit = new HashSet<>();
        Queue<String> q = new LinkedList<>();
        Map<String, Integer> dist = new HashMap<>();

        visit.add(u);
        q.add(u);
        dist.put(u, 0);

        while (!q.isEmpty()) {
            String cur = q.poll();
            int d = dist.getOrDefault(cur, 0);
            if (d == 2) continue;

            for (String nx : ady.getOrDefault(cur, Collections.emptySet())) {
                if (!visit.contains(nx)) {
                    visit.add(nx);
                    dist.put(nx, d + 1);
                    q.add(nx);
                }
            }
        }

        visit.remove(u);
        List<String> lista = new ArrayList<>(visit);
        Collections.sort(lista);
        return lista;
    }

    /** Debug opcional */
    public int totalUsuarios() {
        return ady.size();
    }
}
