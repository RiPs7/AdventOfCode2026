package com.rips7.day;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Stack;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class Day5 extends Day<String, Integer> {

    @Override
    protected Integer part1(final List<String> input) {
        final Microwave microwave = Microwave.parse(input.getFirst());
        final Set<Integer> max3Buttons = microwave.pressUpTo3Buttons();
        return max3Buttons.stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    @Override
    protected Integer part2(final List<String> input) {
        final Microwave microwave = Microwave.parse(input.getFirst());
        final Set<Integer> max4Digits = microwave.pressUpTo4Digits();
        return max4Digits.stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    private record Microwave(List<Button> buttons) {
        private static Microwave parse(final String input) {
            final Map<Pattern, Function<Matcher, Button>> mappings = Map.ofEntries(
                    Map.entry(Pattern.compile("(\\d)"), (m) -> new NumButton(Integer.parseInt(m.group(1)))),
                    Map.entry(Pattern.compile("([*/])(\\d)"), (m) -> new OpButton(OpButton.OpType.of(m.group(1)), Integer.parseInt(m.group(2)))),
                    Map.entry(Pattern.compile("oct"), (m) -> new OctButton()),
                    Map.entry(Pattern.compile("(\\d)->(\\d)"), (m) -> new ReplaceButton(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)))),
                    Map.entry(Pattern.compile("bksp"), (m) -> new BkspButton())
            );
            final List<Button> buttons = Arrays.stream(input.split(" "))
                    .map(b -> b.replace("[", "").replace("]", ""))
                    .map(b -> mappings.entrySet().stream()
                            .map(mapping -> {
                                final Matcher m = mapping.getKey().matcher(b);
                                return m.matches() ? mapping.getValue().apply(m) : null;
                            })
                            .filter(Objects::nonNull)
                            .findFirst()
                            .orElseThrow(() -> new IllegalArgumentException("Unknown button pattern '%s'".formatted(b))))
                    .toList();
            return new Microwave(buttons);
        }

        private Set<Integer> pressUpTo3Buttons() {
            return buttons.stream()
                    .flatMap(b1 -> buttons.stream()
                            .flatMap(b2 -> buttons.stream()
                                    .map(b3 -> b1.press(b2.press(b3.press(0))))))
                    .collect(Collectors.toSet());
        }

        private Set<Integer> pressUpTo4Digits() {
            // Exhaustive DFS with pruning (if next is over 10_000)
            final Stack<Integer> frontier = new Stack<>();
            final Set<Integer> closedSet = new HashSet<>();
            frontier.push(0);
            while(!frontier.isEmpty()) {
                final int current = frontier.pop();
                if (closedSet.contains(current)) continue;
                final List<Integer> neighbors = buttons.stream()
                        .map(b -> b.press(current))
                        .filter(n -> n < 10_000)
                        .toList();
                frontier.addAll(neighbors);
                closedSet.add(current);
            }
            return closedSet;
        }

    }

    private interface Button {
        int press(final int previous);
    }

    private record NumButton(int num) implements Button {
        @Override
        public int press(final int previous) {
            return previous == 0 ? num : 10 * previous + num;
        }
    }

    private record OpButton(OpType type, int num) implements Button {
        private enum OpType {
            MUL,
            DIV;

            private static OpType of(final String input) {
                return switch(input) {
                    case "*" -> MUL;
                    case "/" -> DIV;
                    default -> throw new IllegalArgumentException("Unknown op type %s".formatted(input));
                };
            }
        }

        @Override
        public int press(final int previous) {
            return switch (type) {
                case MUL -> previous * num;
                case DIV -> previous / num;
            };
        }
    }

    private record OctButton() implements Button {
        @Override
        public int press(final int previous) {
            return Integer.parseInt(Integer.toOctalString(previous));
        }
    }

    private record ReplaceButton(int from, int to) implements Button {
        @Override
        public int press(final int previous) {
            return Integer.parseInt(String.valueOf(previous).replace(String.valueOf(from), String.valueOf(to)));
        }
    }

    private record BkspButton() implements Button {
        @Override
        public int press(final int previous) {
            return previous / 10;
        }
    }

}
