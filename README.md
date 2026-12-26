# athena-mcp-agent-java

MCP server that brings live public data into [Athena AI](https://athenachat.bot) as an interactive widget,
built with Java 21, Spring Boot and Spring AI. The same solution in TypeScript lives in
[athena-mcp-agent-ts](https://github.com/joaoalbertorsc/athena-mcp-agent-ts).

The current example compares the weather of several cities using [Open-Meteo](https://open-meteo.com) (no API key).

## Architecture

```
Athena chat -> agent -> POST /mcp -> tools -> service -> client -> public API
                             |
                             +-> ui://widget/app.html (text/html+skybridge)
```

| Package | Responsibility |
| --- | --- |
| `config` | HTTP client, CORS, health check and properties |
| `mcp.tool` | Thin MCP tool handlers and their `openai/*` metadata |
| `mcp.resource` | Serves the widget HTML |
| `service` | Normalizes provider data into the widget contract |
| `client` | `DataSourceClient` port and its HTTP implementation |
| `dto` | Contract read by the widget |

## Tools

| Tool | Visibility | Purpose |
| --- | --- | --- |
| `search_places` | public | Finds cities and renders their current weather |
| `get_place_details` | private | 7-day forecast, called by the widget |

## Run

Only Docker is required. Tests run on every image build and use a fake data source (no network).

```bash
docker compose up --build
```

The MCP endpoint is `http://localhost:8788/mcp`.

## Deploy

`render.yaml` describes a free [Render](https://render.com) web service built from the `Dockerfile`.
The MCP URL is the service URL followed by `/mcp`.
