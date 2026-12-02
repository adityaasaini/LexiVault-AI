# LexiVault AI

> **Enterprise Document Intelligence & RAG Workspace** — Self-contained Spring Boot + React platform powered by Google Gemini, H2 In-Memory Database, and `SimpleVectorStore` for zero-cost deployment on Render & Vercel.

---

## Key Features

- **Multi-Format Document Ingestion**: Upload PDFs (`PagePdfDocumentReader` with page-level metadata) and DOCX/TXT/MD files (`TikaDocumentReader`), automatically chunked (`700` tokens) and indexed.
- **In-Memory Vector Search (`SimpleVectorStore`)**: Zero external vector DB required; multi-user isolation enforced via `userId` and `documentId` string metadata filters.
- **Google Gemini Integration (AI Studio)**: Uses `gemini-2.5-flash` for conversational RAG + streaming SSE (`/api/v1/chat/stream`) and `gemini-embedding-001` for embeddings via Gemini's OpenAI-compatible API.
- **Self-Contained Persistence (H2)**: In-memory H2 (`MODE=PostgreSQL`) for users, document metadata, and conversation history.
- **Special Access · Limited Time (Guest Mode)**: One-click instant guest workspace (`POST /api/v1/auth/guest`) with an isolated JWT session — no account creation required.
- **Live Server Status Indicator**: Built-in `BackendStatusBadge` in the Navbar and Login screen (`Server Online` / `Waking Server…` / `Server Offline`) designed for Render free-tier cold starts.
- **Modern Dark UI**: Obsidian/Zinc theme with Emerald & Amber accents, `Plus Jakarta Sans`, `DM Sans`, and `JetBrains Mono`.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Backend** | Java 21, Spring Boot 4.1.0, Spring AI 2.0.0, Spring Security (JWT) |
| **Database** | H2 In-Memory (`jdbc:h2:mem:lexivaultdb;MODE=PostgreSQL`) |
| **Vector Store** | Spring AI `SimpleVectorStore` |
| **AI Provider** | Google AI Studio (`gemini-2.5-flash`, `gemini-embedding-001`) |
| **Frontend** | React 19, TypeScript, Vite, Tailwind CSS v4, Zustand, Framer Motion |
| **API Docs** | SpringDoc OpenAPI / Swagger UI (`/swagger-ui.html`) |

---

## Project Structure

```text
├── src/main/java/com/substring/docmind/   # Spring Boot backend (controllers, services, config, entities)
├── src/main/resources/
│   ├── application.yaml                   # Base config (profile & server port)
│   ├── application-dev.yml                # Local dev profile (H2 console enabled)
│   └── application-prod.yml               # Render production profile
├── frontend/docmind-frontend/             # React + Vite + Tailwind frontend
│   ├── vercel.json                        # SPA rewrite config for Vercel
│   └── src/
└── pom.xml
```

---

## Local Setup

### 1. Backend (Spring Boot)
```bash
export GEMINI_API_KEY="your-google-ai-studio-api-key"
./mvnw spring-boot:run
```
- Backend runs on `http://localhost:8081`
- Swagger UI: `http://localhost:8081/swagger-ui.html`
- Health Check: `GET http://localhost:8081/api/v1/health`

### 2. Frontend (React + Vite)
```bash
cd frontend/docmind-frontend
npm install
npm run dev
```
- Frontend runs on `http://localhost:3000` (proxies `/api` to `http://localhost:8081`)

---

## Deployment Guide (Render + Vercel)

### Step 1: Deploy Backend on Render
1. Create a new **Web Service** on Render connected to this repository (Root Directory: `.`).
2. **Build Command:** `./mvnw clean package -DskipTests`
3. **Start Command:** `java -jar target/*.jar`
4. **Environment Variables:**
   - `SPRING_PROFILES_ACTIVE` = `prod`
   - `GEMINI_API_KEY` = `<your-google-ai-studio-api-key>`
   - `JWT_SECRET` = `<strong-random-256bit-secret>`
   - `CORS_ALLOWED_ORIGINS` = `*` (or your Vercel URL)

### Step 2: Deploy Frontend on Vercel
1. Import this same repository on Vercel.
2. Set **Root Directory** to `frontend/docmind-frontend`.
3. Add **Environment Variable:**
   - `VITE_API_BASE_URL` = `https://<your-render-service>.onrender.com/api/v1`
4. Deploy!
