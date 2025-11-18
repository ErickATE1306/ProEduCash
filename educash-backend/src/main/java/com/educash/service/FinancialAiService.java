package com.educash.service;

import com.educash.model.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class FinancialAiService {
    private static final Logger logger = LoggerFactory.getLogger(FinancialAiService.class);

    @Value("AIzaSyDZ2vq6O5FqvSvjOXzwH5JzLE51bHxrdJw")
    private String geminiApiKey;

    @Value("${gemini.model:gemini-1.5-flash}")
    private String geminiModel;

    public AiAdvice analyzeTransactions(List<Transaction> transactions) {
        if (geminiApiKey == null || geminiApiKey.isBlank()) {
            return buildFallbackAdvice("No hay API key de Gemini configurada. Define GEMINI_API_KEY para habilitar el análisis por IA.");
        }

        String transactionText = transactions.stream()
                .map(tx -> tx.getDate() + " - " + tx.getDescription() + " : $" + tx.getAmount())
                .collect(Collectors.joining("\n"));

        try {
                RestClient client = RestClient.builder()
                    .baseUrl("https://generativelanguage.googleapis.com/v1beta")
                    .build();

            Map<String, Object> body = Map.of(
                    "contents", List.of(Map.of(
                            "role", "user",
                            "parts", List.of(Map.of("text", "Analiza estas transacciones y da consejos financieros claros y prácticos:\n" + transactionText))
                    )),
                    "generationConfig", Map.of(
                            "temperature", 0.2
                    )
            );

            // Lista de modelos a intentar en orden
            List<String> candidates = new java.util.ArrayList<>();
            String model = geminiModel;
            candidates.add(model);
            if (model.endsWith("-latest")) {
                candidates.add(model.replace("-latest", ""));
                candidates.add(model.replace("-latest", "-001"));
            } else {
                candidates.add(model + "-latest");
                candidates.add(model + "-001");
            }
            // Fallbacks conocidos
            candidates.add("gemini-2.5-flash");
            candidates.add("gemini-2.5-pro");
            candidates.add("gemini-2.0-flash-exp");
            candidates.add("gemini-2.0-flash");
            candidates.add("gemini-2.0-pro");
            candidates.add("gemini-1.5-pro-latest");
            candidates.add("gemini-1.5-pro-001");
            candidates.add("gemini-1.5-pro");
            candidates.add("gemini-1.5-flash-001");
            candidates.add("gemini-1.5-flash");
            candidates.add("gemini-1.0-pro-latest");
            candidates.add("gemini-1.0-pro");

            for (String candidate : candidates) {
                String url = "/models/" + candidate + ":generateContent?key=" + geminiApiKey;
                try {
                    GeminiResponse response = client.post()
                            .uri(url)
                            .contentType(MediaType.APPLICATION_JSON)
                            .accept(MediaType.APPLICATION_JSON)
                            .body(body)
                            .retrieve()
                            .body(GeminiResponse.class);

                    String adviceText = null;
                    if (response != null && response.candidates != null && !response.candidates.isEmpty()) {
                        GeminiResponse.Candidate c = response.candidates.get(0);
                        if (c != null && c.content != null && c.content.parts != null && !c.content.parts.isEmpty()) {
                            GeminiResponse.Part p = c.content.parts.get(0);
                            adviceText = p != null ? p.text : null;
                        }
                    }

                    if (adviceText != null && !adviceText.isBlank()) {
                        return new AiAdvice(
                                "Análisis generado por IA (" + candidate + ")",
                                List.of(adviceText.trim()),
                                "low"
                        );
                    } else {
                        logger.info("Modelo {} respondió sin texto útil; probando siguiente…", candidate);
                    }
                } catch (RestClientResponseException ex) {
                    HttpStatusCode status = ex.getStatusCode();
                    if (status != null && status.value() == 404) {
                        logger.warn("Modelo no disponible en v1: {} — 404; probando siguiente…", candidate);
                        continue; // probar el siguiente modelo
                    } else {
                        logger.warn("Error HTTP al invocar Gemini con {}: {} - {}", candidate, status, ex.getResponseBodyAsString());
                        return buildFallbackAdvice("Error al usar Gemini. Se usa análisis básico.");
                    }
                } catch (Exception ex) {
                    logger.warn("Error al invocar Gemini con {}: {}", candidate, ex.getMessage());
                    return buildFallbackAdvice("Error al usar Gemini. Se usa análisis básico.");
                }
            }

            return buildFallbackAdvice("Ningún modelo de Gemini devolvió contenido válido.");

        } catch (Exception e) {
            logger.warn("Fallo inesperado al preparar llamada a Gemini: {}", e.getMessage());
            return buildFallbackAdvice("Error al usar Gemini. Se usa análisis básico.");
        }
    }

    private AiAdvice buildFallbackAdvice(String summary) {
        return new AiAdvice(
                summary,
                List.of(
                        "Revisa tus gastos fijos y variables del último mes.",
                        "Define un porcentaje de ahorro objetivo y ajústalo a tus ingresos actuales.",
                        "Evita compras impulsivas y registra todas tus transacciones para ver patrones."
                ),
                "low"
        );
    }

    public static class AiAdvice {
        private String summary;
        private List<String> tips;
        private String riskLevel;

        public AiAdvice() { }

        public AiAdvice(String summary, List<String> tips, String riskLevel) {
            this.summary = summary;
            this.tips = tips;
            this.riskLevel = riskLevel;
        }

        public String getSummary() { return summary; }
        public void setSummary(String summary) { this.summary = summary; }

        public List<String> getTips() { return tips; }
        public void setTips(List<String> tips) { this.tips = tips; }

        public String getRiskLevel() { return riskLevel; }
        public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
    }

    // DTOs mínimos para respuesta de Gemini
    static class GeminiResponse {
        public List<Candidate> candidates;
        static class Candidate { public Content content; }
        static class Content { public List<Part> parts; }
        static class Part { public String text; }
    }
}
