# 🚀 Start AURA - Quick Guide

## ✅ Fixed: Java 17 Compatibility

The project has been updated to use **Java 17** (was Java 21).

---

## 📋 Prerequisites

### 1. Verify Java Version
```bash
java -version
# Should show: openjdk version "17.0.10" ✅
```

### 2. Get Claude API Key
You need a Claude API key from Anthropic:
- Sign up at: https://console.anthropic.com/
- Go to API Keys section
- Create a new API key

---

## 🚀 Start AURA (3 Steps)

### Step 1: Set Claude API Key
```bash
export CLAUDE_API_KEY="sk-ant-api03-YOUR-KEY-HERE"
```

**Important:** Replace `YOUR-KEY-HERE` with your actual Claude API key!

### Step 2: Start the Application
```bash
cd /Users/rsuresh/Documents/GitHub/OnMac/AI-Hackathon-2026/aura
mvn spring-boot:run
```

**Expected output:**
```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::                (v3.2.2)

Started AuraApplication in X.XXX seconds
```

### Step 3: Open Web UI
Open your browser and navigate to:
```
http://localhost:8080/
```

---

## ✅ Verify Installation

### Test 1: Health Check
```bash
curl http://localhost:8080/api/v1/health
```

**Expected:** `AURA is operational`

### Test 2: Sample Query
```bash
curl -X POST 'http://localhost:8080/api/v1/chat' \
  -H 'Content-Type: application/json' \
  -d '{"message":"Show me top 3 CPU consuming services"}'
```

**Expected:** JSON response with COBRA services at high CPU usage

---

## 🎬 Demo Queries

Once AURA is running, try these queries in the Web UI or via curl:

### High-Load Detection (COBRA Services)
```
"Show me top 3 CPU consuming services"
```
Shows: ppm-cobra-data-service (3.47 cores), ppm-cobra-process-service (3.18 cores), ppm-cobra-excel-reporting (2.85 cores)

### Java Service Deep Dive
```
"Give me CPU usage of ppm-cobra-data-service"
```
Shows: Detailed JVM metrics (heap, GC, threads) with Deltek Cloud Platform recommendations

### Python Service
```
"Give me CPU usage of ppm-erm-agent"
```
Shows: Python-specific metrics (worker processes, event loop, async tasks)

### Memory Analysis
```
"What are the top memory consuming services?"
```
Shows: Top 3 memory consumers with utilization percentages

### Incident Response
```
"List all unhealthy services"
```
Shows: OOMKilled service with investigation steps and kubectl commands

---

## 🐛 Troubleshooting

### Issue: "release version 21 not supported"
✅ **FIXED!** Project now uses Java 17.

### Issue: "Claude API Unavailable" or 401 error
**Cause:** CLAUDE_API_KEY not set or invalid

**Solution:**
```bash
# Check if key is set
echo $CLAUDE_API_KEY

# If empty, set it
export CLAUDE_API_KEY="sk-ant-api03-YOUR-KEY-HERE"

# Restart AURA
# Press Ctrl+C to stop, then run mvn spring-boot:run again
```

### Issue: Port 8080 already in use
**Cause:** Another application is using port 8080

**Solution:**
```bash
# Find the process
lsof -i :8080

# Kill the process (replace PID)
kill -9 <PID>

# Or use a different port in application.yml
server:
  port: 8081
```

### Issue: Application won't start
**Solutions:**
1. Clean and rebuild:
   ```bash
   mvn clean compile
   mvn spring-boot:run
   ```

2. Check Java version:
   ```bash
   java -version
   # Should be 17.x
   ```

3. Check Maven version:
   ```bash
   mvn -version
   # Should be 3.8+ or higher
   ```

---

## 📊 What's Running

When AURA starts, you get:

### Mock Mode (Default)
- ✅ **17 mock data files** with realistic metrics
- ✅ **9 services** (Java + Python + JavaScript)
- ✅ **High-load scenarios** (COBRA services)
- ✅ **Incident scenarios** (OOMKilled service)
- ✅ **No real Prometheus required**

### AI-Powered Recommendations
- ✅ **Crossplane claim updates** for scaling
- ✅ **HPA configuration** (min/max/target replicas)
- ✅ **Kubectl commands** for investigation
- ✅ **Stack-specific guidance** (Java vs Python)

---

## 🎯 Next Steps

1. ✅ **Open Web UI**: http://localhost:8080/
2. ✅ **Click example queries** to see AURA in action
3. ✅ **Read DEMO_SCENARIOS.md** for complete walkthroughs
4. ✅ **Practice your presentation** using the demo guide

---

## 📞 Quick Commands

```bash
# Set API key
export CLAUDE_API_KEY="sk-ant-..."

# Start AURA
cd /Users/rsuresh/Documents/GitHub/OnMac/AI-Hackathon-2026/aura
mvn spring-boot:run

# In another terminal - test health
curl http://localhost:8080/api/v1/health

# In another terminal - test query
curl -X POST 'http://localhost:8080/api/v1/chat' \
  -H 'Content-Type: application/json' \
  -d '{"message":"Show me top 3 CPU consuming services"}'

# Open browser
open http://localhost:8080/
```

---

## 🌟 You're Ready!

- ✅ Java 17 compatibility fixed
- ✅ 17 mock data files with realistic metrics
- ✅ Intelligent routing to service-specific responses
- ✅ Deltek Cloud Platform-aware AI recommendations
- ✅ Production-grade observability demo

**Just set CLAUDE_API_KEY and start AURA!**

---

**Last Updated:** 2026-02-12
**Status:** ✅ Ready for Demo
