// DetectorRiesgoService2.java
package solucion2;

import java.time.LocalDate;
import java.util.*;

public class DetectorRiesgoService2 {

    private List<RegistroEstadoAnimo2> historial;
    private List<String> fechasDisponibles;

    private PriorityQueue<CasoRiesgo2> colaRiesgo;
    private Map<String, CasoRiesgo2> casosPorEstudiante;

    private CasoRiesgo2 ultimoCasoDetectado;

    public DetectorRiesgoService2() {
        historial = new ArrayList<>();
        fechasDisponibles = new ArrayList<>();

        colaRiesgo = new PriorityQueue<>(
                Comparator.comparingInt(CasoRiesgo2::getDiasRacha).reversed()
                        .thenComparing(CasoRiesgo2::getUltimaFecha, Comparator.nullsLast(Comparator.reverseOrder()))
        );

        casosPorEstudiante = new HashMap<>();
    }

    public CasoRiesgo2 getUltimoCasoDetectado() {
        return ultimoCasoDetectado;
    }

    public boolean agregarFecha(String fecha) {
        try {
            LocalDate.parse(fecha);
        } catch (Exception ex) {
            return false;
        }

        if (!fechasDisponibles.contains(fecha)) {
            fechasDisponibles.add(fecha);
            Collections.sort(fechasDisponibles);
        }
        return true;
    }

    public List<String> getFechasDisponibles() {
        return fechasDisponibles;
    }

    public List<RegistroEstadoAnimo2> getHistorial() {
        return historial;
    }

    // ✅ NUEVO: Feed ordenado (más reciente primero)
    public List<RegistroEstadoAnimo2> getFeedSnapshotOrdenado() {
        List<RegistroEstadoAnimo2> lista = new ArrayList<>(historial);
        lista.sort(
                Comparator.comparing(RegistroEstadoAnimo2::getFecha, Comparator.nullsLast(Comparator.naturalOrder()))
                        .reversed()
                        .thenComparing(RegistroEstadoAnimo2::getIdEstudiante, String.CASE_INSENSITIVE_ORDER)
        );
        return lista;
    }

    public List<CasoRiesgo2> getCasosPendientesSnapshot() {
        List<CasoRiesgo2> lista = new ArrayList<>(colaRiesgo);
        lista.sort(
                Comparator.comparingInt(CasoRiesgo2::getDiasRacha).reversed()
                        .thenComparing(CasoRiesgo2::getUltimaFecha, Comparator.nullsLast(Comparator.reverseOrder()))
        );
        return lista;
    }

    public CasoRiesgo2 obtenerSiguienteCaso() {
        CasoRiesgo2 c = colaRiesgo.poll();
        if (c != null) {
            casosPorEstudiante.remove(c.getIdEstudiante());
        }
        return c;
    }

    /**
     * Retorna null si OK, o un mensaje de error si algo está mal.
     */
    public String registrarEstado(String idEstudiante, String fecha, String estado, String nota) {

        if (idEstudiante == null || idEstudiante.trim().isEmpty())
            return "Ingresa el ID del estudiante.";

        if (fecha == null || fecha.trim().isEmpty())
            return "Selecciona/ingresa una fecha válida.";

        if (estado == null || estado.trim().isEmpty())
            return "Selecciona un estado de ánimo.";

        idEstudiante = idEstudiante.trim();
        fecha = fecha.trim();
        estado = estado.trim();

        LocalDate fechaLD;
        try {
            fechaLD = LocalDate.parse(fecha);
        } catch (Exception ex) {
            return "La fecha NO es válida.\nEjemplo: 2025-11-29 (YYYY-MM-DD)";
        }

        RegistroEstadoAnimo2 reg = new RegistroEstadoAnimo2(idEstudiante, fechaLD, estado, nota);
        historial.add(reg);

        if (!fechasDisponibles.contains(fecha)) {
            fechasDisponibles.add(fecha);
            Collections.sort(fechasDisponibles);
        }

        ultimoCasoDetectado = null;

        evaluarRachasConsecutivas(idEstudiante);

        return null;
    }

    private void evaluarRachasConsecutivas(String idEstudiante) {

        Set<LocalDate> setFechasTristes = new HashSet<>();

        for (RegistroEstadoAnimo2 r : historial) {
            if (r.getIdEstudiante().equals(idEstudiante) && r.esEstadoNegativo()) {
                setFechasTristes.add(r.getFecha());
            }
        }

        if (setFechasTristes.size() < 3) return;

        List<LocalDate> fechas = new ArrayList<>(setFechasTristes);
        Collections.sort(fechas);

        int maxRacha = 1;
        int rachaActual = 1;

        LocalDate ultimaFechaMax = fechas.get(0);
        LocalDate ultimaFechaActual = fechas.get(0);

        for (int i = 1; i < fechas.size(); i++) {
            LocalDate prev = fechas.get(i - 1);
            LocalDate curr = fechas.get(i);

            if (curr.equals(prev.plusDays(1))) {
                rachaActual++;
                ultimaFechaActual = curr;
            } else {
                if (rachaActual > maxRacha ||
                        (rachaActual == maxRacha && ultimaFechaActual.isAfter(ultimaFechaMax))) {
                    maxRacha = rachaActual;
                    ultimaFechaMax = ultimaFechaActual;
                }
                rachaActual = 1;
                ultimaFechaActual = curr;
            }
        }

        if (rachaActual > maxRacha ||
                (rachaActual == maxRacha && ultimaFechaActual.isAfter(ultimaFechaMax))) {
            maxRacha = rachaActual;
            ultimaFechaMax = ultimaFechaActual;
        }

        if (maxRacha < 3) return;

        String motivo = "Racha de " + maxRacha + " días con estado TRISTE/MUY TRISTE";

        CasoRiesgo2 existente = casosPorEstudiante.get(idEstudiante);

        if (existente == null) {
            CasoRiesgo2 nuevo = new CasoRiesgo2(idEstudiante, maxRacha, motivo, ultimaFechaMax);
            casosPorEstudiante.put(idEstudiante, nuevo);
            colaRiesgo.add(nuevo);
            ultimoCasoDetectado = nuevo;
            return;
        }

        boolean crecio = maxRacha > existente.getDiasRacha();
        boolean mismaRachaMasReciente =
                (maxRacha == existente.getDiasRacha()) &&
                        (existente.getUltimaFecha() == null || ultimaFechaMax.isAfter(existente.getUltimaFecha()));

        if (crecio || mismaRachaMasReciente) {
            colaRiesgo.remove(existente);
            existente.setDiasRacha(maxRacha);
            existente.setUltimaFecha(ultimaFechaMax);
            existente.setMotivo(motivo);
            colaRiesgo.add(existente);
            ultimoCasoDetectado = existente;
        } else {
            ultimoCasoDetectado = null;
        }
    }
}
