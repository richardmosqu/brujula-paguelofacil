# Brújula PF

**El rumbo correcto para cada cliente.** Asistente de evaluación de leads para el
equipo comercial de PagueloFacil. El asesor ingresa los datos de un comercio
prospecto (o el link de su sitio) y la herramienta devuelve un análisis listo
para vender.

App Spring Boot **independiente** (Java 21 + Spring Boot 3, frontend vanilla
HTML/CSS/JS + SVG). Sin dependencias pesadas.

## Cómo correr

```bash
mvn spring-boot:run
# http://localhost:8090   (usa la variable PORT en la nube)
```

## Funciones

- **Evaluar lead (manual):** rubro, tamaño, volumen, canal y necesidad → tres
  salidas: validación de elegibilidad, portafolio priorizado de servicios PF y
  estrategia comercial. Motor de reglas determinista detrás de la interfaz
  `LeadEvaluator` (con `AiLeadEvaluator` como placeholder para IA futura).
- **Analizar por link (IA):** pega la URL del sitio del comercio y se analiza con
  **Google Gemini** (perfil, elegibilidad, portafolio y estrategia de afiliación).
- **Historial de leads** (en memoria) con filtros y reapertura del análisis.
- **Base de conocimiento** editable: rubros permitidos/no permitidos, catálogo de
  servicios, ángulos de venta y objeciones.

## Variables de entorno

| Variable | Descripción | Default |
| --- | --- | --- |
| `GEMINI_API_KEY` | API key de Google Gemini (Google AI Studio). Requerida para "Analizar por link". | — |
| `GEMINI_MODEL` | Modelo de Gemini a usar. | `gemini-2.0-flash-lite` |
| `PORT` | Puerto del servidor. | `8090` |

```bash
# Ejemplo con IA por link:
GEMINI_API_KEY=tu_api_key mvn spring-boot:run
```

> El análisis por link trata el contenido de la página como datos no confiables
> (ignora instrucciones embebidas). El historial y la base de conocimiento viven
> en memoria y se reinician al reiniciar la app.
