package self.hariom.genaiintro.aitools;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.regex.Pattern;

@Component
@Slf4j
public class CurrencyExchangeTool {

    private final RestClient restClient;
    private static final Pattern CURRENCY_CODE = Pattern.compile("[A-Za-z]{3}");

    public CurrencyExchangeTool(RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("https://api.frankfurter.dev")
                .build();
    }

    @Tool(description = "Get the latest exchange rate between two currencies")
    public String getExchangeRate(
            @ToolParam(description = "Source currency code. Example USD")
            String from,
            @ToolParam(description = "Target currency code. Example INR")
            String to
    ) {
        log.info("Converting exchange rate from {} to {}", from, to);

        if (isInvalidValidCurrency(from) || isInvalidValidCurrency(to)) {
            throw new IllegalArgumentException(
                    "Currency codes must contain exactly three letters"
            );
        }

        return restClient.get()
                .uri("/v2/rate/{from}/{to}", from, to)
                .retrieve()
                .body(String.class);
    }

    private boolean isInvalidValidCurrency(String currencyCode) {
        return currencyCode == null || !CURRENCY_CODE.matcher(currencyCode).matches();
    }
}
