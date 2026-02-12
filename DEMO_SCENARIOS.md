# AURA Demo Scenarios - Production-Grade Observability

## 🎯 Overview

AURA now includes **realistic, production-grade mock data** for multiple Deltek Cloud Platform services across Java (Spring Boot) and Python (FastAPI) stacks.

---

## 🏗️ Service Catalog

### Java Services (Spring Boot)

| Service | Description | Baseline | Current State |
|---------|-------------|----------|---------------|
| **ppm-erm-data-service** | ERM data aggregation | 2.0 cores, 4GB | Normal (2.34 cores, 4GB) |
| **ppm-provisioning-service** | Customer provisioning | 1.5 cores, 3GB | Normal |
| **ppm-cobra-data-service** | COBRA data ingestion | 3.5 cores, 6.5GB | **HIGH LOAD** (3.47 cores, 87%) |
| **ppm-cobra-process-service** | COBRA business logic | 3.2 cores, 5.8GB | **HIGH LOAD** (3.18 cores, 80%) |
| **ppm-cobra-excel-reporting** | Excel report generation | 2.8 cores, 5.2GB | **HIGH LOAD** (2.85 cores, 85%) |
| **document-agent** | Document processing | 1.8 cores, 3.5GB | Normal |

### Python Services (FastAPI)

| Service | Description | Baseline | Current State |
|---------|-------------|----------|---------------|
| **ppm-erm-agent** | ERM data collection agent | 0.8 cores, 1.2GB | Normal (0.82 cores, 1.2GB) |
| **ppm-erm-mcp** | Model Context Protocol server | 1.2 cores, 2.0GB | Normal |

---

## 🎬 Demo Scenario 1: High-Load Detection (COBRA Services)

### User Query:
```
"Show me top 3 CPU consuming services"
```

### Expected Response:
**Intent:** `TOP_CPU_SERVICES`

**PromQL:**
```promql
topk(3, sum(rate(container_cpu_usage_seconds_total[5m])) by (service_name))
```

**Mock Data Returns:**
1. **ppm-cobra-data-service**: 3.47 cores (87% utilization)
2. **ppm-cobra-process-service**: 3.18 cores (80% utilization)
3. **ppm-cobra-excel-reporting**: 2.85 cores (85% utilization)

**AI Insight (Claude):**
> "The COBRA service suite is experiencing sustained high CPU utilization across all three core components. ppm-cobra-data-service is at 87% (3.47 cores), indicating peak batch processing load. All three services are above 80% sustained utilization, which typically indicates resource saturation during high-throughput operations."

**Recommended Action (Deltek Cloud Platform-aware):**
> "IMMEDIATE: Scale COBRA services horizontally via HPA (Horizontal Pod Autoscaler). Recommend configuration: target 70% CPU utilization, min 3 replicas, max 8 replicas per service. Update Crossplane claims to increase CPU limits from 4 cores to 6 cores for headroom. Monitor JVM GC pressure - if GC time >10%, consider increasing heap size. Review batch processing schedule to stagger peak loads across services."

**Key Points to Highlight:**
- ✅ Detects high-load scenario across multiple related services
- ✅ Provides context (batch processing is expected)
- ✅ Recommends Deltek Cloud Platform tools (HPA, Crossplane)
- ✅ Specific configuration guidance
- ✅ Mentions monitoring and validation steps

---

## 🎬 Demo Scenario 2: Service-Specific Deep Dive (Java)

### User Query:
```
"Give me CPU usage of ppm-cobra-data-service"
```

### Expected Response:
**Intent:** `CPU_USAGE`

**PromQL:**
```promql
sum(rate(container_cpu_usage_seconds_total{service_name="ppm-cobra-data-service"}[5m]))
```

**Mock Data Returns:**
- **Current**: 3.47 cores
- **Utilization**: 86.8%
- **Baseline**: 2.5 cores (39% above baseline)
- **JVM Heap**: 5.2GB / 6.0GB (87%)
- **GC Time**: 8.2% (WARNING)
- **Thread Count**: 245

**AI Insight (Claude):**
> "Service ppm-cobra-data-service is consuming 3.47 CPU cores (87% utilization). This is 39% above baseline during peak processing. JVM heap usage at 5.2GB (87% of max) with 8.2% time in GC, indicating memory pressure. The service is handling high throughput but approaching resource limits."

**Recommended Action:**
> "IMMEDIATE: Scale horizontally via HPA (target 70% CPU utilization, min 3, max 8 replicas). Update Crossplane claim to increase memory limit from 6GB to 8GB. Investigate GC pressure - consider tuning JVM heap size (increase to 7GB) or reviewing object retention patterns. Profile with Java Flight Recorder to identify allocation hotspots. Monitor for 24h post-scaling to validate effectiveness."

**Key Points to Highlight:**
- ✅ Rich context: JVM-specific metrics (heap, GC, threads)
- ✅ Correlates multiple signals (CPU + memory + GC)
- ✅ Provides immediate action (HPA) + investigation steps (profiling)
- ✅ Mentions specific tools (Java Flight Recorder, Crossplane)
- ✅ Includes validation step (monitor 24h)

