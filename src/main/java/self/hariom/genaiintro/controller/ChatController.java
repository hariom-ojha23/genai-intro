package self.hariom.genaiintro.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import self.hariom.genaiintro.dto.ChatRequest;
import self.hariom.genaiintro.dto.ChatResponse;
import self.hariom.genaiintro.service.ChatService;

@CrossOrigin("*")
@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService summarizeService;

    @PostMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chat(
            @RequestBody ChatRequest request
    ) {
        return summarizeService.chat(request.getMessage());
    }

}
