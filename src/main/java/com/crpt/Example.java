package com.crpt;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Пример использования CrptApi
 */
public class Example {
    public static void main(String[] args) {
        try {
            // Создаем API с лимитом 10 запросов в минуту
            CrptApi api = new CrptApi(TimeUnit.MINUTES, 10, "your-api-key-here");
            
            // Создаем товар
            CrptApi.Product product = new CrptApi.Product(
                "1234567890", // TNVED код
                "ABC123456789", // UIT код
                "XYZ987654321", // UITU код
                LocalDate.now(), // Дата производства
                "1234567890", // ИНН владельца
                "0987654321"  // ИНН производителя
            );
            
            // Создаем документ
            CrptApi.Document document = new CrptApi.Document(
                "1234567890", // ИНН участника
                "1234567890", // ИНН владельца
                "0987654321", // ИНН производителя
                LocalDate.now(), // Дата производства
                Arrays.asList(product) // Список товаров
            );
            
            // Создаем описание
            document.setDescription(new CrptApi.Description("1234567890"));
            document.setProductionType("OWN_PRODUCTION");
            document.setRegDate(LocalDate.now());
            
            // Подпись документа (в реальном случае это будет BASE64 строка)
            String signature = "base64-encoded-signature-here";
            
            System.out.println("Отправляем документ в API Честного знака...");
            
            // Отправляем документ
            CrptApi.DocumentResponse response = api.createDocument(document, signature);
            
            System.out.println("Ответ получен:");
            System.out.println("Код: " + response.getCode());
            System.out.println("Значение: " + response.getValue());
            System.out.println("Описание: " + response.getDescription());
            
        } catch (Exception e) {
            System.err.println("Ошибка при отправке документа: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
