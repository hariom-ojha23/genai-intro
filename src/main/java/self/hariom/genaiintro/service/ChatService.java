package self.hariom.genaiintro.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import self.hariom.genaiintro.aitools.CalculatorTool;
import self.hariom.genaiintro.aitools.CurrencyExchangeTool;
import self.hariom.genaiintro.aitools.WeatherTool;
import self.hariom.genaiintro.dto.ChatResponse;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChatService {

    private final ChatClient chatClient;
    private final CalculatorTool  calculatorTool;
    private final WeatherTool weatherTool;
    private final CurrencyExchangeTool currencyExchangeTool;

    public ChatService(
            ChatClient.Builder chatClientBuilder,
            CalculatorTool calculatorTool,
            WeatherTool weatherTool,
            CurrencyExchangeTool currencyExchangeTool
    ) {
        this.chatClient = chatClientBuilder.build();
        this.calculatorTool = calculatorTool;
        this.weatherTool = weatherTool;
        this.currencyExchangeTool = currencyExchangeTool;
    }

    // Prompt for assistant to prevent answering unrelated queries
    private final String SYSTEM_PROMPT =
    """
        You are a helpful AI assistant with access to external tools.
        Follow these rules:
        1. For arithmetic calculations, always use calculator tool.
        2. For current weather information, always use weather tool.
        3. For live currency exchange rate, always use currency exchange tool.
        4. Never invent current weather or currency exchange rate.
        5. You may call multiple tools to solve multi-step problem.
        6. After receiving result from tool, reply to human naturally.
    """;

    /**
     * Keep history of the conversation
     */
    private final List<Message> chatHistory = new ArrayList<>();

    public Flux<String> chat(String message) {
        // Store message from user in history
        chatHistory.add(new UserMessage(message));

        StringBuilder fullResponse = new StringBuilder();

        // System + Conversation history
        return chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .tools(calculatorTool, weatherTool, currencyExchangeTool)
                .user(message)
                .messages(chatHistory)
                .stream()
                .content()
                .doOnNext(fullResponse::append)
                .doOnComplete(() -> {
                    chatHistory.add(new AssistantMessage(fullResponse.toString()));
                });
    }

}
