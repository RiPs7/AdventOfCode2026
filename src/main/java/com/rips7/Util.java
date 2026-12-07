package com.rips7;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Array;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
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

    public record Grid<T>(T[][] data) {

        public int height() {
            return data.length;
        }

        public int width() {
            return data[0].length;
        }

        public T get(final int r, final int c) {
            if (r < 0 || r > data.length - 1 || c < 0 || c > data[r].length - 1) {
                return null;
            }
            return data[r][c];
        }

        public Optional<Position> find(final T value) {
            for (int r = 0; r < height(); r++) {
                for (int c = 0; c < width(); c++) {
                    if (data[r][c].equals(value)) {
                        return Optional.of(new Position(r, c));
                    }
                }
            }
            return Optional.empty();
        }

        public Grid<T> rotate() {
            final T[][] rotated = newArray(width(), height());
            for (int r = 0; r < height(); r++) {
                for (int c = 0; c < width(); c++) {
                    rotated[c][height() - 1 - r] = data[r][c];
                }
            }
            return new Grid<>(rotated);
        }

        public Grid<T> transpose() {
            final T[][] transposed = newArray(width(), height());
            for (int r = 0; r < height(); r++) {
                for (int c = 0; c < width(); c++) {
                    transposed[c][r] = data[r][c];
                }
            }
            return new Grid<>(transposed);
        }

        public List<Grid<T>> orientations() {
            final List<Grid<T>> orientations = new ArrayList<>();
            Grid<T> rotated = this;
            for (int i = 0; i < 4; i++) {
                orientations.add(rotated);
                orientations.add(rotated.transpose());
                rotated = rotated.rotate();
            }
            return orientations;
        }

        @SuppressWarnings("unchecked")
        private T[][] newArray(final int height, final int width) {
            return (T[][]) Array.newInstance(data.getClass().getComponentType().getComponentType(), height, width);
        }
    }

    public record Position(int r, int c) {
        public List<Position> adjacent() {
            return List.of(new Position(r - 1, c), new Position(r + 1, c), new Position(r, c - 1), new Position(r, c + 1));
        }

        public Position add(final Position other) {
            return new Position(r + other.r(), c + other.c());
        }

        public Position subtract(final Position other) {
            return new Position(r - other.r(), c - other.c());
        }

        @Override
        public String toString() {
            return "(%s,%s)".formatted(r, c);
        }
    }

}