---

## 🎬 Demo Scenario 3: Cross-Stack Comparison (Python vs Java)

### User Query 1:
```
"Give me CPU usage of ppm-erm-agent"
```

**Mock Data Returns (Python):**
- **Current**: 0.82 cores
- **Utilization**: 41%
- **Runtime**: Python 3.11, FastAPI
- **Worker Processes**: 4
- **Async Tasks Pending**: 23
- **Event Loop Latency**: 2.3ms

**AI Insight:**
> "Python service ppm-erm-agent is consuming 0.82 CPU cores (41% utilization), operating within healthy parameters. With 4 worker processes and 23 async tasks pending, the service is handling load efficiently. Event loop latency at 2.3ms indicates good responsiveness."

**Recommended Action:**
> "Service is HEALTHY. Current utilization is well within capacity. No immediate action required. Consider implementing HPA for future growth (target 60% CPU, min 2, max 6 replicas). Monitor async task queue - if pending tasks exceed 100 consistently, consider increasing worker count via Knative concurrency settings."

### User Query 2 (Compare):
```
"Give me CPU usage of ppm-erm-data-service"
```

**Mock Data Returns (Java):**
- **Current**: 2.34 cores
- **Utilization**: 58.5%
- **JVM Heap**: 2.8GB / 4.0GB (70%)

**Key Points to Highlight:**
- ✅ Shows different metric profiles for Python vs Java
- ✅ Python: Worker processes, event loop, async tasks
- ✅ Java: JVM heap, GC metrics, thread count
- ✅ Adapts recommendations to tech stack
- ✅ Demonstrates cross-stack observability

---

## 🎬 Demo Scenario 4: Memory Pressure Analysis

### User Query:
```
"What are the top memory consuming services?"
```

### Expected Response:
**Intent:** `TOP_MEMORY_SERVICES`

**PromQL:**
```promql
topk(3, sum(container_memory_usage_bytes) by (service_name))
```

**Mock Data Returns:**
1. **ppm-cobra-data-service**: 6.5GB (81% of 8GB limit)
2. **ppm-cobra-process-service**: 5.8GB (73% of 8GB limit)
3. **ppm-cobra-excel-reporting**: 5.2GB (87% of 6GB limit)

**AI Insight:**
> "COBRA service suite is consuming significant memory: ppm-cobra-data-service at 6.5GB (81%), ppm-cobra-process-service at 5.8GB (73%), and ppm-cobra-excel-reporting at 5.2GB (87% of limit - CRITICAL). The Excel reporting service is approaching OOMKill risk."

**Recommended Action:**
> "URGENT: Update Crossplane claim for ppm-cobra-excel-reporting to increase memory limit from 6GB to 8GB immediately to prevent OOMKill. For all three services, review memory leak potential with heap dumps. Consider implementing memory-efficient streaming for large Excel generation instead of in-memory buffering. Enable JVM memory alerts at 80% heap usage via Prometheus alerting rules."

**Key Points to Highlight:**
- ✅ Identifies critical risk (87% = OOMKill danger)
- ✅ Prioritizes urgent action (Excel service first)
- ✅ Provides architectural guidance (streaming vs buffering)
- ✅ Mentions alerting setup for proactive monitoring
- ✅ Uses Deltek Cloud Platform tools (Crossplane claims)

---

## 🎬 Demo Scenario 5: Multi-Metric Analysis

### User Query:
```
"How is ppm-erm-data-service performing?"
```

