package ru.yandex.practicum.telemetry.collector.service.handler.hub;

import org.apache.avro.specific.SpecificRecordBase;
import ru.yandex.practicum.kafka.telemetry.event.HubEventAvro;
import ru.yandex.practicum.telemetry.collector.model.hub.HubEvent;
import ru.yandex.practicum.telemetry.collector.model.hub.HubEventType;
import ru.yandex.practicum.telemetry.collector.service.KafkaEventProducer;
import ru.yandex.practicum.telemetry.collector.service.handler.HubEventHandler;
import ru.yandex.practicum.telemetry.collector.utils.CollectorKafkaProperties;

public abstract class BaseHubEventHandler<T extends SpecificRecordBase> implements HubEventHandler {

    private final KafkaEventProducer producer;
    private final String hubEventsTopic;

    public BaseHubEventHandler(KafkaEventProducer producer, CollectorKafkaProperties properties) {
        this.producer = producer;
        this.hubEventsTopic = properties.getTopics().getHubs();
    }

    /* метод абстрактный,
       чтобы компилятор не дал забыть об его переопределении в классах-наследниках
     */
    public abstract HubEventType getMessageType();

    /* Маппер события
     * от hub'а в формате Avro
     */
    protected abstract T mapToAvro(HubEvent event);

    /* Обрабатывает события от датчика,
     * и сохраняет в топиках Kafka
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

        // отправка данных в топики Kafka
        producer.send(eventAvro, event.getHubId(), event.getTimestamp(), hubEventsTopic);
    }
}
