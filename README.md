# SUT Emulator

Эмулятор внешней системы: принимает REST-запросы, отправляет сообщения в Kafka-топики и возвращает HTTP-ответы в зависимости от значения `transaction_name`.

## Эндпоинты

| Эндпоинт | transaction_name | Топик | Код | Ответ |
|---|---|---|---|---|
| `POST /api/emulate/in` | любое | TestTopicIn | 200 | `"ok"` |
| `POST /api/emulate/out` | `prepared` | TestTopicOut | 200 | `{mdmid, "prepared"}` |
| | `error` | TestTopicOut | 500 | `{mdmid, "error"}` |
| `POST /api/emulate/rs` | `execute` | TestTopicRs | 201 | `{mdmid, "execute"}` |
| | `error_response` / `error response` | TestTopicRs | 409 | `{mdmid, "error response"}` |

Запрос: `{"id":"mdmid-uid4", "transaction_name":"prepared"}`

## Запуск

```bash
./mvnw package -DskipTests
java -jar target/sut-emulator-0.0.1-SNAPSHOT.jar --server.port=9093
```

Метрики: `GET /actuator/prometheus`