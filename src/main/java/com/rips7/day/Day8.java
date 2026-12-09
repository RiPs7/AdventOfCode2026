package com.rips7.day;

import java.util.List;

public class Day8 extends Day<String, String> {

    @Override
    protected String part1(final List<String> input) {
        final String seed = input.getFirst().replace("Seed: ", "");
        final int passwordStart = Integer.parseInt(input.get(1).replace("Password start: ", ""));
        final int passwordLength = Integer.parseInt(input.get(2).replace("Password length: ", ""));

        final StringBuilder current = new StringBuilder(seed);
        int n = 1;
        while(current.length() < passwordStart + passwordLength) {
            final String reverse = new StringBuilder(current.substring(n - 1, n + n - 1)).reverse().toString();
            current.append(reverse);
            n++;
        }

        return current.substring(passwordStart - 1, passwordStart + passwordLength - 1);
    }

    @Override
    protected String part2(final List<String> input) {
        final String seed = input.getFirst().replace("Seed: ", "");
        final long passwordStart = Long.parseLong(input.get(1).replace("Password start: ", "")) + 100_000_000_000_000L;
        final int passwordLength = Integer.parseInt(input.get(2).replace("Password length: ", ""));

        final StringBuilder password = new StringBuilder(passwordLength);
        for (int i = 0; i < passwordLength; i++) {
            password.append(reduceCharAt(seed, passwordStart - 1 + i));
        }
        return password.toString();
    }

    private char reduceCharAt(final String seed, long position) {
        // The idea is that a character from the seed is at a predictable position, which can be reverted, meaning that
        // given a position far in the expanded string, we can reverse its positions back down to the seed.
        while (position >= seed.length()) {
            long low = 1;
            long high = 2;
            while (chunkStart(high, seed.length()) <= position) {
                high *= 2;
            }

            while (low < high) {
                final long middle = low + (high - low) / 2;
                if (chunkStart(middle, seed.length()) <= position) low = middle + 1;
                else high = middle;
            }

            final long n = low - 1;
            final long offsetInChunk = position - chunkStart(n, seed.length());
            position = 2 * n - 2 - offsetInChunk;
        }

        return seed.charAt((int) position);
    }

    private long chunkStart(final long n, final int seedLength) {
        return seedLength + n * (n - 1) / 2;
    }
}
