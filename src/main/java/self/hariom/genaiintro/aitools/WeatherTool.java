package self.hariom.genaiintro.aitools;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@Slf4j
public class WeatherTool {

    private final RestClient restClient;
    private final String apiKey;

    public WeatherTool(RestClient.Builder builder, @Value("${weather.api.key}") String apiKey) {
        this.restClient = builder.baseUrl("https://api.weatherapi.com/v1").build();
        this.apiKey = apiKey;
    }

    @Tool(description = "Get the current weather of a city")
    public String getCurrentWeather(
            @ToolParam(description = "Name of the city") String cityName
    ) {
        log.info("Getting current weather of a city:  {}", cityName);

        return restClient.get()
                .uri(
                        uriBuilder -> uriBuilder
                                .path("/current.json")
                                .queryParam("key", apiKey)
                                .queryParam("q", cityName)
                                .build()
                )
                .retrieve()
                .body(String.class);
    }

}
