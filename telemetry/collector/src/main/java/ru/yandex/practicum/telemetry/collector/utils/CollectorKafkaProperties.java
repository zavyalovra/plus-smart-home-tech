package ru.yandex.practicum.telemetry.collector.utils;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "collector.kafka")
public class CollectorKafkaProperties {
    private String bootstrapServers = "localhost:9092";
    private Topics topics = new Topics();

    @Getter
    @Setter
    public static class Topics {
        private String hubs = "telemetry.hubs.v1";
        private String sensors = "telemetry.sensors.v1";
    }
}
