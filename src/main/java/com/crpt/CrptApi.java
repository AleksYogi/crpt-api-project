package com.crpt;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import okhttp3.*;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Thread-safe класс для работы с API Честного знака
 * Поддерживает ограничение на количество запросов к API
 */
public class CrptApi {
    private static final String API_URL = "https://ismp.crpt.ru/api/v3/lk/documents/create";
    private static final String CONTENT_TYPE = "application/json";
    
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final RateLimiter rateLimiter;
    
    /**
     * Конструктор с указанием ограничений на запросы
     * @param timeUnit единица времени для ограничения
     * @param requestLimit максимальное количество запросов в указанном интервале
     * @param apiKey API ключ для авторизации
     */
    public CrptApi(TimeUnit timeUnit, int requestLimit, String apiKey) {
        this.apiKey = apiKey;
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .build();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
        this.rateLimiter = new RateLimiter(timeUnit, requestLimit);
    }
    
    /**
     * Конструктор без API ключа (для тестирования)
     */
    public CrptApi(TimeUnit timeUnit, int requestLimit) {
        this(timeUnit, requestLimit, null);
    }
    
    /**
     * Создание документа для ввода в оборот товара, произведенного в РФ
     * @param document документ для отправки
     * @param signature подпись документа в формате BASE64
     * @return ответ от API
     * @throws IOException при ошибках HTTP запроса
     * @throws InterruptedException при прерывании ожидания rate limiter
     */
    public DocumentResponse createDocument(Document document, String signature) throws IOException, InterruptedException {
        // Ожидаем разрешения от rate limiter
        rateLimiter.acquire();
        
        // Создаем запрос
        DocumentRequest request = new DocumentRequest(document, signature);
        String jsonBody = objectMapper.writeValueAsString(request);
        
        RequestBody body = RequestBody.create(jsonBody, MediaType.get(CONTENT_TYPE));
        Request httpRequest = new Request.Builder()
                .url(API_URL)
                .post(body)
                .addHeader("Content-Type", CONTENT_TYPE)
                .addHeader("Authorization", "Bearer " + apiKey)
                .build();
        
        try (Response response = httpClient.newCall(httpRequest).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("HTTP error: " + response.code() + " " + response.message());
            }
            
            String responseBody = response.body().string();
            return objectMapper.readValue(responseBody, DocumentResponse.class);
        }
    }
    
    /**
     * Основной документ для API
     */
    public static class Document {
        @JsonProperty("description")
        private Description description;
        
        @JsonProperty("doc_id")
        private String docId;
        
        @JsonProperty("doc_status")
        private String docStatus;
        
        @JsonProperty("doc_type")
        private String docType = "LP_INTRODUCE_GOODS";
        
        @JsonProperty("importRequest")
        private boolean importRequest;
        
        @JsonProperty("owner_inn")
        private String ownerInn;
        
        @JsonProperty("participant_inn")
        private String participantInn;
        
        @JsonProperty("producer_inn")
        private String producerInn;
        
        @JsonProperty("production_date")
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate productionDate;
        
        @JsonProperty("production_type")
        private String productionType;
        
        @JsonProperty("products")
        private List<Product> products;
        
        @JsonProperty("reg_date")
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate regDate;
        
        @JsonProperty("reg_number")
        private String regNumber;
        
        // Конструкторы
        public Document() {}
        
        public Document(String participantInn, String ownerInn, String producerInn, 
                      LocalDate productionDate, List<Product> products) {
            this.participantInn = participantInn;
            this.ownerInn = ownerInn;
            this.producerInn = producerInn;
            this.productionDate = productionDate;
            this.products = products;
            this.docType = "LP_INTRODUCE_GOODS";
        }
        
        // Геттеры и сеттеры
        public Description getDescription() { return description; }
        public void setDescription(Description description) { this.description = description; }
        
        public String getDocId() { return docId; }
        public void setDocId(String docId) { this.docId = docId; }
        
        public String getDocStatus() { return docStatus; }
        public void setDocStatus(String docStatus) { this.docStatus = docStatus; }
        
        public String getDocType() { return docType; }
        public void setDocType(String docType) { this.docType = docType; }
        
        public boolean isImportRequest() { return importRequest; }
        public void setImportRequest(boolean importRequest) { this.importRequest = importRequest; }
        
        public String getOwnerInn() { return ownerInn; }
        public void setOwnerInn(String ownerInn) { this.ownerInn = ownerInn; }
        
        public String getParticipantInn() { return participantInn; }
        public void setParticipantInn(String participantInn) { this.participantInn = participantInn; }
        
        public String getProducerInn() { return producerInn; }
        public void setProducerInn(String producerInn) { this.producerInn = producerInn; }
        
        public LocalDate getProductionDate() { return productionDate; }
        public void setProductionDate(LocalDate productionDate) { this.productionDate = productionDate; }
        
        public String getProductionType() { return productionType; }
        public void setProductionType(String productionType) { this.productionType = productionType; }
        
        public List<Product> getProducts() { return products; }
        public void setProducts(List<Product> products) { this.products = products; }
        
        public LocalDate getRegDate() { return regDate; }
        public void setRegDate(LocalDate regDate) { this.regDate = regDate; }
        
        public String getRegNumber() { return regNumber; }
        public void setRegNumber(String regNumber) { this.regNumber = regNumber; }
    }
    
    /**
     * Описание участника
     */
    public static class Description {
        @JsonProperty("participantInn")
        private String participantInn;
        
        public Description() {}
        public Description(String participantInn) { this.participantInn = participantInn; }
        
        public String getParticipantInn() { return participantInn; }
        public void setParticipantInn(String participantInn) { this.participantInn = participantInn; }
    }
    
    /**
     * Товар в документе
     */
    public static class Product {
        @JsonProperty("certificate_document")
        private String certificateDocument;
        
        @JsonProperty("certificate_document_date")
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate certificateDocumentDate;
        
        @JsonProperty("certificate_document_number")
        private String certificateDocumentNumber;
        
        @JsonProperty("owner_inn")
        private String ownerInn;
        
        @JsonProperty("producer_inn")
        private String producerInn;
        
        @JsonProperty("production_date")
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate productionDate;
        
        @JsonProperty("tnved_code")
        private String tnvedCode;
        
        @JsonProperty("uit_code")
        private String uitCode;
        
        @JsonProperty("uitu_code")
        private String uituCode;
        
        // Конструкторы
        public Product() {}
        
        public Product(String tnvedCode, String uitCode, String uituCode, 
                     LocalDate productionDate, String ownerInn, String producerInn) {
            this.tnvedCode = tnvedCode;
            this.uitCode = uitCode;
            this.uituCode = uituCode;
            this.productionDate = productionDate;
            this.ownerInn = ownerInn;
            this.producerInn = producerInn;
        }
        
        // Геттеры и сеттеры
        public String getCertificateDocument() { return certificateDocument; }
        public void setCertificateDocument(String certificateDocument) { this.certificateDocument = certificateDocument; }
        
        public LocalDate getCertificateDocumentDate() { return certificateDocumentDate; }
        public void setCertificateDocumentDate(LocalDate certificateDocumentDate) { this.certificateDocumentDate = certificateDocumentDate; }
        
        public String getCertificateDocumentNumber() { return certificateDocumentNumber; }
        public void setCertificateDocumentNumber(String certificateDocumentNumber) { this.certificateDocumentNumber = certificateDocumentNumber; }
        
        public String getOwnerInn() { return ownerInn; }
        public void setOwnerInn(String ownerInn) { this.ownerInn = ownerInn; }
        
        public String getProducerInn() { return producerInn; }
        public void setProducerInn(String producerInn) { this.producerInn = producerInn; }
        
        public String getTnvedCode() { return tnvedCode; }
        public void setTnvedCode(String tnvedCode) { this.tnvedCode = tnvedCode; }
        
        public String getUitCode() { return uitCode; }
        public void setUitCode(String uitCode) { this.uitCode = uitCode; }
        
        public String getUituCode() { return uituCode; }
        public void setUituCode(String uituCode) { this.uituCode = uituCode; }
        
        public LocalDate getProductionDate() { return productionDate; }
        public void setProductionDate(LocalDate productionDate) { this.productionDate = productionDate; }
    }
    
    /**
     * Запрос к API с документом и подписью
     */
    public static class DocumentRequest {
        @JsonProperty("document")
        private Document document;
        
        @JsonProperty("signature")
        private String signature;
        
        public DocumentRequest() {}
        public DocumentRequest(Document document, String signature) {
            this.document = document;
            this.signature = signature;
        }
        
        public Document getDocument() { return document; }
        public void setDocument(Document document) { this.document = document; }
        
        public String getSignature() { return signature; }
        public void setSignature(String signature) { this.signature = signature; }
    }
    
    /**
     * Ответ от API
     */
    public static class DocumentResponse {
        @JsonProperty("value")
        private String value;
        
        @JsonProperty("code")
        private String code;
        
        @JsonProperty("error_message")
        private String errorMessage;
        
        @JsonProperty("description")
        private String description;
        
        public DocumentResponse() {}
        
        // Геттеры и сеттеры
        public String getValue() { return value; }
        public void setValue(String value) { this.value = value; }
        
        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }
        
        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }
    
    /**
     * Thread-safe rate limiter для ограничения количества запросов
     */
    private static class RateLimiter {
        private final long timeWindowNanos;
        private final int requestLimit;
        private final AtomicInteger requestCount;
        private final ReentrantLock lock;
        private long windowStartTime;
        
        public RateLimiter(TimeUnit timeUnit, int requestLimit) {
            if (requestLimit <= 0) {
                throw new IllegalArgumentException("Request limit must be positive");
            }
            this.timeWindowNanos = timeUnit.toNanos(1);
            this.requestLimit = requestLimit;
            this.requestCount = new AtomicInteger(0);
            this.lock = new ReentrantLock();
            this.windowStartTime = System.nanoTime();
        }
        
        public void acquire() throws InterruptedException {
            while (true) {
                lock.lock();
                try {
                    long currentTime = System.nanoTime();
                    
                    // Проверяем, нужно ли сбросить окно времени
                    if (currentTime - windowStartTime >= timeWindowNanos) {
                        requestCount.set(0);
                        windowStartTime = currentTime;
                    }
                    
                    // Если лимит не превышен, разрешаем запрос
                    if (requestCount.get() < requestLimit) {
                        requestCount.incrementAndGet();
                        return;
                    }
                    
                    // Вычисляем время до следующего окна
                    long waitTime = timeWindowNanos - (currentTime - windowStartTime);
                    if (waitTime > 0) {
                        lock.unlock();
                        Thread.sleep(TimeUnit.NANOSECONDS.toMillis(waitTime));
                        continue;
                    }
                } finally {
                    if (lock.isHeldByCurrentThread()) {
                        lock.unlock();
                    }
                }
            }
        }
    }
}
