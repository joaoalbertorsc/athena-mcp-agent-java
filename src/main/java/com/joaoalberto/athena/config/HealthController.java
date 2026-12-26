package com.joaoalberto.athena.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class HealthController {

    private final String version;

    HealthController(@Value("${app.version}") String version) {
        this.version = version.substring(0, Math.min(7, version.length()));
    }

    @GetMapping("/")
    String health() {
        return "ok " + version;
    }
}
