package com.paguelofacil.brujula.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.paguelofacil.brujula.data.LeadHistory;
import com.paguelofacil.brujula.domain.LeadHistoryEntry;
import com.paguelofacil.brujula.eval.AnalysisException;
import com.paguelofacil.brujula.eval.LinkAnalysisService;
import com.paguelofacil.brujula.eval.RateLimitException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Analiza el sitio web de un comercio con Gemini y guarda el lead en el
 * historial. Con caché por URL para que las demos no fallen por el límite 429:
 * si la URL ya se analizó, reutiliza el resultado guardado sin llamar a Gemini.
 */
@RestController
@RequestMapping("/api")
public class LinkController {

    private final LinkAnalysisService service;
    private final LeadHistory history;

    public LinkController(LinkAnalysisService service, LeadHistory history) {
        this.service = service;
        this.history = history;
    }

    /** ok + (análisis | error). fromCache = true si vino del historial (no de Gemini). */
    public record LinkResponse(boolean ok, String error, JsonNode analysis, boolean fromCache) {}

    @PostMapping("/analyze-link")
    public LinkResponse analyze(@RequestBody Map<String, Object> body) {
        String url = body.get("url") == null ? "" : String.valueOf(body.get("url"));
        boolean force = Boolean.TRUE.equals(body.get("force"));

        LeadHistoryEntry cached = history.findLinkByUrl(url);

        // 1) Ya analizada y no se fuerza → devuelve lo guardado, sin llamar a Gemini.
        if (cached != null && !force) {
            return new LinkResponse(true, null, asNode(cached), true);
        }

        // 2) Llama a Gemini (URL nueva, o "Volver a analizar").
        try {
            JsonNode analysis = service.analyze(url);
            history.addLink(analysis, url);
            return new LinkResponse(true, null, analysis, false);
        } catch (RateLimitException e) {
            // 3) Límite 429: si hay algo guardado para esa URL, se sirve; si no, error.
            if (cached != null) {
                return new LinkResponse(true, null, asNode(cached), true);
            }
            return new LinkResponse(false, e.getMessage(), null, false);
        } catch (AnalysisException e) {
            return new LinkResponse(false, e.getMessage(), null, false);
        } catch (Exception e) {
            return new LinkResponse(false, "No pudimos completar el análisis. Inténtalo de nuevo.", null, false);
        }
    }

    private static JsonNode asNode(LeadHistoryEntry entry) {
        return entry.resultado() instanceof JsonNode n ? n : null;
    }
}
