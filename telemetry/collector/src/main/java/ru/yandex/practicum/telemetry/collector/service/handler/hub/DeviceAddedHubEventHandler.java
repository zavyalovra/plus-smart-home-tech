package ru.yandex.practicum.telemetry.collector.service.handler.hub;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.kafka.telemetry.event.DeviceAddedEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.DeviceTypeAvro;
import ru.yandex.practicum.telemetry.collector.model.DeviceAddedEvent;
import ru.yandex.practicum.telemetry.collector.model.HubEvent;
import ru.yandex.practicum.telemetry.collector.model.HubEventType;
import ru.yandex.practicum.telemetry.collector.service.KafkaEventProducer;
import ru.yandex.practicum.telemetry.collector.utils.CollectorKafkaProperties;
import ru.yandex.practicum.telemetry.collector.utils.EnumMapper;

/**
 * Обработчик события от датчика климата
 */
@Component(value = "DEVICE_ADDED_EVENT")
public class DeviceAddedHubEventHandler extends BaseHubEventHandler<DeviceAddedEventAvro> {

    public DeviceAddedHubEventHandler(KafkaEventProducer producer, CollectorKafkaProperties properties) {
        super(producer, properties);
    }

    // базовый класс не реализует метод интерфейса, поэтому каждый конкретный хендлер обязан его переопределить
    @Override
    public HubEventType getMessageType() {
        return HubEventType.DEVICE_ADDED_EVENT;
    }

    @Override
    protected DeviceAddedEventAvro mapToAvro(HubEvent event) {
        /* Можем безопасно привести тип,
         * так как в методе handle базового класса уже проверили соответствие типа
         */
        DeviceAddedEvent deviceAddedEvent = (DeviceAddedEvent) event;
        return DeviceAddedEventAvro.newBuilder()
                .setId(deviceAddedEvent.getId())
                .setType(EnumMapper.map(deviceAddedEvent.getDeviceType(), DeviceTypeAvro.class))
                .build();
    }
}
