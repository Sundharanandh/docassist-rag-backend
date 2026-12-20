# 📄 DocAssist AI — RAG Backend

Watch the complete implementation of Retrieval-Augmented
Generation (RAG) using Spring AI, Google Gemini,
PostgreSQL pgvector and Angular.


https://github.com/user-attachments/assets/2ddfa065-67c4-4d2a-894e-c44f4150fa72





An AI-powered document assistant built using Java, Spring Boot, Spring AI, Google Gemini and PostgreSQL with pgvector.

DocAssist AI allows users to upload PDF documents, ask natural language questions and receive context-aware answers based on the uploaded documents using Retrieval-Augmented Generation (RAG).

The project demonstrates how Java developers can integrate Generative AI into traditional Spring Boot applications.

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-green)
![Spring AI](https://img.shields.io/badge/Spring%20AI-2.1.0-brightgreen)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-pgvector-blue)
![Gemini](https://img.shields.io/badge/Google-Gemini-4285F4)
![Security](https://img.shields.io/badge/Security-JWT-red)

## 🔗 Related Repository

- [Frontend — Angular UI](https://github.com/Sundharanandh/docassist-rag-ui)

---

## 📌 What is RAG?

Retrieval-Augmented Generation (RAG) is an AI technique that retrieves relevant information from external data sources and provides it to a Large Language Model (LLM) before generating an answer.

For example, consider a user uploading a 100-page technical document and asking:

> What are the different authentication mechanisms explained in this document?

The application performs the following operations:

1. Converts the question into a vector embedding.
2. Searches for relevant document chunks.
3. Retrieves the most relevant information.
4. Adds the retrieved context to the prompt.
5. Sends the augmented prompt to Gemini.
6. Returns a document-grounded answer.

This allows the application to answer questions about custom documents without retraining the language model.

---

## 🚀 Features

### Document Management

- PDF upload and text extraction
- Page-level document processing
- Token-based text chunking
- Vector embedding generation
- Duplicate file detection using file hashing
- User-specific document management
- Document deletion

### AI and RAG

- Semantic similarity search
- Vector database integration
- Modular RAG implementation
- Query rewriting
- Conversation-aware query compression
- Neighbouring chunk retrieval
- Duplicate chunk removal
- Context augmentation
- Full-document retrieval support
- Streaming and non-streaming responses

### Conversation Management

- Document-specific conversations
- Persistent conversation history
- Follow-up question support
- New conversation creation
- Session ownership validation
- 60-day conversation session expiry in the current setup

### Security

- Spring Security integration
- JWT-based authentication
- BCrypt password verification
- Stateless API authentication
- User-specific document isolation
- Conversation ownership validation

### Monitoring

- Response time tracking
- Vector search execution time
- Similarity score logging
- Prompt token usage
- Completion token usage
- Total token consumption
- Centralized exception handling

---

## 🏗️ System Architecture

```mermaid
flowchart TD
    A[Angular UI] --> B[Spring Security]
    B --> C[Spring Boot REST APIs]

    C --> D[Document Ingestion Service]
    C --> E[Modular RAG Service]
    C --> F[Conversation Service]

    D --> G[PDF Document Reader]
    G --> H[Token Text Splitter]
    H --> I[Gemini Embedding Model]
    I --> J[(PostgreSQL + pgvector)]

    E --> K[Spring AI ChatClient]
    K --> L[Retrieval Augmentation Advisor]
    L --> M[Query Transformation]
    M --> N[Document Retriever]
    N --> J

    J --> O[Document Post Processor]
    O --> P[Context Augmentation]
    P --> Q[Gemini Chat Model]

    F --> R[(Spring AI Session Storage)]
    R --> K

    Q --> S[Generated Response]
    S --> A
```

---

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Java 17 | Backend programming language |
| Spring Boot 4.2.0 | Application development |
| Spring AI 2.1.0 | AI integration and RAG |
| Spring Security | Authentication and authorization |
| Google Gemini | Response generation |
| Gemini Embedding | Text-to-vector conversion |
| PostgreSQL | Relational database |
| pgvector | Vector storage and similarity search |
| JDBC Template | Database operations |
| JWT | Stateless authentication |
| BCrypt | Password hashing |
| Project Reactor | Streaming responses |
| Maven | Dependency management |

---

## 📥 Document Ingestion Flow

When a user uploads a PDF, the application processes it and stores searchable embeddings.

```mermaid
flowchart TD
    A[Upload PDF] --> B[Validate File]
    B --> C[Generate File Hash]
    C --> D{Already uploaded by user?}

    D -->|Yes| E[Reject Duplicate]
    D -->|No| F[Extract PDF Text]

    F --> G[Split Text into Chunks]
    G --> H[Attach Metadata]
    H --> I[Generate Embeddings]
    I --> J[(Store in pgvector)]
    J --> K[Document Ready]
```

### Example

If a PDF is divided into 50 chunks:

- 50 document chunks are created.
- Each chunk is converted into one embedding.
- Each embedding contains 3,072 dimensions.
- The vectors are stored along with their original text and metadata.

### Document Metadata

```json
{
  "source": "Spring_Boot_Guide.pdf",
  "page_number": 5,
  "chunk_index": 1,
  "userId": "user-101",
  "file_hash": "<file-hash>"
}
```

Metadata supports document filtering, ownership validation and neighbouring chunk retrieval.

---

## 🔍 RAG Query Execution Flow

```mermaid
flowchart TD
    A[User Question] --> B[Query Transformation]
    B --> C[Generate Question Embedding]
    C --> D[Vector Similarity Search]
    D --> E[Filter by User and Document]
    E --> F[Retrieve Relevant Chunks]
    F --> G[Retrieve Neighbouring Chunks]
    G --> H[Remove Duplicate Chunks]
    H --> I[Sort Document Context]
    I --> J[Augment Prompt]
    J --> K[Gemini Chat Model]
    K --> L[Generate Answer]
    L --> M[Save Conversation History]
    M --> N[Return Response]
```

---

## 🧠 Spring AI Concepts Implemented

### 1. ChatClient

Spring AI's ChatClient provides a fluent API for communicating with the language model.

It is responsible for preparing prompts, applying advisors and executing model requests.

```java
chatClient.prompt()
        .system(systemPrompt)
        .user(question)
        .advisors(ragAdvisor)
        .call()
        .content();
```

### 2. Embeddings

Embeddings convert text into numerical vectors representing its semantic meaning.

For example:

```text
How does Spring Security work?
Explain authentication in Spring Security.
```

These questions use different words but can have similar vector representations.

The application uses Gemini embeddings with 3,072 dimensions.

### 3. Vector Store

PostgreSQL with pgvector stores:

- Original document text
- Vector embeddings
- Document metadata
- Page and chunk information
- Document ownership information

Cosine distance is used for semantic similarity search.

### 4. Similarity Search

The application uses configurable retrieval parameters.

```java
SearchRequest.builder()
        .topK(10)
        .similarityThreshold(0.6)
        .filterExpression(expression)
        .build();
```

| Parameter | Description |
|---|---|
| Top K | Maximum number of initial matching chunks |
| Similarity threshold | Minimum acceptable similarity score |
| Filter expression | Restricts retrieval to authorized documents |

A higher threshold can improve relevance while reducing the number of retrieved chunks.

### 5. Spring AI Advisors

Advisors allow additional processing before and after a model request.

The project uses a modular RAG pipeline based on `RetrievalAugmentationAdvisor`.

```java
RetrievalAugmentationAdvisor.builder()
        .queryTransformers(transformer)
        .documentRetriever(retriever)
        .documentPostProcessors(postProcessor)
        .queryAugmenter(
                ContextualQueryAugmenter.builder()
                        .allowEmptyContext(false)
                        .build()
        )
        .build();
```

| Component | Responsibility |
|---|---|
| RewriteQueryTransformer | Improves standalone search queries |
| CompressionQueryTransformer | Converts follow-up questions into standalone queries using conversation context |
| DocumentRetriever | Retrieves relevant documents |
| DocumentPostProcessor | Processes and organizes retrieved chunks |
| ContextualQueryAugmenter | Adds retrieved context to the prompt |
| SessionAdvisors | Integrates conversation memory |

### 6. Temperature

Temperature controls the randomness of generated responses.

Lower temperature values generally produce more consistent responses, while higher values encourage more varied responses.

For document-based question answering, lower randomness is generally preferred to improve consistency.

### 7. Neighbouring Chunk Retrieval

A relevant answer may span multiple document chunks or pages.

The application retrieves neighbouring chunks around a matched document to improve context completeness.

Example:

```text
Matched page     → Page 5

Additional pages → Page 4
                 → Page 5
                 → Page 6
```

Duplicate and empty chunks are removed before preparing the final context.

---

## 💬 Conversation Memory

The application maintains separate conversations for different users and documents.

```mermaid
flowchart TD
    A[Authenticated User] --> B[Select Document]
    B --> C[Resolve Conversation ID]
    C --> D[Resolve Internal Session ID]
    D --> E[Spring AI Session Service]
    E --> F[(PostgreSQL)]
    F --> G[Retrieve Previous Messages]
    G --> H[Continue Conversation]
```

The internal session identifier is derived from:

- Authenticated user ID
- Conversation ID
- Document scope

This allows users to switch between documents and resume previous conversations.

### Example

**User**

What is dependency injection?

**Assistant**

Dependency injection allows Spring to provide the dependencies required by a class.

**User**

What are its different types?

The conversation context helps the application understand that "its" refers to dependency injection.

### Session Retention

The current application stores conversation sessions with a 60-day expiry period.

Session expiry and physical database cleanup are separate operations.

---

## 🔐 Authentication and Security

The application uses Spring Security with JWT authentication.

```mermaid
sequenceDiagram
    participant UI as Angular UI
    participant API as Auth Controller
    participant AM as Authentication Manager
    participant BC as BCrypt
    participant JWT as JWT Encoder

    UI->>API: Username and password
    API->>AM: Authenticate credentials
    AM->>BC: Verify password against stored hash
    BC-->>AM: Verification result
    AM-->>API: Authenticated user
    API->>JWT: Generate signed JWT
    JWT-->>API: Access token
    API-->>UI: Bearer token
    UI->>API: Protected request with JWT
```

### Security Implementation

- Local users are configured using InMemoryUserDetailsManager.
- Password hashes are supplied through environment variables.
- BCrypt verifies submitted passwords.
- JWTs are signed using HS256.
- Access tokens expire after 15 minutes.
- Protected requests require a valid bearer token.
- Document retrieval uses the authenticated user's identity.

### Duplicate File Handling

A composite unique constraint is used:

```sql
UNIQUE (user_id, file_hash)
```

| Scenario | Result |
|---|---|
| User A uploads a PDF | Allowed |
| User A uploads the same PDF again | Rejected |
| User B uploads the same PDF | Allowed |
| User A requests User B's document | Restricted by ownership checks |

---

## 🗄️ Database Tables

| Table | Purpose |
|---|---|
| uploaded_documents | Uploaded document details |
| vector_store | Document chunks and vector embeddings |
| document_conversations | Document-to-conversation mapping |
| ai_session | Conversation session information |
| ai_session_event | User and assistant messages |
| ai_session_index | Session indexing information |

---

## 📂 Project Structure

```text
src/main/java/com/example/docassist_ai/
│
├── config/
│   └── SecurityConfig.java
│
├── controller/
│   ├── AuthController.java
│   ├── DocumentController.java
│   ├── DocumentManagementController.java
│   ├── ConversationController.java
│   ├── EmbeddingController.java
│   ├── RagController.java
│   ├── AdvisorRagController.java
│   └── ModularRagController.java
│
├── service/
│   ├── DocumentIngestionService.java
│   ├── DocumentSearchService.java
│   ├── DocumentManagementService.java
│   ├── EmbeddingService.java
│   ├── EmbeddingWriter.java
│   ├── VectorStorageService.java
│   ├── ConversationService.java
│   ├── RagService.java
│   └── ModularRagService.java
│
├── dto/
├── exception/
├── util/
│   └── FileHashUtils.java
│
└── DocassistAiApplication.java
```

---

## ⚙️ Getting Started

### Prerequisites

- Java 17
- Maven or Maven Wrapper
- PostgreSQL with pgvector installed
- Google Gemini API key
- IntelliJ IDEA or another Java IDE

### 1. Clone the repository

```bash
git clone https://github.com/Sundharanandh/docassist-rag-backend.git

cd docassist-rag-backend
```

### 2. Configure PostgreSQL

Create a database.

```sql
CREATE DATABASE docassist;
```

Connect to the `docassist` database and enable the required extensions.

```sql
CREATE EXTENSION IF NOT EXISTS vector;
CREATE EXTENSION IF NOT EXISTS hstore;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
```

### 3. Create application tables

For a fresh local database, the following is a starting schema for the application-managed tables.

```sql
CREATE TABLE IF NOT EXISTS public.uploaded_documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    file_name VARCHAR(255) NOT NULL,
    file_hash VARCHAR(64) NOT NULL,
    total_chunks INTEGER NOT NULL DEFAULT 0,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    user_id VARCHAR(100) NOT NULL,

    CONSTRAINT uk_user_file_hash
        UNIQUE (user_id, file_hash),

    CONSTRAINT chk_document_owner
        CHECK (btrim(user_id) <> '')
);
```

```sql
CREATE TABLE IF NOT EXISTS public.document_conversations (
    user_id VARCHAR(100) NOT NULL,
    document_id UUID NOT NULL,
    conversation_id UUID NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (user_id, document_id),

    FOREIGN KEY (document_id)
        REFERENCES public.uploaded_documents(id)
        ON DELETE CASCADE
);
```

Spring AI schema initialization is configured for the vector store and JDBC session repository.

### 4. Configure environment variables

| Variable | Description |
|---|---|
| GEMINI_API_KEY | Google Gemini API key |
| DOCASSIST_HASH_A | BCrypt password hash for user-101 |
| DOCASSIST_HASH_B | BCrypt password hash for user-102 |
| DOCASSIST_JWT_SECRET | Base64-encoded 32-byte random signing key |

Configure these variables in your IDE run configuration or operating system environment.

Review the legacy `DOCASSIST_TOKEN_A` and `DOCASSIST_TOKEN_B` placeholders in application.yml if retaining the older token configuration.

Never commit credentials, API keys or signing secrets to GitHub.

### 5. Application configuration

Update `src/main/resources/application.yml` according to your local database configuration.

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:postgresql://127.0.0.1:5433/docassist
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}

  ai:
    google:
      genai:
        api-key: ${GEMINI_API_KEY}
        chat:
          model: gemini-3.1-flash-lite

        embedding:
          api-key: ${GEMINI_API_KEY}
          text:
            model: gemini-embedding-001

    vectorstore:
      pgvector:
        initialize-schema: true
        dimensions: 3072
        index-type: NONE
        distance-type: COSINE_DISTANCE

    session:
      repository:
        jdbc:
          initialize-schema: always
```

Set `DB_USERNAME` and `DB_PASSWORD` when using the environment-based database configuration above.

### 6. Start the application

Windows:

```bash
mvnw.cmd spring-boot:run
```

Linux / macOS:

```bash
./mvnw spring-boot:run
```

The backend runs at:

```text
http://localhost:8080
```

---

## 📡 REST API Endpoints

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/login` | Authenticate and generate JWT |
| GET | `/api/auth/me` | Retrieve authenticated user |

### Document Management

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/documents/upload` | Upload PDF |
| GET | `/api/documents` | Retrieve user documents |
| DELETE | `/api/documents/{id}` | Delete a document |

### AI and RAG

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/search` | Semantic document search |
| POST | `/api/rag/ask` | Basic RAG |
| POST | `/api/advisor-rag/ask` | Advisor-based RAG |
| POST | `/api/modular-rag/ask` | Modular RAG |
| POST | `/api/modular-rag/stream` | Streaming RAG response |

### Conversation Management

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/conversations/{documentId}/open` | Open or resume conversation |
| POST | `/api/conversations/{documentId}/new` | Start a new conversation |

---

## 🧪 Sample API Requests

### Login

```http
POST /api/auth/login
Content-Type: application/json
```

```json
{
  "username": "user-101",
  "password": "<your-password>"
}
```

Response:

```json
{
  "accessToken": "<signed-jwt>",
  "tokenType": "Bearer",
  "expiresIn": 900
}
```

### Upload PDF

```bash
curl -X POST http://localhost:8080/api/documents/upload \
  -H "Authorization: Bearer <access-token>" \
  -F "file=@Spring_Boot_Guide.pdf"
```

### Ask a Question

```http
POST /api/modular-rag/ask
Authorization: Bearer <access-token>
Content-Type: application/json
```

```json
{
  "question": "Explain Spring Security authentication flow.",
  "fileName": "Spring_Boot_Guide.pdf",
  "conversationId": "<conversation-id>"
}
```

Example response:

```json
{
  "question": "Explain Spring Security authentication flow.",
  "answer": "Spring Security authenticates users through an AuthenticationManager...",
  "conversationId": "<conversation-id>"
}
```

---

## 📊 Performance Monitoring

The application logs retrieval metrics and model usage.

Example from a development run:

```text
========== RETRIEVAL METRICS ==========

Initially retrieved            : 10
Neighbouring chunks            : 6
After neighbour retrieval      : 16
After deduplication            : 12
Duplicate or empty chunks      : 4
Post-processing time           : 14 ms

========== RAG METRICS ================

Total response time            : 5.906 seconds
Prompt tokens                  : 7256
Completion tokens              : 605
Total tokens                   : 7861
```

Actual performance depends on document size, model availability, network latency and API quotas.

---

## 📚 Key Learnings

This project helped me understand and implement:

- Generative AI integration with Java
- Retrieval-Augmented Generation
- Text chunking and tokenization
- Embeddings and vector databases
- Semantic similarity search
- Prompt engineering
- Spring AI advisors
- Conversation memory and persistence
- User-specific data isolation
- JWT authentication
- Streaming AI responses
- Token consumption and performance monitoring

---

## 🔮 Future Enhancements

- Hybrid search using keyword and vector retrieval
- Document reranking
- Page-level citations in modular chat
- Multi-document question answering in the UI
- Database-backed user registration
- Refresh token support
- Docker Compose setup
- Automated RAG evaluation
- Cloud deployment

---

## 👨‍💻 Author

**Sundhar A**

Java Full Stack Developer | Spring Boot | Angular | Generative AI

- [GitHub](https://github.com/Sundharanandh)

---

⭐ If you find this project useful, consider giving it a star.
