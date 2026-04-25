package com.workflow.controller;

import com.workflow.model.User;
import com.workflow.service.AiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/workflow-ai")
@RequiredArgsConstructor
public class WorkflowAiController {

    private final AiService aiService;

    @GetMapping("/whoami")
    public ResponseEntity<Map<String, Object>> whoAmI(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(Map.of(
                "id", user != null ? user.getId() : "",
                "email", user != null ? user.getEmail() : "",
                "role", user != null ? user.getRole().name() : ""
        ));
    }

    @PostMapping("/echo")
    public ResponseEntity<Map<String, Object>> echo(@RequestBody Map<String, Object> body,
                                                    @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(Map.of(
                "ok", true,
                "role", user != null ? user.getRole().name() : "",
                "keys", body.keySet()
        ));
    }

    @PostMapping("/diagram-command")
    public ResponseEntity<Map<String, Object>> diagramCommand(@RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(aiService.processDiagramCommand(body));
    }

    @PostMapping("/bottleneck-analysis")
    public ResponseEntity<Map<String, Object>> bottleneckAnalysis(@RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(aiService.analyzeBottlenecks(body));
    }

    @PostMapping("/worky-suggestions")
    public ResponseEntity<Map<String, Object>> workySuggestions(@RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(aiService.analyzeWorkyAssistant(body));
    }
}
