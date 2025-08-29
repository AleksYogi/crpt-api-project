# CrptApi - API для Честного знака

Thread-safe Java класс для работы с API Честного знака с поддержкой ограничения количества запросов.

## Описание

Класс `CrptApi` реализует функциональность для создания документов на ввод товаров в оборот через API Честного знака. Основные особенности:

- **Thread-safe**: Безопасная работа в многопоточной среде
- **Rate limiting**: Ограничение количества запросов в заданном интервале времени
- **Полная типизация**: Все классы документов представлены как Java объекты
- **JSON сериализация**: Автоматическая сериализация/десериализация через Jackson
- **Обработка ошибок**: Корректная обработка HTTP ошибок

## Требования

- Java 11+
- Maven 3.6+

## Зависимости

- OkHttp 4.9.3 - HTTP клиент
- Jackson 2.13.4 - JSON сериализация
- JUnit 5.8.2 - тестирование

## Быстрый старт

### 1. Клонирование и сборка

```bash
# Клонирование проекта
git clone <repository-url>
cd crpt-api-project

# Сборка проекта
mvn clean compile

# Запуск тестов
mvn test

# Создание JAR файла
mvn package
```

### 2. Запуск примера

```bash
# Способ 1: Через Maven
mvn exec:java -Dexec.mainClass="com.crpt.Example"

# Способ 2: Через скрипт
./run-example.sh

# Способ 3: Через JAR
java -cp target/crpt-api-1.0.0.jar:target/dependency/* com.crpt.Example
```

## Использование

### Базовое использование

```java
import com.crpt.CrptApi;
import com.crpt.CrptApi.Document;
import com.crpt.CrptApi.Product;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

// Создание API с лимитом 10 запросов в минуту
CrptApi api = new CrptApi(TimeUnit.MINUTES, 10, "your-api-key");

// Создание товара
Product product = new Product(
    "1234567890",           // TNVED код
    "ABC123456789",         // UIT код
    "XYZ987654321",         // UITU код
    LocalDate.now(),        // Дата производства
    "1234567890",           // ИНН владельца
    "0987654321"            // ИНН производителя
);

// Создание документа
Document document = new Document(
    "1234567890",           // ИНН участника
    "1234567890",           // ИНН владельца
    "0987654321",           // ИНН производителя
    LocalDate.now(),        // Дата производства
    Arrays.asList(product)  // Список товаров
);

// Отправка документа
DocumentResponse response = api.createDocument(document, "base64-signature");
```

### Настройка ограничений

```java
// 5 запросов в секунду
CrptApi api1 = new CrptApi(TimeUnit.SECONDS, 5, "api-key");

// 100 запросов в час
CrptApi api2 = new CrptApi(TimeUnit.HOURS, 100, "api-key");

// 1000 запросов в день
CrptApi api3 = new CrptApi(TimeUnit.DAYS, 1000, "api-key");
```

## Структура проекта

```
crpt-api-project/
├── src/
│   ├── main/java/com/crpt/
│   │   ├── CrptApi.java          # Основной класс API
│   │   └── Example.java          # Пример использования
│   └── test/java/com/crpt/
│       └── CrptApiTest.java      # Unit тесты
├── target/
│   ├── crpt-api-1.0.0.jar       # Собранный JAR файл
│   └── classes/                  # Скомпилированные классы
├── pom.xml                       # Maven конфигурация
├── run-example.sh                # Скрипт запуска примера
├── .gitignore                    # Git ignore файл
└── README.md                     # Документация
```

## API Endpoints

- **POST** `https://ismp.crpt.ru/api/v3/lk/documents/create` - Создание документа

## Структура документа

Документ содержит следующие основные поля:

- `doc_type`: Тип документа (LP_INTRODUCE_GOODS)
- `participant_inn`: ИНН участника
- `owner_inn`: ИНН владельца
- `producer_inn`: ИНН производителя
- `production_date`: Дата производства
- `products`: Список товаров

## Обработка ошибок

Класс корректно обрабатывает:
- HTTP ошибки (4xx, 5xx)
- Ошибки сети
- Превышение лимита запросов
- Ошибки JSON парсинга

## Thread Safety

Класс полностью thread-safe и может использоваться в многопоточных приложениях:
- Rate limiter использует `ReentrantLock` и `AtomicInteger`
- HTTP клиент thread-safe
- JSON mapper thread-safe

## Расширение функционала

Класс легко расширяется для добавления новых методов API:
1. Добавить новый метод в `CrptApi`
2. Создать соответствующие классы для запроса/ответа
3. Использовать существующий HTTP клиент и rate limiter

## Тестирование

Проект включает comprehensive unit тесты:
- Тестирование создания объектов
- Валидация конструкторов
- Тестирование геттеров/сеттеров
- Проверка rate limiter

Запуск тестов:
```bash
mvn test
```

## Команды Maven

```bash
# Очистка и компиляция
mvn clean compile

# Запуск тестов
mvn test

# Создание JAR
mvn package

# Запуск примера
mvn exec:java -Dexec.mainClass="com.crpt.Example"

# Полная сборка с тестами
mvn clean package
```

## Лицензия

MIT License

## Поддержка

По вопросам использования обращайтесь к разработчику.
