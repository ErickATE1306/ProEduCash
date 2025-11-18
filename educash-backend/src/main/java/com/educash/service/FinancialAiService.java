package com.educash.service;

import com.educash.model.Transaction;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.ai.openai.api.OpenAiApi.ChatCompletionRequest;
import org.springframework.ai.openai.api.OpenAiApi.ChatCompletionMessage;
import org.springframework.ai.openai.api.OpenAiApi.ChatCompletion;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class FinancialAiService {

    @Value("${spring.ai.openai.api-key}")
    private String openAiApiKey;

    public AiAdvice analyzeTransactions(List<Transaction> transactions) {
        // Construir el texto de las transacciones
        String transactionText = transactions.stream()
                .map(tx -> tx.getDate() + " - " + tx.getDescription() + " : $" + tx.getAmount())
                .collect(Collectors.joining("\n"));

        try {
            // Crear cliente OpenAI
            OpenAiApi openAiApi = OpenAiApi.builder()
                    .apiKey(openAiApiKey)
                    .build();

            // Crear mensaje del usuario
            ChatCompletionMessage userMessage = new ChatCompletionMessage(
                    null,
                    ChatCompletionMessage.Role.USER,
                    "Analiza estas transacciones y da consejos financieros claros y prácticos:\n" + transactionText,
                    null, null, null, null, null
            );

            // Crear solicitud de chat (revisa la firma exacta según tu versión)
            // Crear solicitud de chat usando el constructor disponible
ChatCompletionRequest request = new ChatCompletionRequest(
        List.of(userMessage),
        "gpt-3.5-turbo",  // o el modelo que tengas disponible
        0.2,              // temperatura
        false             // stream (false porque no usas streaming)
);



            // Llamada a la API
            ResponseEntity<ChatCompletion> response = openAiApi.chatCompletionEntity(request);

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                // Si OpenAI respondió error (ej. 429) o body null, devolvemos fallback
                return buildFallbackAdvice("No se pudo obtener respuesta de OpenAI (status: " 
                        + response.getStatusCode().value() + ").");
            }

            ChatCompletion completion = response.getBody();

            if (completion.choices() == null || completion.choices().isEmpty()) {
                return buildFallbackAdvice("OpenAI no devolvió consejos válidos.");
            }

            String adviceText = completion.choices().get(0).message().content();
            return new AiAdvice(
                    "Análisis generado por IA",
                    List.of(adviceText.trim()),
                    "low"
            );

        } catch (Exception e) {
            // Aquí caen errores de red, 429 insufficient_quota, etc.
            e.printStackTrace(); // log para debug

            String msg = e.getMessage();
            if (msg != null && msg.contains("insufficient_quota")) {
                return buildFallbackAdvice("Límite de cuota de OpenAI alcanzado. Se usa análisis básico.");
            }

            return buildFallbackAdvice("Error al usar OpenAI. Se usa análisis básico.");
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
}
