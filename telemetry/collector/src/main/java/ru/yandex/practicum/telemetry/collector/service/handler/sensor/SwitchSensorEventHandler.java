package ru.yandex.practicum.telemetry.collector.service.handler.sensor;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.kafka.telemetry.event.SwitchSensorAvro;
import ru.yandex.practicum.telemetry.collector.model.sensor.SensorEvent;
import ru.yandex.practicum.telemetry.collector.model.sensor.SensorEventType;
import ru.yandex.practicum.telemetry.collector.model.sensor.SwitchSensor;
import ru.yandex.practicum.telemetry.collector.service.KafkaEventProducer;
import ru.yandex.practicum.telemetry.collector.utils.CollectorKafkaProperties;

/**
 * Обработчик события
 */
@Component(value = "SWITCH_SENSOR_EVENT")
public class SwitchSensorEventHandler extends BaseSensorEventHandler<SwitchSensorAvro> {

    public SwitchSensorEventHandler(KafkaEventProducer producer, CollectorKafkaProperties properties) {
        super(producer, properties);
    }

    // базовый класс не реализует метод интерфейса, поэтому каждый конкретный хендлер обязан его переопределить
    @Override
    public SensorEventType getMessageType() {
        return SensorEventType.SWITCH_SENSOR_EVENT;
    }

    @Override
    protected SwitchSensorAvro mapToAvro(SensorEvent event) {
        /* Можем безопасно привести тип,
         * так как в методе handle базового класса уже проверили соответствие типа
         */
        SwitchSensor switchSensor = (SwitchSensor) event;
        return SwitchSensorAvro.newBuilder()
                .setState(switchSensor.isState())
                .build();
    }
}
