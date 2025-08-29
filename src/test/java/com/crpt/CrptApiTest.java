package com.crpt;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

/**
 * Тесты для CrptApi
 */
public class CrptApiTest {
    
    private CrptApi api;
    
    @BeforeEach
    void setUp() {
        // Создаем API с лимитом 5 запросов в секунду для тестов
        api = new CrptApi(TimeUnit.SECONDS, 5);
    }
    
    @Test
    void testDocumentCreation() {
        // Создаем тестовый товар
        CrptApi.Product product = new CrptApi.Product(
            "1234567890",
            "ABC123456789",
            "XYZ987654321",
            LocalDate.now(),
            "1234567890",
            "0987654321"
        );
        
        // Создаем тестовый документ
        CrptApi.Document document = new CrptApi.Document(
            "1234567890",
            "1234567890",
            "0987654321",
            LocalDate.now(),
            Arrays.asList(product)
        );
        
        // Проверяем, что документ создался корректно
        assertNotNull(document);
        assertEquals("LP_INTRODUCE_GOODS", document.getDocType());
        assertEquals("1234567890", document.getParticipantInn());
        assertEquals(1, document.getProducts().size());
    }
    
    @Test
    void testProductCreation() {
        CrptApi.Product product = new CrptApi.Product(
            "1234567890",
            "ABC123456789",
            "XYZ987654321",
            LocalDate.now(),
            "1234567890",
            "0987654321"
        );
        
        assertNotNull(product);
        assertEquals("1234567890", product.getTnvedCode());
        assertEquals("ABC123456789", product.getUitCode());
        assertEquals("XYZ987654321", product.getUituCode());
    }
    
    @Test
    void testDescriptionCreation() {
        CrptApi.Description description = new CrptApi.Description("1234567890");
        
        assertNotNull(description);
        assertEquals("1234567890", description.getParticipantInn());
    }
    
    @Test
    void testDocumentRequestCreation() {
        CrptApi.Document document = new CrptApi.Document();
        String signature = "test-signature";
        
        CrptApi.DocumentRequest request = new CrptApi.DocumentRequest(document, signature);
        
        assertNotNull(request);
        assertEquals(document, request.getDocument());
        assertEquals(signature, request.getSignature());
    }
    
    @Test
    void testDocumentResponseCreation() {
        CrptApi.DocumentResponse response = new CrptApi.DocumentResponse();
        response.setCode("200");
        response.setValue("success");
        response.setDescription("Document created successfully");
        
        assertEquals("200", response.getCode());
        assertEquals("success", response.getValue());
        assertEquals("Document created successfully", response.getDescription());
    }
    
    @Test
    void testRateLimiterConstructorValidation() {
        // Проверяем, что конструктор выбрасывает исключение при отрицательном лимите
        assertThrows(IllegalArgumentException.class, () -> {
            new CrptApi(TimeUnit.SECONDS, -1);
        });
        
        // Проверяем, что конструктор выбрасывает исключение при нулевом лимите
        assertThrows(IllegalArgumentException.class, () -> {
            new CrptApi(TimeUnit.SECONDS, 0);
        });
    }
    
    @Test
    void testDocumentSettersAndGetters() {
        CrptApi.Document document = new CrptApi.Document();
        
        document.setDocId("DOC-001");
        document.setDocStatus("DRAFT");
        document.setImportRequest(false);
        document.setProductionType("OWN_PRODUCTION");
        document.setRegNumber("REG-001");
        
        assertEquals("DOC-001", document.getDocId());
        assertEquals("DRAFT", document.getDocStatus());
        assertFalse(document.isImportRequest());
        assertEquals("OWN_PRODUCTION", document.getProductionType());
        assertEquals("REG-001", document.getRegNumber());
    }
    
    @Test
    void testProductSettersAndGetters() {
        CrptApi.Product product = new CrptApi.Product();
        
        product.setCertificateDocument("CERT-001");
        product.setCertificateDocumentNumber("CERT-NUM-001");
        product.setCertificateDocumentDate(LocalDate.of(2023, 1, 1));
        
        assertEquals("CERT-001", product.getCertificateDocument());
        assertEquals("CERT-NUM-001", product.getCertificateDocumentNumber());
        assertEquals(LocalDate.of(2023, 1, 1), product.getCertificateDocumentDate());
    }
}
