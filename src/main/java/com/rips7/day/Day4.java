package com.rips7.day;

import java.util.List;

public class Day4 extends Day<String, Integer> {

    @Override
    protected Integer part1(final List<String> input) {
        return input.stream()
                .map(Barcode::new)
                .mapToInt(Barcode::fix)
                .sum();
    }

    @Override
    protected Integer part2(final List<String> input) {
        return new Barcode(String.join("", input)).fix();
    }

    private record Barcode(String input) {
        private int fix() {
            for (int i = 1; i < input.length(); i++) {
                final char[] instructions = new char[i];
                boolean works = true;

                for (int j = 0; j < input.length(); j++) {
                    final char color = input.charAt(j);
                    if (color == '?') continue;

                    final int instruction = j % i;
                    if (instructions[instruction] != '\0' && instructions[instruction] != color) {
                        works = false;
                        break;
                    }

                    instructions[instruction] = color;
                }

                if (works) return i;
            }

            return input.length();
        }
    }
}
