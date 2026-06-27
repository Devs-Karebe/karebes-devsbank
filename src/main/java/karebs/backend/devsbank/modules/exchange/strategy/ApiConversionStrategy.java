package karebs.backend.devsbank.modules.exchange.strategy;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Slf4j
@Component
@RequiredArgsConstructor
public class ApiConversionStrategy implements ConversionStrategy {

    @Value("${app.cambio.api-key}")
    private String apiKey;

    @Value("${app.cambio.api-url}")
    private String apiUrl;

    @Value("${app.cambio.timeout-segundos}")
    private int timeoutSeconds;

    private final HttpClient httpClient;

    @Override
    public BigDecimal getRate(String sourceCurrency, String targetCurrency) {
        try {
            String url = apiUrl + apiKey + "/pair/" + sourceCurrency + "/" + targetCurrency;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new RuntimeException("API returned status: " + response.statusCode());
            }

            return parseRate(response.body());

        } catch (Exception e) {
            log.warn("Exchange API unavailable: {}", e.getMessage());
            throw new RuntimeException("Exchange API unavailable", e);
        }
    }

    @Override
    public boolean isAvailable() {
        try {
            String url = apiUrl + apiKey + "/pair/USD/BRL";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200;

        } catch (Exception e) {
            log.warn("Exchange API health check failed: {}", e.getMessage());
            return false;
        }
    }

    private BigDecimal parseRate(String json) {

        int index = json.indexOf("\"conversion_rate\"");
        if (index == -1) {
            throw new RuntimeException("Field conversion_rate not found in response");
        }
        int colon = json.indexOf(":", index);
        int comma = json.indexOf(",", colon);
        int brace = json.indexOf("}", colon);
        int end = comma != -1 && comma < brace ? comma : brace;
        String rateStr = json.substring(colon + 1, end).trim();
        return new BigDecimal(rateStr);
    }
}