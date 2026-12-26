package com.joaoalberto.athena.mcp.tool;

import com.joaoalberto.athena.mcp.resource.WidgetResource;
import com.joaoalberto.athena.service.PlaceService;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import java.util.List;
import java.util.Map;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpTool.McpAnnotations;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.ai.mcp.annotation.context.MetaProvider;
import org.springframework.stereotype.Component;

@Component
public class PlaceTools {

    private static final int MAX_PLACES = 12;

    private final PlaceService service;

    PlaceTools(PlaceService service) {
        this.service = service;
    }

    @McpTool(
            name = "search_places",
            title = "Search places",
            description = "Use this when the user wants to see or compare the current weather of one or more cities. "
                    + "Renders an interactive widget.",
            annotations = @McpAnnotations(readOnlyHint = true, destructiveHint = false, openWorldHint = false),
            metaProvider = SearchMeta.class)
    public CallToolResult searchPlaces(
            @McpToolParam(description = "City names, e.g. [\"Toronto\", \"Montreal\"]. Up to 12.") List<String> places) {
        if (places.isEmpty() || places.size() > MAX_PLACES) {
            throw new IllegalArgumentException("Provide between 1 and " + MAX_PLACES + " places.");
        }
        var result = service.search(places);
        var missing = result.notFound().isEmpty() ? "" : " Not found: " + String.join(", ", result.notFound()) + ".";
        return respond(result, "Showing %d place(s) from %s.%s".formatted(result.items().size(), result.source(), missing));
    }

    @McpTool(
            name = "get_place_details",
            title = "Get place details",
            description = "Returns the 7-day forecast of one place. Called by the widget.",
            annotations = @McpAnnotations(readOnlyHint = true, destructiveHint = false, openWorldHint = false),
            metaProvider = DetailsMeta.class)
    public CallToolResult getPlaceDetails(@McpToolParam(description = "Place id returned by search_places") String id) {
        var details = service.getDetails(id);
        return respond(details, "Details for " + details.title() + ".");
    }

    private static CallToolResult respond(Object structuredContent, String text) {
        return CallToolResult.builder().structuredContent(structuredContent).addTextContent(text).build();
    }

    public static class SearchMeta implements MetaProvider {
        @Override
        public Map<String, Object> getMeta() {
            return Map.of(
                    "openai/outputTemplate", WidgetResource.URI,
                    "openai/widgetAccessible", true,
                    "openai/toolInvocation/invoking", "Fetching live data",
                    "openai/toolInvocation/invoked", "Live data ready");
        }
    }

    public static class DetailsMeta implements MetaProvider {
        @Override
        public Map<String, Object> getMeta() {
            return Map.of("openai/widgetAccessible", true, "openai/visibility", "private");
        }
    }
}
