package hr.algebra.recipemealplanning.ai;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.ai")
public record AiProperties(String baseUrl, String model, String apiKey, int maxTokens, Boolean enabled, Boolean stub) {
    public AiProperties {
        baseUrl = baseUrl == null || baseUrl.isBlank() ? "http://tower:4043/v1" : baseUrl.strip();
        model = model == null || model.isBlank() ? "pool/auto" : model.strip();
        apiKey = apiKey == null ? "pool" : apiKey;
        maxTokens = maxTokens <= 0 ? 4000 : maxTokens;
        enabled = enabled == null ? Boolean.TRUE : enabled;
        stub = stub == null ? Boolean.FALSE : stub;
    }
}
