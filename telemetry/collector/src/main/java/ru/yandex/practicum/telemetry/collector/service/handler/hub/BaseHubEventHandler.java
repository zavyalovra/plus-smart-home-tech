package ru.yandex.practicum.telemetry.collector.service.handler.hub;

import org.apache.avro.specific.SpecificRecordBase;
import ru.yandex.practicum.kafka.telemetry.event.HubEventAvro;
import ru.yandex.practicum.telemetry.collector.model.HubEvent;
import ru.yandex.practicum.telemetry.collector.model.HubEventType;
import ru.yandex.practicum.telemetry.collector.service.KafkaEventProducer;
import ru.yandex.practicum.telemetry.collector.service.handler.HubEventHandler;


public abstract class BaseHubEventHandler<T extends SpecificRecordBase> implements HubEventHandler {
    private final KafkaEventProducer producer;

    public BaseHubEventHandler(KafkaEventProducer producer) {
        this.producer = producer;
    }

    @Override
    public HubEventType getMessageType() {
        throw new UnsupportedOperationException("Должен быть определен обработчиком");
    }

    /* Маппер события
     * от hub'а в формате Avro
     */
    protected abstract T mapToAvro(HubEvent event);

    /* Обрабатывает события от датчика,
     * и сохраняет в топик Kafka
     */
    @Override
    public void handle(HubEvent event) {
        // Проверка соответствия типа события ожидаемому типу обработчика
        if (!event.getType().equals(getMessageType())) {
            throw new IllegalArgumentException("Неизвестный тип события: " + event.getType());
        }

        // Преобразование события в Avro-запись
        T payload = mapToAvro(event);

        HubEventAvro eventAvro = HubEventAvro.newBuilder()
                .setHubId(event.getHubId())
                .setTimestamp(event.getTimestamp())
                .setPayload(payload)
                .build();

        // отправка данных в топик Kafka
        producer.send(eventAvro, event.getHubId(), event.getTimestamp(), HUB_EVENTS);
    }
}
