package ru.yandex.practicum.telemetry.collector.service.handler.sensor;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.kafka.telemetry.event.TemperatureSensorAvro;
import ru.yandex.practicum.telemetry.collector.model.sensor.SensorEvent;
import ru.yandex.practicum.telemetry.collector.model.sensor.SensorEventType;
import ru.yandex.practicum.telemetry.collector.model.sensor.TemperatureSensor;
import ru.yandex.practicum.telemetry.collector.service.KafkaEventProducer;
import ru.yandex.practicum.telemetry.collector.utils.CollectorKafkaProperties;

/**
 * Обработчик события
 */
@Component(value = "TEMPERATURE_SENSOR_EVENT")
public class TemperatureSensorEventHandler extends BaseSensorEventHandler<TemperatureSensorAvro> {

    public TemperatureSensorEventHandler(KafkaEventProducer producer, CollectorKafkaProperties properties) {
        super(producer, properties);
    }

    // базовый класс не реализует метод интерфейса, поэтому каждый конкретный хендлер обязан его переопределить
    @Override
    public SensorEventType getMessageType() {
        return SensorEventType.TEMPERATURE_SENSOR_EVENT;
    }

    @Override
    protected TemperatureSensorAvro mapToAvro(SensorEvent event) {
        /* Можем безопасно привести тип,
         * так как в методе handle базового класса уже проверили соответствие типа
         */
        TemperatureSensor temperatureSensor = (TemperatureSensor) event;
        return TemperatureSensorAvro.newBuilder()
                .setId(temperatureSensor.getId())
                .setHubId(temperatureSensor.getHubId())
                .setTimestamp(temperatureSensor.getTimestamp())
                .setTemperatureC(temperatureSensor.getTemperatureC())
                .setTemperatureF(temperatureSensor.getTemperatureF())
                .build();
    }
}
