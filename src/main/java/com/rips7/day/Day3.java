package com.rips7.day;

import com.rips7.Util.Grid;

import java.util.List;

public class Day3 extends Day<String, Integer> {

    @Override
    protected Integer part1(final List<String> input) {
        final Grid<Spot> grid = parseGrid(input);

        int squares = 0;
        for (int r = 0; r < grid.height(); r++) {
            for (int c = 0; c < grid.width(); c++) {
                if (grid.get(r, c) == Spot.EMPTY) continue;
                for (int k = c + 1; k < grid.width(); k++) {
                    if (grid.get(r, k) == Spot.EMPTY) continue;
                    final int size = k - c;
                    if (grid.get(r + size, k) == Spot.TREE && grid.get(r + size, c) == Spot.TREE) {
                        squares++;
                    }
                }
            }
        }

        return squares;
    }

    @Override
    protected Integer part2(final List<String> input) {
        final Grid<Spot> grid = parseGrid(input);

        int squares = 0;
        for (int r = 0; r < grid.height(); r++) {
            for (int c = 0; c < grid.width(); c++) {
                if (grid.get(r, c) == Spot.EMPTY) continue;
                for (int dr = -grid.height(); dr < grid.height(); dr++) {
                    for (int dc = -grid.width(); dc < grid.width(); dc++) {
                        if (dr == 0 && dc == 0) continue;

                        final int otherR = r + dr;
                        final int otherC = c + dc;
                        final int perpendicularR = r - dc;
                        final int perpendicularC = c + dr;
                        final int oppositeR = r + dr - dc;
                        final int oppositeC = c + dc + dr;

                        if (otherR < r || (otherR == r && otherC < c)) continue;
                        if (perpendicularR < r || (perpendicularR == r && perpendicularC < c)) continue;
                        if (oppositeR < r || (oppositeR == r && oppositeC < c)) continue;

                        if (grid.get(otherR, otherC) == Spot.TREE
                                && grid.get(perpendicularR, perpendicularC) == Spot.TREE
                                && grid.get(oppositeR, oppositeC) == Spot.TREE) {
                            squares++;
                        }
                    }
                }
            }
        }

        return squares;
    }

    private Grid<Spot> parseGrid(final List<String> lines) {
        final Spot[][] data = lines.stream()
                .map(line -> line.chars()
                        .mapToObj(c -> Spot.from((char) c))
                        .toArray(Spot[]::new))
                .toArray(Spot[][]::new);
        return new Grid<>(data);
    }

    private enum Spot {
        TREE,
        EMPTY;

        private static Spot from(final char c) {
            return switch (c) {
                case '#' -> TREE;
                case '.' -> EMPTY;
                default -> throw new IllegalArgumentException();
            };
        }
    }

}
