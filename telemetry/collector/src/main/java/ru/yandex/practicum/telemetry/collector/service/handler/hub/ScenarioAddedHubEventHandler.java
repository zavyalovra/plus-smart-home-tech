package ru.yandex.practicum.telemetry.collector.service.handler.hub;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.kafka.telemetry.event.*;
import ru.yandex.practicum.telemetry.collector.model.hub.*;
import ru.yandex.practicum.telemetry.collector.service.KafkaEventProducer;
import ru.yandex.practicum.telemetry.collector.utils.CollectorKafkaProperties;
import ru.yandex.practicum.telemetry.collector.utils.EnumMapper;

import java.util.List;

/**
 * Обработчик события
 */
@Component(value = "SCENARIO_ADDED")
public class ScenarioAddedHubEventHandler extends BaseHubEventHandler<ScenarioAddedEventAvro> {

    public ScenarioAddedHubEventHandler(KafkaEventProducer producer, CollectorKafkaProperties properties) {
        super(producer, properties);
    }

    // базовый класс не реализует метод интерфейса, поэтому каждый конкретный хендлер обязан его переопределить
    @Override
    public HubEventType getMessageType() {
        return HubEventType.SCENARIO_ADDED;
    }

    @Override
    protected ScenarioAddedEventAvro mapToAvro(HubEvent event) {
        /* Можем безопасно привести тип,
         * так как в методе handle базового класса уже проверили соответствие типа
         */
        ScenarioAddedEvent scenarioAddedEvent = (ScenarioAddedEvent) event;

        List<ScenarioConditionAvro> conditions = scenarioAddedEvent.getConditions().stream()
                .map(condition -> ScenarioConditionAvro.newBuilder()
                        .setSensorId(condition.getSensorId())
                        .setType(EnumMapper.map(condition.getType(), ConditionTypeAvro.class))
                        .setOperation(EnumMapper.map(condition.getOperation(), ConditionOperationAvro.class))
                        .setValue(toAvroValue(condition))
                        .build())
                .toList();

        List<DeviceActionAvro> actions = scenarioAddedEvent.getActions().stream()
                .map(action -> DeviceActionAvro.newBuilder()
                        .setSensorId(action.getSensorId())
                        .setType(EnumMapper.map(action.getType(), ActionTypeAvro.class))
                        .setValue(action.getValue())
                        .build())
                .toList();

        return ScenarioAddedEventAvro.newBuilder()
                .setName(scenarioAddedEvent.getName())
                .setConditions(conditions)
                .setActions(actions)
                .build();
    }

    /* При кодировании в бинарные форматы типы нужно различать.
       Метод проверяет тип значения и преобразует его перед записью
     */
    private static Object toAvroValue(ScenarioCondition condition) {
        if (condition.getValue() == null) {
            return null;
        }
        int value = (Integer) condition.getValue();

        if (condition.getType().equals(ConditionType.MOTION) || condition.getType().equals(ConditionType.SWITCH)) {
            switch (value) {
                case 0:
                    return Boolean.FALSE;
                case 1:
                    return Boolean.TRUE;
                default:
                    throw new IllegalArgumentException(
                            "Для типа " + condition.getType() + " ожидается 0 или 1, получено: " + value);
            }
        }
        return value;
    }
}
