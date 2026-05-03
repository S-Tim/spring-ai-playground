# spring-ai-demo

Spring Boot demo that uses Spring AI tools to:
- generate/list persons (`/persons`)
- answer wallet valuation questions (`/wallet`)
- upload PDFs into Chroma and ask questions with RAG (`/documents`)

The wallet data is stored in an in-memory H2 database and seeded from `src/main/resources/import.sql`.

## Credits

Most of the Spring AI RAG and vector store examples in this repo are based on Piotr Minkowski's article [Using RAG and Vector Store with Spring AI](https://piotrminkowski.com/2025/02/24/using-rag-and-vector-store-with-spring-ai/).

## Requirements

- Java 17+
- Maven (or use `./mvnw`)
- Docker, for the local Chroma vector database
- OpenAI API key (`OPENAI_API_KEY`)
- Twelve Data API key for stock prices (`STOCK_API_KEY`, optional but needed for real stock calls)

## Run Locally

```bash
cd /Users/tim/projects/spring-ai-demo
docker compose up -d
export OPENAI_API_KEY="your-openai-key"
export STOCK_API_KEY="your-twelvedata-key"
./mvnw spring-boot:run
```

By default the app starts on `http://localhost:8080`.

## API Endpoints

- `GET /persons`
- `GET /persons/{id}`
- `GET /wallet`
- `GET /wallet/highest-day/{days}`
- `GET /documents`
- `POST /documents/upload` with multipart form field `file`
- `POST /documents/ask` with JSON body `{"question":"..."}`

## PDF RAG UI

Open:
- `http://localhost:8080/documents`

Use the page to upload a PDF and ask questions about uploaded PDFs. The PDF text is split into chunks, tagged as `uploaded-pdf`, and stored in the configured Chroma collection so document Q&A searches only uploaded PDF chunks.

## H2 Console

H2 console is enabled in `src/main/resources/application.properties`.

Open:
- `http://localhost:8080/h2-console`

Use these values:
- **JDBC URL**: `jdbc:h2:mem:walletdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE`
- **User Name**: `sa`
- **Password**: *(leave empty)*
- **Driver Class**: `org.h2.Driver`

If the UI asks for a generic URL only, `jdbc:h2:mem:walletdb` is the DB name and should match.

## Test

```bash
cd /Users/tim/projects/spring-ai-demo
docker compose up -d
OPENAI_API_KEY="test-key" STOCK_API_KEY="test-key" ./mvnw test
```

## Notes

- The H2 schema is recreated on startup (`spring.jpa.hibernate.ddl-auto=create-drop`).
- Seed rows for wallet shares are loaded from `src/main/resources/import.sql`.
