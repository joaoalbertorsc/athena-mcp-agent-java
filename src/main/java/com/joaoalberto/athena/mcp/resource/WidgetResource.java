package com.joaoalberto.athena.mcp.resource;

import io.modelcontextprotocol.spec.McpSchema.ReadResourceResult;
import io.modelcontextprotocol.spec.McpSchema.TextResourceContents;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.springframework.ai.mcp.annotation.McpResource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component
public class WidgetResource {

    public static final String URI = "ui://widget/app.html";

    private static final String MIME_TYPE = "text/html+skybridge";
    private static final Map<String, Object> META = Map.of(
            "openai/widgetPrefersBorder", true,
            "openai/widgetDescription", "Interactive list of places with live weather. The user can filter, sort, "
                    + "switch to a map and open a 7-day forecast, so do not repeat the data in text.",
            "openai/widgetCSP", Map.of(
                    "connect_domains", List.of(),
                    "resource_domains", List.of("https://unpkg.com", "https://tile.openstreetmap.org")));

    private final String html;

    WidgetResource(@Value("classpath:widget/app.html") Resource file) throws IOException {
        this.html = file.getContentAsString(StandardCharsets.UTF_8);
    }

    @McpResource(name = "app-widget", uri = URI, mimeType = MIME_TYPE, description = "Weather explorer widget")
    public ReadResourceResult widget() {
        return new ReadResourceResult(List.of(new TextResourceContents(URI, MIME_TYPE, html, META)));
    }
}
