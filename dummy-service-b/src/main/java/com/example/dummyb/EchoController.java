package com.example.dummyb;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
public class EchoController {

    @GetMapping("/echo")
    public Map<String, String> echo() {
        return Map.of(
                "service", "dummy-service-b",
                "timestamp", java.time.Instant.now().toString()
        );
    }
}