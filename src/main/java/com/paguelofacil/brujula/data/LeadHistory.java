package com.paguelofacil.brujula.data;

import com.fasterxml.jackson.databind.JsonNode;
import com.paguelofacil.brujula.domain.LeadAnalysis;
import com.paguelofacil.brujula.domain.LeadHistoryEntry;
import com.paguelofacil.brujula.domain.LeadInput;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Historial en memoria de los leads evaluados. Se pierde al reiniciar la app
 * (suficiente para la demo). Los más recientes quedan primero.
 */
@Component
public class LeadHistory {

    private final List<LeadHistoryEntry> entries = new CopyOnWriteArrayList<>();
    private final AtomicInteger seq = new AtomicInteger(0);

    public List<LeadHistoryEntry> all() {
        return entries;
    }

    public LeadHistoryEntry addManual(LeadInput in, LeadAnalysis a) {
        String elig = a.eligibility() != null ? a.eligibility().estado() : "";
        return add(in.nombreComercio(), in.rubro(), in.canal(), elig, "Manual", null, a);
    }

    public LeadHistoryEntry addLink(JsonNode a, String url) {
        return add(txt(a, "nombreComercio"), txt(a, "rubro"), txt(a, "canal"),
                a.path("elegibilidad").path("estado").asText(""), "Link", normalize(url), a);
    }

    /** Resultado en caché para una URL ya analizada (o null si no existe). */
    public LeadHistoryEntry findLinkByUrl(String url) {
        String key = normalize(url);
        if (key.isBlank()) return null;
        return entries.stream()
                .filter(e -> "Link".equals(e.origen()) && key.equals(e.url()))
                .findFirst().orElse(null);
    }

    /** Clave de caché: minúsculas, sin espacios, sin esquema, sin "www." ni "/" final. */
    public static String normalize(String url) {
        if (url == null) return "";
        String u = url.trim().toLowerCase();
        u = u.replaceFirst("^https?://", "").replaceFirst("^www\\.", "");
        while (u.endsWith("/")) u = u.substring(0, u.length() - 1);
        return u;
    }

    private LeadHistoryEntry add(String nombre, String rubro, String canal,
                                 String elig, String origen, String url, Object resultado) {
        LeadHistoryEntry e = new LeadHistoryEntry(
                "H-" + seq.incrementAndGet(),
                blankOr(nombre, "Comercio sin nombre"),
                blankOr(rubro, "—"),
                blankOr(canal, "—"),
                blankOr(elig, "—"),
                LocalDateTime.now().withNano(0),
                origen,
                url,
                resultado);
        entries.add(0, e);
        return e;
    }

    private static String txt(JsonNode n, String field) {
        return n == null ? "" : n.path(field).asText("");
    }

    private static String blankOr(String v, String def) {
        return v == null || v.isBlank() ? def : v;
    }
}
