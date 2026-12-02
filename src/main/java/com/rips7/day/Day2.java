package com.rips7.day;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class Day2 extends Day<String, Integer> {

    private static final String WAYPOINTS_PATTERN = "roygbv";

    @Override
    protected Integer part1(final List<String> input) {
        final String program = input.getFirst();
        return runProgram(program);
    }

    @Override
    protected Integer part2(final List<String> input) {
        final String program = input.getFirst();

        // Since we start at r, we always bring all the available r's first
        // Then, we go to the furthest available, i.e. v
        // Then, the next furthest available, i.e. b
        // And continue in reverse
        final String order = "rvbgyo";
        final String rearrangedProgram = program.chars()
                .mapToObj(c -> (char) c)
                .sorted(Comparator.comparingInt(order::indexOf))
                .map(String::valueOf)
                .collect(Collectors.joining());

        return runProgram(rearrangedProgram);
    }

    private int runProgram(final String program) {
        int totalDistance = 0;
        int current = 0;
        for (char c : program.toCharArray()) {
            final int next = WAYPOINTS_PATTERN.indexOf(c);
            if (current == next) totalDistance += WAYPOINTS_PATTERN.length();
            else if (next > current) totalDistance += (next - current);
            else totalDistance += WAYPOINTS_PATTERN.length() - (current - next);
            current = next;
        }
        return totalDistance;
    }
}
