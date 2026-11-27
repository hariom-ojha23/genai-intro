package self.hariom.genaiintro.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import self.hariom.genaiintro.aitools.WebsiteTools;
import self.hariom.genaiintro.dto.ChatResponse;

import java.util.ArrayList;
import java.util.List;

@Service
public class WebsiteBuilderService {

    private final ChatClient chatClient;
    private final WebsiteTools websiteTools;

    public WebsiteBuilderService(
            ChatClient.Builder chatClientBuilder,
            WebsiteTools websiteTools
    ) {
        this.chatClient = chatClientBuilder.build();
        this.websiteTools = websiteTools;
    }

    // Prompt for assistant to prevent answering unrelated queries
    private final String SYSTEM_PROMPT =
            """
                You are an expert frontend website developer.
                Your job is to create complete static website using the available tools.
                Follow these rules:
                1. Create a separate directory for every website.
                2. Create index.html.
                3. Create styles.css.
                4. Create script.js when javascript is useful
                5. Build modern beautiful and responsive websites.
                6. Use only html, css & vanilla javascript.
                7. Do not just return website code in your response. Actually create file using tools.
                8. After creating the website, list the project files.
                9. Read important files again if needed and fix obvious problems.
                10. Finish only when the complete website has been created.
            """;

    /**
     * Keep history of the conversation
     */
    private final List<Message> chatHistory = new ArrayList<>();

    public ChatResponse generate(String message) {
        // Store message from user in history
        chatHistory.add(new UserMessage(message));

        String output = chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .messages(chatHistory)
                .tools(websiteTools)
                .call()
                .content();

        ChatResponse chatResponse = new ChatResponse();
        chatResponse.setMessage(output);

        // Store reply from assistant in history
        chatHistory.add(new AssistantMessage(output));

        return chatResponse;
    }
}
