package ru.yandex.practicum.telemetry.collector.service.handler.sensor;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.kafka.telemetry.event.MotionSensorAvro;
import ru.yandex.practicum.telemetry.collector.model.sensor.MotionSensor;
import ru.yandex.practicum.telemetry.collector.model.sensor.SensorEvent;
import ru.yandex.practicum.telemetry.collector.model.sensor.SensorEventType;
import ru.yandex.practicum.telemetry.collector.service.KafkaEventProducer;
import ru.yandex.practicum.telemetry.collector.utils.CollectorKafkaProperties;

/**
 * Обработчик события
 */
@Component(value = "MOTION_SENSOR_EVENT")
public class MotionSensorEventHandler extends BaseSensorEventHandler<MotionSensorAvro> {

    public MotionSensorEventHandler(KafkaEventProducer producer, CollectorKafkaProperties properties) {
        super(producer, properties);
    }

    // базовый класс не реализует метод интерфейса, поэтому каждый конкретный хендлер обязан его переопределить
    @Override
    public SensorEventType getMessageType() {
        return SensorEventType.MOTION_SENSOR_EVENT;
    }

    @Override
    protected MotionSensorAvro mapToAvro(SensorEvent event) {
        /* Можем безопасно привести тип,
         * так как в методе handle базового класса уже проверили соответствие типа
         */
        MotionSensor motionSensor = (MotionSensor) event;
        return MotionSensorAvro.newBuilder()
                .setLinkQuality(motionSensor.getLinkQuality())
                .setMotion(motionSensor.isMotion())
                .setVoltage(motionSensor.getVoltage())
                .build();
    }
}
