package ru.yandex.practicum.telemetry.collector.service.handler.sensor;

import org.apache.avro.specific.SpecificRecordBase;
import ru.yandex.practicum.kafka.telemetry.event.SensorEventAvro;
import ru.yandex.practicum.telemetry.collector.model.SensorEvent;
import ru.yandex.practicum.telemetry.collector.service.handler.SensorEventHandler;

public abstract class BaseSensorEventHandler<T extends SpecificRecordBase> implements SensorEventHandler {
    /* Маппер события
     * от датчика в формате Avro
     */
    protected abstract T mapToAvro(SensorEvent event);

    /* Обрабатывает события от датчика,
     * и сохраняет в топик Kafka
     */
    @Override
    public void handle(SensorEvent event) {
        // Проверка соответствия типа события ожидаемому типу обработчика
        if (!event.getType().equals(getMessageType())) {
            throw new IllegalArgumentException("Неизвестный тип события: " + event.getType());
        }

        // Преобразование события в Avro-запись
        T payload = mapToAvro(event);

        SensorEventAvro eventAvro = SensorEventAvro.newBuilder()
                .setHubId(event.getHubId())
                .setId(event.getId())
                .setTimestamp(event.getTimestamp())
                .setPayload(payload)
                .build();

        // отправка данных в топик Kafka
        producer.send(eventAvro, event.getHubId(), event.getTimestamp(), SENSORS_EVENTS);
    }
}
