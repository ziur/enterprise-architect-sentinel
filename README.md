# 🛡️ Enterprise Architect Sentinel: Project Rules

## 🎯 Context
A high-governance AI agent system built to analyze and protect Spring/Angular microservice architectures (specifically the PetClinic sandbox).

## 🛠️ Tech Stack
- **Backend:** Java 21, Spring Boot 3.4, LangChain4j, PGVector.
- **Frontend:** Angular 19+, Tailwind CSS, Mermaid.js.
- **Standards:** RESTful API, Constructor Injection, Record-based DTOs.

## 🤖 AI Behavior Guidelines
- **Reasoning:** Always use `<thought>` tags before providing code or tool-use plans.
- **Structure:** Use XML tags (e.g., `<code_context>`) to wrap multi-file snippets.
- **Safety:** Never propose a change that violates the "Shared Database" anti-pattern.
- **Tone:** Technical, precise, and peer-to-peer (Senior Level).

## 🚀 Commands
- **Build All:** `./mvnw clean install`
- **Run Backend:** `mvn -pl sentinel-backend spring-boot:run`
- **Run Frontend:** `cd sentinel-dashboard && npm start`
- **Vector DB:** `docker-compose up -d pgvector`

## ⚖️ Governance Rules (Stage 2+)
1. No direct cross-service DB access.
2. All Gateway routes must be authenticated via Spring Security 6.
3. Every new @Service requires an accompanying Unit Test.