package com.rips7.day;

import com.rips7.Util.Position;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class Day7 extends Day<String, String> {

    private static final double EPSILON = 1e-9;

    @Override
    protected String part1(final List<String> input) {
        final Map<String, Set<Instruction>> instructions = parseInstructions(input);
        return backtrackLocation(instructions, "SHOVEL").toString();
    }

    @Override
    protected String part2(final List<String> input) {
        final Map<String, Set<Instruction>> instructions = parseInstructions(input);
        return resolveLocations(instructions).get("X").toString();
    }

    private Map<String, Set<Instruction>> parseInstructions(final List<String> input) {
        final Map<Pattern, Function<Matcher, Instruction>> mappings = Map.ofEntries(
                Map.entry(Pattern.compile("([A-Z]+) is at (\\d+),(\\d+)"),
                        (m) -> new ExactLocation(m.group(1), new Position(Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3))))),
                Map.entry(Pattern.compile("([A-Z]+) is ([+-]\\d+),([+-]\\d+) from ([A-Z]+)"),
                        (m) -> new RelativeLocation(m.group(1), m.group(4), new Position(Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3))))),
                Map.entry(Pattern.compile("([A-Z]+) is between ([A-Z]+) and ([A-Z]+)"),
                        (m) -> new HalfwayLocation(m.group(1), m.group(2), m.group(3)))
        );

        return input.stream()
                .map(b -> mappings.entrySet().stream()
                        .map(mapping -> {
                            final Matcher m = mapping.getKey().matcher(b);
                            return m.matches() ? mapping.getValue().apply(m) : null;
                        })
                        .filter(Objects::nonNull)
                        .findFirst()
                        .orElseThrow(() -> new IllegalArgumentException("Unknown instruction pattern '%s'".formatted(b))))
                .collect(Collectors.groupingBy(Instruction::name, Collectors.toSet()));
    }

    private Position backtrackLocation(final Map<String, Set<Instruction>> allInstructions, final String name) {
        final Set<Instruction> instructions = allInstructions.get(name);
        for (final Instruction instruction : instructions) {
            final Position result = switch (instruction) {
                case ExactLocation exactLocation -> exactLocation.location;
                case RelativeLocation relativeLocation -> {
                    final Position fromPosition = backtrackLocation(allInstructions, relativeLocation.from);
                    yield fromPosition.add(relativeLocation.offset);
                }
                case HalfwayLocation halfwayLocation -> {
                    final Position pos1 = backtrackLocation(allInstructions, halfwayLocation.a);
                    final Position pos2 = backtrackLocation(allInstructions, halfwayLocation.b);
                    yield halfway(pos1, pos2);
                }
                case null, default -> throw new RuntimeException("Invalid instruction type");
            };
            if (result != null) {
                return result;
            }
        }
        throw new RuntimeException("Cannot backtrack location of %s".formatted(name));
    }

    private Map<String, Position> resolveLocations(final Map<String, Set<Instruction>> allInstructions) {
        final List<Instruction> instructions = allInstructions.values().stream()
                .flatMap(Set::stream)
                .toList();

        final List<String> names = collectNames(instructions);
        final double[][] matrix = buildAugmentedMatrix(instructions, names);

        reduceToRref(matrix, names.size());

        return extractResolvedLocations(matrix, names);
    }

    private List<String> collectNames(final List<Instruction> instructions) {
        final Set<String> names = new HashSet<>();
        for (final Instruction instruction : instructions) {
            names.add(instruction.name());
            switch (instruction) {
                case RelativeLocation i -> names.add(i.from());
                case HalfwayLocation i -> {
                    names.add(i.a());
                    names.add(i.b());
                }
                default -> {}
            }
        }
        return names.stream().sorted().toList();
    }

    private double[][] buildAugmentedMatrix(final List<Instruction> instructions, final List<String> names) {
        final int n = names.size();
        final Map<String, Integer> indices = new HashMap<>();

        for (int i = 0; i < n; i++) {
            indices.put(names.get(i), i);
        }

        // One row per instruction, one column per location,
        // plus two columns for the row and column coordinates.
        final double[][] matrix = new double[instructions.size()][n + 2];

        for (int r = 0; r < instructions.size(); r++) {
            final Instruction instruction = instructions.get(r);
            final double[] row = matrix[r];

            switch (instruction) {
                case ExactLocation i -> {
                    // A = location
                    row[indices.get(i.name())] = 1;
                    row[n] = i.location().r();
                    row[n + 1] = i.location().c();
                }
                case RelativeLocation i -> {
                    // A - B = offset
                    row[indices.get(i.name())] += 1;
                    row[indices.get(i.from())] -= 1;
                    row[n] = i.offset().r();
                    row[n + 1] = i.offset().c();
                }
                case HalfwayLocation i -> {
                    // 2A - B - C = 0
                    row[indices.get(i.name())] += 2;
                    row[indices.get(i.a())] -= 1;
                    row[indices.get(i.b())] -= 1;
                }
                default -> throw new IllegalArgumentException();
            }
        }

        return matrix;
    }

    private void reduceToRref(final double[][] matrix, final int variables) {
        final int rows = matrix.length;
        final int cols = variables + 2;

        int pivotRow = 0;

        for (int c = 0; c < variables && pivotRow < rows; c++) {
            // Find the strongest available pivot in this column.
            int bestRow = pivotRow;
            for (int r = pivotRow + 1; r < rows; r++) {
                if (Math.abs(matrix[r][c]) > Math.abs(matrix[bestRow][c])) {
                    bestRow = r;
                }
            }

            // No pivot means this column represents a free variable.
            if (Math.abs(matrix[bestRow][c]) < EPSILON) {
                continue;
            }

            // Swap the selected row into the pivot position.
            final double[] temp = matrix[pivotRow];
            matrix[pivotRow] = matrix[bestRow];
            matrix[bestRow] = temp;

            // Normalise the pivot to 1.
            final double pivot = matrix[pivotRow][c];
            for (int j = c; j < cols; j++) {
                matrix[pivotRow][j] /= pivot;
            }

            // Eliminate this variable from every other row.
            for (int r = 0; r < rows; r++) {
                if (r == pivotRow) continue;

                final double factor = matrix[r][c];
                if (Math.abs(factor) < EPSILON) continue;

                for (int j = c; j < cols; j++) {
                    matrix[r][j] -= factor * matrix[pivotRow][j];
                }

                matrix[r][c] = 0;
            }

            pivotRow++;
        }
    }

    private Map<String, Position> extractResolvedLocations(final double[][] matrix, final List<String> names) {
        final Map<String, Position> resolved = new HashMap<>();
        final int n = names.size();

        for (final double[] row : matrix) {
            int variable = -1;
            int nonZeroCoefficients = 0;

            for (int c = 0; c < n; c++) {
                if (Math.abs(row[c]) > EPSILON) {
                    variable = c;
                    nonZeroCoefficients++;
                }
            }

            // A location is uniquely determined only if its
            // equation contains exactly one variable.
            if (nonZeroCoefficients == 1) {
                final double coefficient = row[variable];

                resolved.put(names.get(variable), new Position(
                        (int) Math.round(row[n] / coefficient),
                        (int) Math.round(row[n + 1] / coefficient)
                ));
            }
        }

        return resolved;
    }

    private Position halfway(final Position pos1, final Position pos2) {
        return new Position((pos1.r() + pos2.r()) / 2, (pos1.c() + pos2.c()) / 2);
    }

    private interface Instruction {
        String name();
    }

    private record ExactLocation(String name, Position location) implements Instruction {}

    private record RelativeLocation(String name, String from, Position offset) implements Instruction {}

    private record HalfwayLocation(String name, String a, String b) implements Instruction {}
}