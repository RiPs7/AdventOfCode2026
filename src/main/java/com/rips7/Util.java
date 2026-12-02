package com.rips7;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Stream;

public class Util {

    public static <T> List<T> readLines(final String file, final Function<String, T> converter) {
        try (final InputStream in = Util.class.getClassLoader().getResourceAsStream(file);
             final BufferedReader reader = new BufferedReader(new InputStreamReader(Objects.requireNonNull(in), StandardCharsets.UTF_8));
             final Stream<String> lines = reader.lines()) {
            return lines.map(converter).toList();
        } catch (final IOException e) {
            throw new IllegalArgumentException("File %s not found".formatted(file), e);
        }
    }

}
