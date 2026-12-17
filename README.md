# smart-home-tech
Это платформа, которая анализирует телеметрию и позволяет:
- обрабатывает данные со всех проданных датчиков;
- трансформирует их в нужный формат;
- хранит описание сценариев: какую команду запустить и при каких показателях от конкретных датчиков;
- определяет необходимость запуска этих сценариев.

## Стек
`Java` · `Spring Boot` · `Lombok` · `Maven` · `Docker Compose` · `Swagger UI` · `Kafka` · `Avro`

## Предметная область
Верхнеуровневая схема приложения
<p>
  <img src="docs/images/image-schema.png" alt="Верхнеуровневая схема" width="900">
</p>

## API
Сервис `collector` принимает события в JSON и отправляет их в Kafka в формате Avro:
- `POST /events/sensors` — события датчиков (`MOTION_SENSOR_EVENT`, `TEMPERATURE_SENSOR_EVENT`, `LIGHT_SENSOR_EVENT`, `CLIMATE_SENSOR_EVENT`, `SWITCH_SENSOR_EVENT`); валидация через Bean Validation, маппинг в `SensorEventAvro`, отправка в топик `telemetry.sensors.v1`.
- `POST /events/hubs` — события хабов (`DEVICE_ADDED`, `DEVICE_REMOVED`, `SCENARIO_ADDED`, `SCENARIO_REMOVED`), включая условия и действия сценариев; маппинг в `HubEventAvro`, отправка в топик `telemetry.hubs.v1`.

Полная спецификация API — `docs/http-api-spec.json`, Avro-схемы — `telemetry/serialization/avro-schemas`.

## Запуск
1. Поднять инфраструктуру:
```bash
docker compose up -d
```
Kafka будет доступна на `localhost:9092`, Kafka UI — на `http://localhost:8081`, PostgreSQL — на `localhost:5432`.
2. Собрать модули и запустить коллектор:
```bash
mvn -pl telemetry/collector -am -DskipTests install
```
```bash
mvn -pl telemetry/collector spring-boot:run
```
Коллектор слушает `http://localhost:8080`. Также можно запустить `CollectorApplication` из IDE. Для проверки событий используйте `hub-router` (`run-tests.bat` для Windows или `run-tests.sh`).

## Структура репозитория
- `telemetry/collector` — Spring Boot-сервис коллектора: REST-контроллер `/events`, модели событий датчиков и хабов, обработчики с маппингом в Avro, Kafka-продюсер и конфигурация.
- `telemetry/serialization/avro-schemas` — Avro-схемы событий (`SensorEvent.avdl`, `HubEvent.avdl`) и `GeneralAvroSerializer`.
- `telemetry/serialization/proto-schemas` — protobuf-схемы для gRPC-контрактов.
- `docker-compose.yml`, `docker/` — локальная инфраструктура: Kafka, Kafka UI, PostgreSQL.
- `docs/` — схема приложения и `http-api-spec.json`.
- `hub-router/` — эмулятор хаба для отправки тестовых событий в коллектор.
- `commerce/`, `infra/` — модули остальных сервисов платформы.
