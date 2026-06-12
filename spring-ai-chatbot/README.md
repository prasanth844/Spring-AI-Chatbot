[# Spring AI Chatbot

An AI-powered chatbot REST API built with **Spring Boot**, **Spring AI**, and **Ollama** — running entirely on a local LLM with no external API dependency.

The application supports stateful conversations with memory, real-time streaming responses, structured JSON output, and a Retrieval-Augmented Generation (RAG) pipeline for answering questions from uploaded documents.

---

## Features

- **Conversational Chat with Memory** – Maintains per-session conversation history so the assistant remembers context across messages.
- **Real-Time Streaming Responses** – Streams tokens as they're generated using Project Reactor (`Flux`) and Server-Sent Events (SSE).
- **Structured JSON Output** – Converts raw LLM responses into typed Java records (e.g., quiz questions, code reviews) using `BeanOutputConverter`.
- **RAG (Document Q&A)** – Upload text or PDF documents, and ask questions answered strictly from the document content using semantic search over embeddings.
- **Local-First** – Runs entirely on a locally hosted Ollama instance; no cloud API keys required.

---

## Tech Stack

| Component | Technology              |
|---|-------------------------|
| Language | Java 21                 |
| Framework | Spring Boot 3.x         |
| AI Integration | Spring AI 1.1.7         |
| LLM Runtime | Ollama (local)          |
| Chat Model | `qwen2.5:3b`                      |
| Embedding Model | `nomic-embed-text`      |
| Vector Store | `SimpleVectorStore` (in-memory) |
| Reactive Streaming | Project Reactor (`Flux`) |
| Build Tool | Gradle                  |

---

## Project Structure

```
src/main/java/com/learn/springaichatbot/
│
├── SpringAiChatbotApplication.java
│
├── config/
│   └── AppConfig.java            # Beans: ChatMemory, VectorStore
│
├── controller/
│   ├── ChatController.java       # Chat + memory endpoints
│   ├── DocumentController.java   # RAG ingest + ask endpoints
│   └── ToolsController.java      # Quiz + code review endpoints
│
├── service/
│   ├── ChatService.java          # Chat + memory logic
│   ├── DocumentService.java      # RAG logic
│   └── ToolsService.java         # Structured output logic
│
└── model/
    ├── ChatRequest.java
    ├── ChatResponse.java
    ├── QuizQuestion.java
    └── CodeReview.java
```

---

## Prerequisites

1. **Java 21** installed
2. **Gradle** installed
3. **Ollama** installed and running locally → [https://ollama.com](https://ollama.com)

Pull the required models before running the app:

```bash
ollama pull qwen2.5:3b
ollama pull nomic-embed-text
```

Verify Ollama is running:

```bash
ollama list
```

---

## Configuration

`src/main/resources/application.properties`:

```properties
# App
server.port=8080
spring.application.name=spring-ai-chatbot

# Ollama
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.model=qwen2.5:3b
spring.ai.ollama.chat.options.temperature=0.7
spring.ai.ollama.embedding.model=nomic-embed-text

# File upload size limit
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
```

---

## Running the Application

```bash
# Clone the repository
git clone https://github.com/prasanth844/Spring-AI-Chatbot.git
cd spring-ai-chatbot

# Run with Gradle
./gradlew bootRun

# Run On windows
gradlew.bat bootRun
```

The app starts on `http://localhost:8080`.

---

## API Reference

### Chat

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/chat` | Send a message and get a reply (with memory) |
| `POST` | `/api/chat/stream` | Streaming chat response (SSE) |
| `GET` | `/api/chat/history?sessionId=...` | View conversation history |
| `DELETE` | `/api/chat/reset?sessionId=...` | Clear conversation history |

**Example — Chat:**
```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"sessionId": "user-001", "message": "Hi! My name is Mani"}'
```

**Example — Streaming Chat:**
```bash
curl -N -X POST http://localhost:8080/api/chat/stream \
  -H "Content-Type: application/json" \
  -d '{"sessionId": "user-001", "message": "Explain Spring Boot in detail"}'
```

---

### Documents (RAG)

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/docs/ingest/text` | Ingest plain text into the vector store |
| `POST` | `/api/docs/ingest/file` | Ingest a PDF or text file |
| `GET` | `/api/docs/ask?question=...` | Ask a question answered from ingested documents |

**Example — Ingest Text:**
```bash
curl -X POST http://localhost:8080/api/docs/ingest/text \
  -H "Content-Type: text/plain" \
  -d "Spring Boot auto-configures beans based on classpath dependencies."
```

**Example — Ask:**
```bash
curl "http://localhost:8080/api/docs/ask?question=How does Spring Boot configure beans?"
```

**Example — Ingest a File:**
```bash
curl -X POST http://localhost:8080/api/docs/ingest/file \
  -F "file=@/path/to/document.pdf"
```

---

### Tools

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/tools/quiz?topic=...&difficulty=...` | Generate a structured multiple-choice quiz question |
| `POST` | `/api/tools/review` | Get a structured code review for submitted Java code |

**Example — Quiz:**
```bash
curl "http://localhost:8080/api/tools/quiz?topic=Java%20Streams&difficulty=medium"
```

**Example — Code Review:**
```bash
curl -X POST http://localhost:8080/api/tools/review \
  -H "Content-Type: text/plain" \
  -d "public void getData() { System.out.println(data); }"
```

---

## How It Works

### Chat Memory
Each request carries a `sessionId`. Spring AI's `MessageChatMemoryAdvisor` automatically loads and stores conversation history per session, so the model retains context across multiple turns without manual history management.

### Streaming
Responses are returned as `Flux<String>` and streamed to the client via Server-Sent Events, so tokens appear as they're generated instead of waiting for the full response.

### Structured Output
`BeanOutputConverter` injects format instructions into the prompt and parses the model's JSON response directly into Java records like `QuizQuestion` and `CodeReview`.

### RAG Pipeline
1. Uploaded documents are split into chunks using `TokenTextSplitter`.
2. Each chunk is embedded using the `nomic-embed-text` model and stored in `SimpleVectorStore`.
3. On a question, the query is embedded and compared against stored chunks via cosine similarity.
4. The most relevant chunks are passed to the LLM as context, and the model answers strictly from that context.

---

## Future Improvements

- Replace `SimpleVectorStore` with a persistent vector database (e.g., PgVector)
- Add tool calling for the model to invoke custom Java methods
- Add Spring Security for authenticated access
- Build a React frontend connected to the streaming endpoints
- Containerize the app and Ollama with Docker
