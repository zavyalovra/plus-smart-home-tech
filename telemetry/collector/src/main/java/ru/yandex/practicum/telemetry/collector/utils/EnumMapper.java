package ru.yandex.practicum.telemetry.collector.utils;

public final class EnumMapper {

    public static <T extends Enum<T>> T map(Enum<?> source, Class<T> targetType) {
        if (source == null) {
            throw new IllegalArgumentException("Значение не может быть null");
        }

        try {
            return Enum.valueOf(targetType, source.name());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Нет подходящей константы " + targetType.getSimpleName()
                            + " для значения " + source.getClass().getSimpleName()
                            + "." + source.name(),
                    e
            );
        }
    }
}
