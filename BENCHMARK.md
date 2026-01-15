
# 📊 BENCHMARK.md

```md
# Benchmark Report – Factory Event Backend System

## Environment
- CPU: Quad-core laptop processor
- RAM: 16 GB
- OS: Windows
- Java: 21
- IDE: Spring Tool Suite (STS)

---

## Benchmark Setup
- Application run locally via STS
- H2 in-memory database
- Batch ingestion via REST API
- Logging reduced to minimum

---

## Benchmark Command
```bash
curl -X POST http://localhost:8080/events/batch \
  -H "Content-Type: application/json" \
  --data @Ingest Batch.json
