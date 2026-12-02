package com.rips7.day;

import java.util.Comparator;
import java.util.List;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Day1 extends Day<Integer, Integer> {

    @Override
    protected Integer part1(final List<Integer> input) {
        return identify(input, true);
    }

    @Override
    protected Integer part2(final List<Integer> input) {
        return identify(input, false);
    }

    private int identify(final List<Integer> list, final boolean reverse) {
        return list.stream()
            .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
            .entrySet()
            .stream()
            .sorted(reverse ? Entry.comparingByValue(Comparator.reverseOrder()) : Entry.comparingByValue())
            .map(Entry::getKey)
            .limit(3)
            .reduce(1, (a, b) -> a * b);
    }
}
