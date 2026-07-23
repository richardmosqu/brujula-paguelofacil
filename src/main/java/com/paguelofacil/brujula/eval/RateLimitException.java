package com.paguelofacil.brujula.eval;

/**
 * Gemini respondió 429 (límite del plan gratuito). Se separa de
 * {@link AnalysisException} para poder caer al resultado en caché si existe.
 */
public class RateLimitException extends AnalysisException {
    public RateLimitException(String message) {
        super(message);
    }
}
