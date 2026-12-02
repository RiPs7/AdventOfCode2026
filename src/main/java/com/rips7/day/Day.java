package com.rips7.day;

import com.rips7.Util;

import java.util.List;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.function.Function;

public abstract class Day<INPUT, OUTPUT> {

    @SuppressWarnings("unchecked")
    public void run() {
        final String fileName = this.getClass().getSimpleName().toLowerCase();
        final Class<INPUT> typeClass = getGenericTypeClass();
        final Function<String, INPUT> converter = (Function<String, INPUT>) resolveConverter(typeClass);
        final List<INPUT> input = Util.readLines(fileName, converter);
        System.out.printf("%s%n", this.getClass().getSimpleName());
        runPart("Part 1", this::part1, input);
        runPart("Part 2", this::part2, input);
        System.out.println();
    }

    private void runPart(final String name, final Function<List<INPUT>, OUTPUT> part, final List<INPUT> input) {
        final long start = System.nanoTime();
        final OUTPUT result = part.apply(input);
        final long elapsed = System.nanoTime() - start;
        System.out.printf("%s: %s (Took %s)%n", name, result, formatDuration(elapsed));
    }

    private String formatDuration(final long nanoseconds) {
        if (nanoseconds < 1_000) return nanoseconds + " ns";
        if (nanoseconds < 1_000_000) return "%.3f µs".formatted(nanoseconds / 1_000.0);
        if (nanoseconds < 1_000_000_000) return "%.3f ms".formatted(nanoseconds / 1_000_000.0);
        return "%.3f s".formatted(nanoseconds / 1_000_000_000.0);
    }

    // Extracts the actual class of T from the subclass definition
    @SuppressWarnings("unchecked")
    private Class<INPUT> getGenericTypeClass() {
        final Type superClass = this.getClass().getGenericSuperclass();
        if (superClass instanceof ParameterizedType parameterizedType) {
            return (Class<INPUT>) parameterizedType.getActualTypeArguments()[0];
        }
        throw new IllegalStateException("Class must explicitly define generic type T");
    }

    // Maps the class type to its respective valueOf factory method
    private Function<String, ?> resolveConverter(final Class<?> targetClass) {
        if (targetClass == Integer.class) return Integer::valueOf;
        if (targetClass == Long.class)    return Long::valueOf;
        if (targetClass == Double.class)  return Double::valueOf;
        if (targetClass == String.class)  return Function.identity();

        throw new UnsupportedOperationException("No automatic converter registered for " + targetClass.getName());
    }

    protected abstract OUTPUT part1(final List<INPUT> input);

    protected abstract OUTPUT part2(final List<INPUT> input);

}

