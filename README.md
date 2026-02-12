# AURA - Apollo Unified Reliability Assistant

**AI-Powered Operations Assistant for Engineering & Platform Teams**

AURA converts plain English questions into PromQL queries, executes them against Apollo Mimir (Prometheus-compatible time-series database), and returns intelligent summaries with recommended actions. Empowers engineering, platform, and SRE teams with instant operational insights. Built for the Deltek Cloud Architecture AI Hackathon 2026.

---

## Features

- **Natural Language Interface** - Ask questions in plain English, no PromQL knowledge required
- **Intent Detection** - Powered by Claude AI to understand 12+ query types
- **Automatic PromQL Generation** - Generates optimized PromQL queries following best practices
- **Intelligent Summarization** - Provides actionable insights and operational recommendations
- **Platform Knowledge** - Answers questions about Deltek Cloud Platform architecture
- **Mock Mode** - Fully functional demo mode without requiring Apollo Mimir access
- **Production-Ready Architecture** - Spring Boot 3.2.2 with Phase-2 Hybrid design

---

## Supported Intents

1. **SERVICE_HEALTH** - Check if a specific service is up
2. **CPU_USAGE** - Get CPU usage for a specific service
3. **MEMORY_USAGE** - Get memory usage for a specific service
4. **ERROR_RATE** - Get error rate for a specific service
5. **TOP_CPU_SERVICES** - Top 3 CPU consuming services across the platform
6. **TOP_MEMORY_SERVICES** - Top 3 memory consuming services
7. **UNHEALTHY_SERVICES** - List all unhealthy services

---

## Architecture

```
User Query (Plain English)
    ↓
ChatController (REST API)
    ↓
AuraService (Orchestrator)
    ├─→ ClaudeService.detectIntent()
    │   └─→ Claude API: Detect intent + Generate PromQL
    │
    ├─→ PrometheusService.executeQuery()
    │   └─→ Apollo Prometheus (or Mock)
    │
    └─→ ClaudeService.summarizeMetrics()
        └─→ Claude API: Summarize raw metrics
    ↓
ChatResponse (JSON)
```

---

## Prerequisites

- **Java 21** or higher
- **Maven 3.8+**
- **Claude API Key** (set as environment variable)

---

## Quick Start

### 1. Set Environment Variables

```bash
export CLAUDE_API_KEY="sk-ant-api03-..."
```

### 2. Build the Project

```bash
cd aura
mvn clean package
```

### 3. Run in Mock Mode (Default)

```bash
java -jar target/aura-0.1.0.jar
```

### 4. Test the API

```bash
# Health check
curl http://localhost:8080/api/v1/health

# Example query
curl -X POST http://localhost:8080/api/v1/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"Give me CPU usage of ppm-erm-data-service"}'
```

---

## API Reference

### POST /api/v1/chat

Process a natural language query about service health or metrics.

**Request:**
```json
{
  "message": "Give me CPU usage of ppm-erm-data-service"
}
```

**Response:**
```json
{
  "intent": "CPU_USAGE",
  "promqlQuery": "sum(rate(container_cpu_usage_seconds_total{service_name=\"ppm-erm-data-service\"}[5m]))",
  "summary": "Service is consuming 2.3 CPU cores (46% of requests). Current usage is within normal operating range.",
  "recommendedAction": "Monitor for sustained usage above 2 cores. Consider horizontal pod autoscaling if trend continues."
}
```

**Error Response (503):**
```json
{
  "error": "Claude API Unavailable",
  "message": "Connection timeout after 30s",
  "timestamp": "2026-02-12T10:30:00Z"
}
```

---

## Example Queries

### Service Health
```bash
curl -X POST http://localhost:8080/api/v1/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"Is ppm-erm-data-service healthy?"}'
```

### CPU Usage
```bash
curl -X POST http://localhost:8080/api/v1/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"Show me CPU usage for harmony-ui"}'
```

### Memory Usage
```bash
curl -X POST http://localhost:8080/api/v1/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"How much memory is document-agent using?"}'
```

### Top Services
```bash
curl -X POST http://localhost:8080/api/v1/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"What are the top 3 CPU consuming services?"}'
```

---

## Configuration

### application.yml

```yaml
apollo:
  prometheus:
    url: http://apollo-prometheus.deltek.cloud
    mock-enabled: true  # Toggle mock mode
    timeout: 10s

claude:
  api:
    key: ${CLAUDE_API_KEY}
    url: https://api.anthropic.com/v1/messages
    model: claude-3-5-sonnet-20241022
    max-tokens: 2048
    timeout: 30s
```

### Enable Real Prometheus

```bash
# Set environment variable
export APOLLO_PROMETHEUS_MOCK_ENABLED=false

# Or modify application.yml
apollo:
  prometheus:
    mock-enabled: false
```

---

## Development

### Project Structure

```
aura/
├── src/main/java/com/deltek/aura/
│   ├── controller/       # REST endpoints
│   ├── service/          # Business logic
│   ├── client/           # External API clients
│   ├── model/            # DTOs and enums
│   ├── config/           # Configuration
│   └── exception/        # Error handling
├── src/main/resources/
│   ├── application.yml   # Configuration
│   └── mock-data/        # Mock Prometheus responses
└── pom.xml
```

### Running Tests

```bash
mvn test
```

### Build Docker Image

```bash
docker build -t aura:0.1.0 .
docker run -e CLAUDE_API_KEY=$CLAUDE_API_KEY -p 8080:8080 aura:0.1.0
```

---

## Technology Stack

- **Spring Boot 3.2.2** - Application framework
- **Java 21** - Programming language
- **WebFlux** - Reactive HTTP client for external APIs
- **Jackson** - JSON processing
- **Lombok** - Boilerplate reduction
- **Maven** - Build tool
- **Claude API** - AI-powered intent detection and summarization
- **Prometheus** - Metrics storage and querying

---

## Roadmap

- [ ] Integration with real Apollo Prometheus
- [ ] Slack bot interface for ChatOps
- [ ] Historical trend analysis
- [ ] Cost estimation based on resource usage
- [ ] Alert recommendation engine
- [ ] Multi-cluster support
- [ ] Custom dashboard generation
- [ ] Grafana integration for visualization

---

## Contributing

This project was built for the Deltek AI Hackathon 2026. For questions or contributions, please contact the DevOps team.

---

## License

Internal Deltek project - All rights reserved.

---

## Acknowledgments

Built with:
- **Claude AI** (Anthropic) - For intelligent intent detection and summarization
- **Spring Framework** - For production-grade architecture
- **Apollo Prometheus** - For metrics storage (Deltek platform)

**Hackathon Team**: Deltek DevOps Engineering

---

## Support

For issues or questions:
1. Check the logs: `tail -f logs/aura.log`
2. Verify Claude API key is set: `echo $CLAUDE_API_KEY`
3. Test health endpoint: `curl http://localhost:8080/actuator/health`
4. Contact DevOps team for Apollo Prometheus access

---

**Version**: 0.1.0
**Last Updated**: 2026-02-12
