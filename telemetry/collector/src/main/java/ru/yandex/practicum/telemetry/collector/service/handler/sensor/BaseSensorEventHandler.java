package ru.yandex.practicum.telemetry.collector.service.handler.sensor;

import org.apache.avro.specific.SpecificRecordBase;
import ru.yandex.practicum.kafka.telemetry.event.SensorEventAvro;
import ru.yandex.practicum.telemetry.collector.model.sensor.SensorEvent;
import ru.yandex.practicum.telemetry.collector.service.KafkaEventProducer;
import ru.yandex.practicum.telemetry.collector.service.handler.SensorEventHandler;
import ru.yandex.practicum.telemetry.collector.utils.CollectorKafkaProperties;

public abstract class BaseSensorEventHandler<T extends SpecificRecordBase> implements SensorEventHandler {

    private final KafkaEventProducer producer;
    private final String sensorsEventsTopic;

    public BaseSensorEventHandler(KafkaEventProducer producer, CollectorKafkaProperties properties) {
        this.producer = producer;
        this.sensorsEventsTopic = properties.getTopics().getSensors();
    }
    /* Маппер события
     * от датчика в формате Avro
     */
    protected abstract T mapToAvro(SensorEvent event);

    /* Обрабатывает события от датчика,
     * и сохраняет в топиках Kafka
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

        // отправка данных в топики Kafka
        producer.send(eventAvro, event.getHubId(), event.getTimestamp(), sensorsEventsTopic);
    }
}
