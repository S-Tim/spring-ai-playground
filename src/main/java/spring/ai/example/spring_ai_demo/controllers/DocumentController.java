package spring.ai.example.spring_ai_demo.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Controller
@RequestMapping("/documents")
public class DocumentController {

    private static final Logger LOG = LoggerFactory.getLogger(DocumentController.class);
    private static final String DOCUMENT_TYPE = "uploaded-pdf";

    private final ChatClient chatClient;
    private final VectorStore vectorStore;
    private final TokenTextSplitter textSplitter;

    public DocumentController(ChatClient.Builder chatClientBuilder, VectorStore vectorStore) {
        this.chatClient = chatClientBuilder.defaultAdvisors(new SimpleLoggerAdvisor()).build();
        this.vectorStore = vectorStore;
        this.textSplitter = TokenTextSplitter.builder()
                .withChunkSize(800)
                .withMinChunkSizeChars(200)
                .withMinChunkLengthToEmbed(50)
                .withMaxNumChunks(10_000)
                .withKeepSeparator(true)
                .build();
    }

    @GetMapping
    String page() {
        return "redirect:/documents.html";
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseBody
    UploadResponse upload(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Please choose a PDF file to upload.");
        }
        if (!isPdf(file)) {
            throw new IllegalArgumentException("Only PDF files are supported.");
        }

        String documentId = UUID.randomUUID().toString();
        String filename = file.getOriginalFilename() == null ? "document.pdf" : file.getOriginalFilename();
        var resource = new NamedByteArrayResource(file.getBytes(), filename);

        var config = PdfDocumentReaderConfig.builder()
                .withPagesPerDocument(1)
                .build();
        var pdfReader = new PagePdfDocumentReader(resource, config);

        List<Document> pages = pdfReader.read().stream()
                .map(document -> document.mutate()
                        .metadata("documentType", DOCUMENT_TYPE)
                        .metadata("documentId", documentId)
                        .metadata("filename", filename)
                        .metadata("uploadedAt", Instant.now().toString())
                        .build())
                .toList();
        List<Document> chunks = textSplitter.split(pages);

        vectorStore.add(chunks);
        LOG.info("Stored PDF {} as {} chunks in the vector store", filename, chunks.size());

        return new UploadResponse(documentId, filename, pages.size(), chunks.size());
    }

    @PostMapping("/ask")
    @ResponseBody
    AskResponse ask(@RequestBody QuestionRequest request) {
        if (request.question() == null || request.question().isBlank()) {
            throw new IllegalArgumentException("Please enter a question.");
        }

        var filter = new FilterExpressionBuilder()
                .eq("documentType", DOCUMENT_TYPE)
                .build();
        SearchRequest searchRequest = SearchRequest.builder()
                .query(request.question())
                .topK(6)
                .similarityThreshold(0.65)
                .filterExpression(filter)
                .build();

        PromptTemplate promptTemplate = new PromptTemplate("""
                Answer the user's question using only the context retrieved from uploaded PDF documents.
                If the uploaded documents do not contain the answer, say that you could not find it in the uploaded PDFs.

                Question: {question}
                """);

        String answer = chatClient.prompt(promptTemplate.create(Map.of("question", request.question())))
                .advisors(QuestionAnswerAdvisor.builder(vectorStore)
                        .searchRequest(searchRequest)
                        .build())
                .call()
                .content();

        return new AskResponse(answer);
    }

    @GetMapping("/search")
    @ResponseBody
    List<SearchResult> search(@RequestParam String query) {
        var filter = new FilterExpressionBuilder()
                .eq("documentType", DOCUMENT_TYPE)
                .build();
        SearchRequest searchRequest = SearchRequest.builder()
                .query(query)
                .topK(5)
                .similarityThreshold(0.65)
                .filterExpression(filter)
                .build();

        return vectorStore.similaritySearch(searchRequest).stream()
                .map(document -> new SearchResult(
                        document.getText(),
                        document.getScore(),
                        document.getMetadata()))
                .toList();
    }

    private boolean isPdf(MultipartFile file) {
        String contentType = file.getContentType();
        String filename = file.getOriginalFilename();
        return MediaType.APPLICATION_PDF_VALUE.equalsIgnoreCase(contentType)
                || (filename != null && filename.toLowerCase().endsWith(".pdf"));
    }

    record QuestionRequest(String question) {
    }

    record AskResponse(String answer) {
    }

    record UploadResponse(String documentId, String filename, int pages, int chunks) {
    }

    record SearchResult(String text, Double score, Map<String, Object> metadata) {
    }

    private static class NamedByteArrayResource extends ByteArrayResource {

        private final String filename;

        NamedByteArrayResource(byte[] byteArray, String filename) {
            super(byteArray);
            this.filename = filename;
        }

        @Override
        public String getFilename() {
            return filename;
        }
    }
}
