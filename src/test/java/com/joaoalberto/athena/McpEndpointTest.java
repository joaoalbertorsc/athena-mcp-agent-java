package com.joaoalberto.athena;

import static org.assertj.core.api.Assertions.assertThat;

import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import com.joaoalberto.athena.client.DataSourceClient;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class McpEndpointTest {

    @LocalServerPort
    private int port;

    @Test
    void searchToolPointsToAWidgetServedWithTheAthenaMimeType() {
        var tools = call("tools/list", "{}");
        var widget = call("resources/read", "{\"uri\":\"ui://widget/app.html\"}");

        assertThat(tools.<List<String>>read("$.result.tools[?(@.name=='search_places')]._meta['openai/outputTemplate']"))
                .containsExactly("ui://widget/app.html");
        assertThat(widget.<String>read("$.result.contents[0].mimeType")).isEqualTo("text/html+skybridge");
    }

    @Test
    void searchReturnsStructuredContent() {
        var result = call("tools/call", "{\"name\":\"search_places\",\"arguments\":{\"places\":[\"Toronto\"]}}");

        assertThat(result.<String>read("$.result.structuredContent.items[0].title")).isEqualTo("Toronto");
    }

    @Test
    void dataSourceFailureBecomesAToolError() {
        var result = call("tools/call", "{\"name\":\"get_place_details\",\"arguments\":{\"id\":\"999\"}}");

        assertThat(result.<Boolean>read("$.result.isError")).isTrue();
    }

    private DocumentContext call(String method, String params) {
        var request = "{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"%s\",\"params\":%s}".formatted(method, params);
        return JsonPath.parse(RestClient.create("http://localhost:" + port).post().uri("/mcp")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON, MediaType.TEXT_EVENT_STREAM)
                .body(request).retrieve().body(String.class));
    }

    @TestConfiguration
    static class FakeSource {
        @Bean
        @Primary
        DataSourceClient fakeClient() {
            return new FakeClient();
        }
    }
}
