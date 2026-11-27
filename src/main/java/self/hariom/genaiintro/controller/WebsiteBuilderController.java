package self.hariom.genaiintro.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import self.hariom.genaiintro.dto.ChatRequest;
import self.hariom.genaiintro.dto.ChatResponse;
import self.hariom.genaiintro.service.WebsiteBuilderService;

@RestController
@RequestMapping("/generate")
@RequiredArgsConstructor
public class WebsiteBuilderController {

    private final WebsiteBuilderService websiteBuilderService;

    @PostMapping("/website")
    public ResponseEntity<ChatResponse> generateWebsite(
            @RequestBody ChatRequest request
            ) {
        return ResponseEntity.ok(websiteBuilderService.generate(request.getMessage()));
    }

}
