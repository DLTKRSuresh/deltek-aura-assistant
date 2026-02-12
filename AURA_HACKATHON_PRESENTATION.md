# Deltek Cloud Architecture Group AI Hackathon 2026

## AURA - Apollo Unified Reliability Assistant
### AI-Powered Operations Assistant for Engineering & Platform Teams

---

# What is AURA

## AURA = Apollo + AI

**AURA is an AI-powered Operations Assistant that:**

1. Understands plain English
2. Generates PromQL dynamically
3. Queries Apollo Mimir (Prometheus-compatible time-series database)
4. Interprets metrics with context
5. Provides operational guidance

**Not just data. Actionable intelligence.**

---

# What AURA Solves

## From Data to Intelligence
## Bridging the **interpretation gap** in observability

**AURA addresses the architectural gap between data availability and operational insight:**

**What AURA Eliminates:**
- Context switching across Grafana, Prometheus, and logs
- Manual PromQL query construction
- Raw metric interpretation under pressure
- Time lost navigating dashboards during incidents

**What AURA Delivers:**
- **⚡ Instant MTTR Reduction** - Natural language to actionable insight
- **🎯 Operational Efficiency** - Direct answers, no tool hopping
- **💡 Intelligence Layer** - AI transforms metrics into guidance

Metrics exist. Dashboards exist. Alerts exist.
**AURA makes them conversational.**

---

# The Opportunity

## What if anyone could simply ask:

**Plain English Questions:**
- "Is ppm-erm-data-service healthy?"
- "Which service has highest CPU usage?"
- "Show top 3 memory consuming services"
- "What is the error rate?"

**And instantly receive:**
- ✅ Live metric analysis
- ✅ Risk level assessment
- ✅ Recommended action

---

# Architecture

```
User (Engineer/Platform Team) asks question in plain English
           ↓
    AURA REST API
    (Spring Boot + Claude AI)
           ↓
    Intent Detection
           ↓
    Dynamic PromQL Generation
           ↓
    Apollo Mimir Query
           ↓
    AI-Powered Summarization
           ↓
    Operational Insight + Recommended Action
```

**Tech Stack:**
- Spring Boot 3.2.2 (Java 17)
- Claude AI API (Intent + Summarization)
- Apollo Mimir (Prometheus-compatible)
- Platform Knowledge Integration

---

# Live Demo

**Query:** "Give me CPU usage of ppm-erm-data-service"

**AURA Response:**

```
Intent: CPU_USAGE

Generated PromQL:
sum(rate(container_cpu_usage_seconds_total{
  service_name="ppm-erm-data-service"
}[5m]))

Analysis:
Service consuming 2.3 CPU cores (82% usage).
Sustained above optimal threshold.

Risk: Medium

Recommended Action:
Consider scaling replicas from 2 to 4 via HPA.
Monitor for sustained usage above 2 cores.
```

**From question to answer: < 3 seconds**

---

# Example Interactions

**1. Service Health**
> "Is ppm-cobra-data-service healthy?"
→ Up, 3 pods running, no recent restarts

**2. Top Consumers**
> "Show top CPU services"
→ ppm-cobra-data (3.47%), ppm-cobra-process (3.18%), harmony-ui (2.12%)

**3. Platform Knowledge**
> "What is Crossplane?"
→ IaC platform using K8s CRDs to provision infrastructure

**4. Self-Aware**
> "What is AURA?"
→ I'm AURA, your AI-powered SRE copilot...

**12 intent types + Smart fallback for any query**

---

# Business Impact

## 🚀 Reduced MTTR
Faster diagnosis → Faster resolution

## 🧠 Reduced Cognitive Load
No manual metric exploration during incidents

## 🔎 Democratized Observability
Any engineer can diagnose issues — no PromQL expertise needed

## 📈 Empowers All Teams
Engineering, Platform, and SRE teams get instant insights

## 💡 Operational Intelligence
From raw data → Actionable guidance

---

# Why This Matters for Deltek

**Apollo Already Provides:**
- Metrics (Mimir - Prometheus-compatible time-series database)
- Logs (OpenSearch)
- Traces (Tempo)
- Dashboards (Grafana)

**AURA Elevates Apollo Into:**

## An AI-Driven Operational Intelligence Platform

**This Aligns With:**
- ✅ Cloud modernization
- ✅ AI enablement strategy
- ✅ Engineering productivity
- ✅ Platform intelligence
- ✅ DevOps automation

**AURA transforms Apollo from a dashboard platform into an intelligent operational copilot.**

---

# How It Works

**Query Processing:**

1. **User asks question** in plain English
2. **AURA detects intent** using AI
3. **Generates PromQL query** automatically
4. **Executes against Apollo Mimir** time-series database
5. **AI analyzes results** with context
6. **Returns actionable insights** with recommendations

**Key Capabilities:**
- Remembers conversation context
- Understands platform architecture (Crossplane, shards, deployments)
- Answers configuration questions using knowledge base
- Self-aware (knows when asked about itself)

---

# Future Roadmap

**Phase 1 - Production Integration**
- Connect to real Apollo Mimir query endpoint
- Deploy as Knative service on Deltek Cloud
- Service account authentication

**Phase 2 - Enhanced Intelligence**
- Slack / Teams integration
- Auto-remediation suggestions
- Incident RCA summarization
- Historical trend analysis
- Anomaly detection mode

**Phase 3 - FinOps Integration**
- Cost analysis with OpenCost
- Resource optimization recommendations
- Waste detection

---

# The Transformation

## From Observability to Intelligence

**Before AURA:**
Teams search for metrics
→ Write PromQL manually
→ Interpret raw graphs
→ Guess at solutions

**With AURA:**
Teams ask questions
→ Get instant analysis
→ Receive actionable guidance
→ Resolve faster

**This is not just observability.**
**This is Operational Intelligence — powered by Apollo.**

---

# Closing

## AURA reduces MTTR by transforming Apollo metrics into actionable guidance through AI

**Built in 4 hours**
**Production-ready architecture**
**Immediate business value**

**Demo:** http://localhost:8080

**Questions?**

---

# Thank You

**AURA - Apollo Unified Reliability Assistant**

*Natural Language Interface for Observability Metrics*

🚀 Ready for deployment to Deltek Cloud Platform
