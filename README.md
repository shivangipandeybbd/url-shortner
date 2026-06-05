# URL Shortener + Analytics Platform

> Spring Boot · Kafka · Postgres · React · 100% free hosting

[![CI](https://github.com/your-username/url-shortener/actions/workflows/ci.yml/badge.svg)](https://github.com/your-username/url-shortener/actions)

## Live Demo
- API: https://your-app.onrender.com
- Dashboard: https://your-app.vercel.app
- Swagger UI: https://your-app.onrender.com/swagger-ui.html

## Quick Start (3 commands)
```bash
git clone https://github.com/your-username/url-shortener
cd url-shortener/backend
cp .env.example .env  # fill in your Supabase + Kafka credentials
mvn spring-boot:run
```

## Architecture
See [DESIGN.md](./DESIGN.md) for full Architecture Decision Records.

```
Browser → Spring Boot API → Postgres (urls table)
                         ↘ Kafka (async) → Consumer → Postgres (click_events)
React Dashboard → GET /stats → Spring Boot → Postgres (click_events)
```

## Project Structure
```
url-shortener/
├── backend/          # Spring Boot 3.x, Java 21
├── frontend/         # React + Vite
├── infra/            # Docker compose for local dev
└── .github/workflows # CI/CD
```

## Week-by-week Build Plan
| Week | Focus |
|------|-------|
| 1 | Project scaffolding + URL shortening API |
| 2 | Kafka event pipeline + click tracking |
| 3 | Analytics REST API + Swagger + tests |
| 4 | React dashboard + Render deploy + docs |

## Stack
| Layer | Choice | Why |
|-------|--------|-----|
| Language | Java 21 | Virtual threads for high I/O throughput |
| Framework | Spring Boot 3.x | Production-grade, well-known to interviewers |
| Messaging | Upstash Kafka | Free serverless Kafka, no cluster to manage |
| Database | Supabase Postgres | Free managed Postgres |
| Frontend | React + Vite + Recharts | Fast, free, zero-config deploy on Vercel |
| Hosting | Render + Vercel | Fully free tier |
