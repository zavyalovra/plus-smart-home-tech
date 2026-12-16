package ru.yandex.practicum.telemetry.collector.service.handler.hub;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.kafka.telemetry.event.*;
import ru.yandex.practicum.telemetry.collector.model.HubEvent;
import ru.yandex.practicum.telemetry.collector.model.HubEventType;
import ru.yandex.practicum.telemetry.collector.model.ScenarioAddedEvent;
import ru.yandex.practicum.telemetry.collector.service.KafkaEventProducer;
import ru.yandex.practicum.telemetry.collector.utils.CollectorKafkaProperties;
import ru.yandex.practicum.telemetry.collector.utils.EnumMapper;

import java.util.List;

/**
 * Обработчик события от датчика климата
 */
@Component(value = "SCENARIO_ADDED_EVENT")
public class ScenarioAddedHubEventHandler extends BaseHubEventHandler<ScenarioAddedEventAvro> {

    public ScenarioAddedHubEventHandler(KafkaEventProducer producer, CollectorKafkaProperties properties) {
        super(producer, properties);
    }

    // базовый класс не реализует метод интерфейса, поэтому каждый конкретный хендлер обязан его переопределить
    @Override
    public HubEventType getMessageType() {
        return HubEventType.SCENARIO_ADDED_EVENT;
    }

    @Override
    protected ScenarioAddedEventAvro mapToAvro(HubEvent event) {
        /* Можем безопасно привести тип,
         * так как в методе handle базового класса уже проверили соответствие типа
         */
        ScenarioAddedEvent scenarioAddedEvent = (ScenarioAddedEvent) event;

        List<ScenarioConditionAvro> conditions = scenarioAddedEvent.getConditionType().stream()
                .map(condition -> ScenarioConditionAvro.newBuilder()
                        .setSensorId(condition.get)
                        .setType(EnumMapper.map(condition.getType(), ConditionTypeAvro.class))
                        .setOperation(EnumMapper.map(condition.getOperation(), ConditionOperationAvro.class))
                        .setValue(condition.getValue())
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
    }
}