(This query is intentionally vague to show AURA's intelligence)

**Expected Flow:**
1. Claude detects ambiguous query
2. Defaults to `CPU_USAGE` or `SERVICE_HEALTH` intent
3. Returns comprehensive view

**Bonus:** You can ask follow-up queries:
```
"What about memory?"
"Show me error rate"
"What's the latency like?"
```

**Key Points to Highlight:**
- ✅ Handles vague queries gracefully
- ✅ Suggests follow-up questions
- ✅ Can build conversation context (future enhancement)

---

## 🎬 Demo Scenario 6: Unhealthy Service Detection

### User Query:
```
"List all unhealthy services"
```

### Expected Response:
**Intent:** `UNHEALTHY_SERVICES`

**PromQL:**
```promql
up == 0
```

**Mock Data Returns:**
- **ppm-legacy-import-service**: DOWN
  - Reason: CrashLoopBackOff
  - Restart Count: 12
  - Last Error: OOMKilled
  - Downtime: 23 minutes

**AI Insight:**
> "One service is currently unhealthy: ppm-legacy-import-service has been in CrashLoopBackOff for 23 minutes with 12 restart attempts. The pod is being OOMKilled, indicating it's exceeding its memory limit. Health score: 97.9% (46/47 services healthy)."

**Recommended Action:**
> "INCIDENT: Immediate investigation required. Service is being OOMKilled - check memory limit in Crossplane claim. Review recent deployments for memory leak introduction. Examine pod logs: kubectl logs -n deltekcloud-production-prod-iad-1 ppm-legacy-import-service-<pod> --previous. Consider rolling back to last known good version if recent deployment. Update memory limit via Crossplane claim if legitimate usage increase."

**Key Points to Highlight:**
- ✅ Identifies root cause (OOMKilled)
- ✅ Provides specific kubectl command for investigation
- ✅ Suggests rollback strategy
- ✅ Mentions Crossplane for resource updates
- ✅ Includes health score context (97.9%)

---

## 🎯 Demo Script (5-Minute Hackathon Presentation)

### Minute 1: Introduction
"AURA is your AI-powered SRE copilot for the Deltek Cloud Platform. It understands our infrastructure - OCI, Crossplane, Knative - and provides actionable recommendations."

### Minute 2: High-Load Detection
**Query:** "Show me top 3 CPU consuming services"
**Show:** COBRA services all above 80% CPU
**Highlight:** AI recognizes this is expected during batch processing and recommends HPA + Crossplane scaling

### Minute 3: Deep Dive
**Query:** "Give me CPU usage of ppm-cobra-data-service"
**Show:** Detailed JVM metrics (heap, GC, threads)
**Highlight:** AI correlates CPU + memory + GC pressure and recommends specific tuning

### Minute 4: Cross-Stack Observability
**Query:** "Give me CPU usage of ppm-erm-agent"
**Show:** Python-specific metrics (event loop, async tasks, workers)
**Highlight:** Different metric profiles for Python vs Java, adapted recommendations

### Minute 5: Incident Response
**Query:** "List all unhealthy services"
**Show:** OOMKilled service with investigation steps
**Highlight:** AI provides kubectl commands, rollback strategy, Crossplane updates

---

## 🔧 Configuration

All mock data is pre-configured. To use:

1. **Ensure mock mode is enabled** (default):
   ```yaml
   # src/main/resources/application.yml
   apollo:
     prometheus:
       mock-enabled: true
   ```

2. **Start AURA**:
   ```bash
   export CLAUDE_API_KEY="sk-ant-..."
   mvn spring-boot:run
   ```

3. **Open Web UI**:
   ```
   http://localhost:8080/
   ```

4. **Try any scenario above** - just type or click example queries!

---

## 📊 Mock Data Files

| File | Description | Service(s) |
|------|-------------|------------|
| `top-cpu-high-load.json` | Top 3 CPU services showing COBRA load | COBRA suite |
| `ppm-cobra-data-service-cpu-high.json` | High CPU state with JVM metrics | COBRA data |
| `ppm-cobra-process-service-cpu-high.json` | High CPU state with JVM metrics | COBRA process |
| `ppm-erm-agent-cpu.json` | Python service with worker metrics | ERM agent |
| `ppm-erm-agent-memory.json` | Python memory with GC stats | ERM agent |
| `ppm-erm-data-service-cpu.json` | Normal Java service metrics | ERM data |
| `ppm-erm-data-service-memory.json` | Java memory with JVM heap | ERM data |
| `top-memory-services.json` | Top 3 memory consumers | COBRA suite |
| `unhealthy-services.json` | OOMKilled service example | Legacy import |
| `http-requests-rate.json` | Request throughput metrics | Generic |
| `latency-p95.json` | P95 latency metrics | Generic |
| `error-rate-low.json` | Error rate (healthy) | Generic |
| `services-catalog.json` | Service metadata and baselines | All services |

---

## 🌟 Key Demo Talking Points

### Technical Depth
- ✅ **Realistic data**: Based on actual production service patterns
- ✅ **Multi-stack**: Java (Spring Boot) + Python (FastAPI)
- ✅ **Rich context**: JVM metrics, async tasks, event loops
- ✅ **Intelligent routing**: Service-specific mock data selection

### Platform Integration
- ✅ **Crossplane mentions**: Update claims for scaling
- ✅ **HPA configuration**: Specific min/max/target values
- ✅ **Knative settings**: Concurrency configuration
- ✅ **Kubectl commands**: Ready-to-run investigation steps

### SRE Best Practices
- ✅ **Root cause analysis**: Correlates multiple signals
- ✅ **Proactive monitoring**: Suggests alerting rules
- ✅ **Validation steps**: "Monitor for 24h post-scaling"
- ✅ **Incident response**: Rollback strategies, investigation paths

---

## 🚀 Future Enhancements (Post-Hackathon)

- [ ] **Real Apollo Prometheus**: Connect to actual metrics
- [ ] **Historical trends**: "Show me CPU trend over last 7 days"
- [ ] **Correlation analysis**: "Which services spiked together?"
- [ ] **Cost attribution**: "What's the cost impact of this usage?"
- [ ] **Automated remediation**: "Auto-scale if CPU >80% for 15 min"
- [ ] **Slack integration**: Ask AURA from Slack channels

---

**Last Updated:** 2026-02-12
**Status:** ✅ Ready for Demo
**Wow Factor:** 🌟🌟🌟🌟🌟
